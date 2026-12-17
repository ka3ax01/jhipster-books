package kz.kutuphane.service;

import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

/** Service for managing the current user's library. */
public interface MyLibraryService {
    Mono<LibraryEntryDTO> addBook(long bookId);

    Mono<Page<LibraryEntryDTO>> findAllForCurrentUser(Pageable pageable, ReadingStatus status, Boolean favorite);

    Mono<LibraryEntryDTO> updateStatus(long bookId, ReadingStatus status);

    Mono<LibraryEntryDTO> updateFavorite(long bookId, boolean favorite);

    Mono<Void> removeBook(long bookId);
}
