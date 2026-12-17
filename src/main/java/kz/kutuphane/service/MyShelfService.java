package kz.kutuphane.service;

import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.ShelfRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

/** Service for managing the current user's shelves. */
public interface MyShelfService {
    Mono<ShelfDTO> create(ShelfRequestDTO request);

    Mono<Page<ShelfDTO>> findAllForCurrentUser(Pageable pageable);

    Mono<ShelfDTO> rename(Long shelfId, ShelfRequestDTO request);

    Mono<Void> delete(Long shelfId);

    Mono<Page<LibraryEntryDTO>> findBooks(Long shelfId, Pageable pageable);

    Mono<Void> addBook(Long shelfId, Long bookId);

    Mono<Void> removeBook(Long shelfId, Long bookId);
}
