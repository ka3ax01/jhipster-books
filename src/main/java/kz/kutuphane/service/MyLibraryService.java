package kz.kutuphane.service;

import kz.kutuphane.domain.LibraryEntry;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.repository.BookRepository;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.repository.UserRepository;
import kz.kutuphane.security.SecurityUtils;
import org.snakeyaml.engine.v2.exceptions.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
public class MyLibraryService {

    private final LibraryEntryRepository libraryEntryRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public MyLibraryService(LibraryEntryRepository libraryEntryRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.libraryEntryRepository = libraryEntryRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    public Mono<LibraryEntry> addBook(long bookId) {
        return SecurityUtils.getCurrentUserLogin()
            .flatMap(userRepository::findOneByLogin)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Требуется вход в аккаунт")))
            .flatMap(user ->
                libraryEntryRepository
                    .findByBookIdAndUserId(bookId, user.getId())
                    .switchIfEmpty(Mono.defer(() -> createEntry(user.getId(), bookId)))
            );
    }

    private Mono<LibraryEntry> createEntry(Long userId, Long bookId) {
        return bookRepository
            .findById(bookId)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Книга не найдена")))
            .flatMap(book -> {
                LibraryEntry entry = new LibraryEntry();
                entry.setUserId(userId);
                entry.setBookId(book.getId());
                entry.setStatus(ReadingStatus.UNSET);
                entry.setFavorite(false);

                return libraryEntryRepository
                    .save(entry)
                    .onErrorResume(DuplicateKeyException.class, error ->
                        libraryEntryRepository.findByBookIdAndUserId(userId, bookId).switchIfEmpty(Mono.error(error))
                    );
            });
    }
}
