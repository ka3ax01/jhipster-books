package kz.kutuphane.service.impl;

import java.util.function.BiFunction;
import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.User;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.repository.BookRepository;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.security.AuthoritiesConstants;
import kz.kutuphane.service.MyLibraryService;
import kz.kutuphane.service.UserService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.mapper.LibraryEntryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
@Transactional
@PreAuthorize("hasAnyAuthority('" + AuthoritiesConstants.USER + "', '" + AuthoritiesConstants.ADMIN + "')")
public class MyLibraryServiceImpl implements MyLibraryService {

    private static final Logger LOG = LoggerFactory.getLogger(MyLibraryServiceImpl.class);

    private final LibraryEntryRepository libraryEntryRepository;

    private final UserService userService;

    private final BookRepository bookRepository;

    private final LibraryEntryMapper libraryEntryMapper;

    public MyLibraryServiceImpl(
        LibraryEntryRepository libraryEntryRepository,
        UserService userService,
        BookRepository bookRepository,
        LibraryEntryMapper libraryEntryMapper
    ) {
        this.libraryEntryRepository = libraryEntryRepository;
        this.userService = userService;
        this.bookRepository = bookRepository;
        this.libraryEntryMapper = libraryEntryMapper;
    }

    @Override
    public Mono<LibraryEntryDTO> addBook(long bookId) {
        LOG.debug("Request to add Book {} to current user's library", bookId);

        return userService
            .requireCurrentUser()
            .flatMap(user ->
                libraryEntryRepository
                    .findByBookIdAndUserId(bookId, user.getId())
                    .switchIfEmpty(Mono.defer(() -> createEntry(user, bookId)))
            )
            .flatMap(entry -> libraryEntryRepository.findOneWithEagerRelationships(entry.getId()))
            .map(libraryEntryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Page<LibraryEntryDTO>> findAllForCurrentUser(Pageable pageable, ReadingStatus status, Boolean favorite) {
        if (
            pageable
                .getSort()
                .stream()
                .anyMatch(order -> !java.util.Set.of("id", "status", "favorite", "bookId").contains(order.getProperty()))
        ) {
            return Mono.error(
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "Допустимая сортировка по id, status, favorite или bookId")
            );
        }
        return userService.requireCurrentUser().flatMap(user -> {
            Criteria filter = Criteria.where("user_id").is(user.getId());
            if (status != null) filter = filter.and("status").is(status);
            if (favorite != null) filter = filter.and("favorite").is(favorite);
            Mono<Long> count = libraryEntryRepository.countBy(filter);
            return libraryEntryRepository
                .findAllBy(filter, pageable)
                .map(libraryEntryMapper::toDto)
                .collectList()
                .flatMap(entries -> count.map(total -> new PageImpl<>(entries, pageable, total)));
        });
    }

    @Override
    public Mono<LibraryEntryDTO> updateStatus(long bookId, ReadingStatus status) {
        return updateEntry(bookId, (id, userId) -> libraryEntryRepository.updateStatus(id, userId, status.name()));
    }

    @Override
    public Mono<LibraryEntryDTO> updateFavorite(long bookId, boolean favorite) {
        return updateEntry(bookId, (id, userId) -> libraryEntryRepository.updateFavorite(id, userId, favorite));
    }

    private Mono<LibraryEntryDTO> updateEntry(long bookId, BiFunction<Long, Long, Mono<Integer>> update) {
        return userService
            .requireCurrentUser()
            .flatMap(user ->
                libraryEntryRepository.findByBookIdAndUserId(bookId, user.getId()).flatMap(entry ->
                    update
                        .apply(entry.getId(), user.getId())
                        .filter(rows -> rows == 1)
                        .flatMap(rows -> libraryEntryRepository.findById(entry.getId()))
                )
            )
            .switchIfEmpty(Mono.error(MyLibraryServiceImpl::missingEntry))
            .map(libraryEntryMapper::toDto);
    }

    @Override
    public Mono<Void> removeBook(long bookId) {
        return userService
            .requireCurrentUser()
            .flatMap(user ->
                libraryEntryRepository
                    .findByBookIdAndUserId(bookId, user.getId())
                    .flatMap(entry ->
                        libraryEntryRepository
                            .removeFromShelves(entry.getId(), user.getId())
                            .then(libraryEntryRepository.removeEntry(entry.getId(), user.getId()))
                    )
            )
            .filter(rows -> rows == 1)
            .switchIfEmpty(Mono.error(MyLibraryServiceImpl::missingEntry))
            .then();
    }

    private static ResponseStatusException missingEntry() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Книга отсутствует в твоей библиотеке");
    }

    private Mono<LibraryEntry> createEntry(User user, Long bookId) {
        return bookRepository
            .findById(bookId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Книга не найдена")))
            .flatMap(book -> {
                LibraryEntry entry = new LibraryEntry();
                entry.setUser(user);
                entry.setBook(book);
                entry.setStatus(ReadingStatus.UNSET);
                entry.setFavorite(false);

                return libraryEntryRepository
                    .save(entry)
                    .onErrorResume(DuplicateKeyException.class, error ->
                        libraryEntryRepository.findByBookIdAndUserId(bookId, user.getId()).switchIfEmpty(Mono.error(error))
                    );
            });
    }
}
