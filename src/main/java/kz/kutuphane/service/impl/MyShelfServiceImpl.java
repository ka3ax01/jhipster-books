package kz.kutuphane.service.impl;

import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.Shelf;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.repository.ShelfRepository;
import kz.kutuphane.security.AuthoritiesConstants;
import kz.kutuphane.service.MyLibraryService;
import kz.kutuphane.service.MyShelfService;
import kz.kutuphane.service.UserService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.ShelfRequestDTO;
import kz.kutuphane.service.mapper.LibraryEntryMapper;
import kz.kutuphane.service.mapper.ShelfMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

/** Service implementation for managing the current user's shelves. */
@Service
@Transactional
@PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.USER + "', '" + AuthoritiesConstants.ADMIN + "')")
public class MyShelfServiceImpl implements MyShelfService {

    private static final Logger LOG = LoggerFactory.getLogger(MyShelfServiceImpl.class);

    private final ShelfRepository shelfRepository;
    private final LibraryEntryRepository libraryEntryRepository;
    private final MyLibraryService myLibraryService;
    private final UserService userService;
    private final ShelfMapper shelfMapper;
    private final LibraryEntryMapper libraryEntryMapper;

    public MyShelfServiceImpl(
        ShelfRepository shelfRepository,
        LibraryEntryRepository libraryEntryRepository,
        MyLibraryService myLibraryService,
        UserService userService,
        ShelfMapper shelfMapper,
        LibraryEntryMapper libraryEntryMapper
    ) {
        this.shelfRepository = shelfRepository;
        this.libraryEntryRepository = libraryEntryRepository;
        this.myLibraryService = myLibraryService;
        this.userService = userService;
        this.shelfMapper = shelfMapper;
        this.libraryEntryMapper = libraryEntryMapper;
    }

    @Override
    public Mono<ShelfDTO> create(ShelfRequestDTO request) {
        LOG.debug("Request to create a shelf for the current user");
        return userService
            .requireCurrentUser()
            .flatMap(user -> shelfRepository.save(new Shelf().user(user).name(request.getName().strip())).map(shelfMapper::toDto));
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Page<ShelfDTO>> findAllForCurrentUser(Pageable pageable) {
        if (
            pageable
                .getSort()
                .stream()
                .anyMatch(order -> !order.getProperty().equals("name") && !order.getProperty().equals("id"))
        ) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Допустима сортировка по id или name"));
        }
        return userService.requireCurrentUser().flatMap(user ->
            shelfRepository
                .findAllByUserId(user.getId(), pageable)
                .map(shelfMapper::toDto)
                .collectList()
                .flatMap(shelves -> shelfRepository.countByUserId(user.getId()).map(total -> new PageImpl<>(shelves, pageable, total)))
        );
    }

    @Override
    public Mono<ShelfDTO> rename(Long shelfId, ShelfRequestDTO request) {
        LOG.debug("Request to rename Shelf : {}", shelfId);
        return userService.requireCurrentUser().flatMap(user ->
            shelfRepository
                .rename(shelfId, user.getId(), request.getName().strip())
                .filter(rows -> rows == 1)
                .flatMap(rows -> shelfRepository.findById(shelfId))
                .switchIfEmpty(Mono.error(MyShelfServiceImpl::shelfNotFound))
                .map(shelfMapper::toDto)
        );
    }

    @Override
    public Mono<Void> delete(Long shelfId) {
        LOG.debug("Request to delete Shelf : {}", shelfId);
        return shelfForUpdate(shelfId).flatMap(shelf -> shelfRepository.deleteById(shelf.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Page<LibraryEntryDTO>> findBooks(Long shelfId, Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return Mono.error(
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Книги упорядочены по убыванию идентификатора записи библиотеки")
            );
        }
        return userService
            .requireCurrentUser()
            .flatMap(user -> shelfRepository.findByIdAndUserId(shelfId, user.getId()))
            .switchIfEmpty(Mono.error(MyShelfServiceImpl::shelfNotFound))
            .flatMap(shelf ->
                libraryEntryRepository
                    .findAllByShelf(shelfId, shelf.getUserId(), pageable)
                    .map(libraryEntryMapper::toDto)
                    .collectList()
                    .flatMap(books ->
                        libraryEntryRepository.countByShelf(shelfId, shelf.getUserId()).map(total -> new PageImpl<>(books, pageable, total))
                    )
            );
    }

    @Override
    public Mono<Void> addBook(Long shelfId, Long bookId) {
        LOG.debug("Request to add Book {} to Shelf {}", bookId, shelfId);
        return shelfForUpdate(shelfId)
            .flatMap(shelf ->
                myLibraryService.addBook(bookId).flatMap(entry -> shelfRepository.addEntry(shelfId, shelf.getUserId(), entry.getId()))
            )
            .then();
    }

    @Override
    public Mono<Void> removeBook(Long shelfId, Long bookId) {
        LOG.debug("Request to remove Book {} from Shelf {}", bookId, shelfId);
        return shelfForUpdate(shelfId)
            .flatMap(shelf -> libraryEntry(bookId, shelf.getUserId()))
            .flatMap(entry -> shelfRepository.removeEntry(shelfId, entry.getId()))
            .filter(rows -> rows > 0)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Книга отсутствует на полке")))
            .then();
    }

    private Mono<Shelf> shelfForUpdate(Long shelfId) {
        return userService
            .requireCurrentUser()
            .flatMap(user -> shelfRepository.findByIdAndUserIdForUpdate(shelfId, user.getId()).map(shelf -> shelf.user(user)))
            .switchIfEmpty(Mono.error(MyShelfServiceImpl::shelfNotFound));
    }

    private Mono<LibraryEntry> libraryEntry(Long bookId, Long userId) {
        return libraryEntryRepository
            .findByBookIdAndUserId(bookId, userId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Книга отсутствует в твоей библиотеке")));
    }

    private static ResponseStatusException shelfNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Полка не найдена");
    }
}
