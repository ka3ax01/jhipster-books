package kz.kutuphane.web.rest;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import kz.kutuphane.service.MyShelfService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.dto.ShelfRequestDTO;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.PaginationUtil;

/** REST controller for managing the current user's shelves. */
@RestController
@RequestMapping("/api/my/shelves")
public class MyShelfResource {

    private final MyShelfService myShelfService;

    public MyShelfResource(MyShelfService myShelfService) {
        this.myShelfService = myShelfService;
    }

    @PostMapping
    public Mono<ResponseEntity<ShelfDTO>> createShelf(@Valid @RequestBody ShelfRequestDTO request) {
        return myShelfService
            .create(request)
            .map(shelf -> ResponseEntity.created(URI.create("/api/my/shelves/" + shelf.getId())).body(shelf));
    }

    @GetMapping
    public Mono<ResponseEntity<List<ShelfDTO>>> getAllShelves(
        @ParameterObject @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
        ServerHttpRequest request
    ) {
        return myShelfService.findAllForCurrentUser(pageable).map(page -> pageResponse(page, request));
    }

    @PatchMapping("/{shelfId}")
    public Mono<ShelfDTO> renameShelf(@PathVariable Long shelfId, @Valid @RequestBody ShelfRequestDTO request) {
        return myShelfService.rename(shelfId, request);
    }

    @DeleteMapping("/{shelfId}")
    public Mono<ResponseEntity<Void>> deleteShelf(@PathVariable Long shelfId) {
        return myShelfService.delete(shelfId).thenReturn(ResponseEntity.noContent().build());
    }

    @GetMapping("/{shelfId}/books")
    public Mono<ResponseEntity<List<LibraryEntryDTO>>> getShelfBooks(
        @PathVariable Long shelfId,
        @ParameterObject @PageableDefault(size = 20) Pageable pageable,
        ServerHttpRequest request
    ) {
        return myShelfService.findBooks(shelfId, pageable).map(page -> pageResponse(page, request));
    }

    @PutMapping("/{shelfId}/books/{bookId}")
    public Mono<ResponseEntity<Void>> addBook(@PathVariable Long shelfId, @PathVariable Long bookId) {
        return myShelfService.addBook(shelfId, bookId).thenReturn(ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{shelfId}/books/{bookId}")
    public Mono<ResponseEntity<Void>> removeBook(@PathVariable Long shelfId, @PathVariable Long bookId) {
        return myShelfService.removeBook(shelfId, bookId).thenReturn(ResponseEntity.noContent().build());
    }

    private <T> ResponseEntity<List<T>> pageResponse(Page<T> page, ServerHttpRequest request) {
        return ResponseEntity.ok()
            .headers(PaginationUtil.generatePaginationHttpHeaders(PaginationUri.fromRequest(request), page))
            .body(page.getContent());
    }
}
