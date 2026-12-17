package kz.kutuphane.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.service.MyLibraryService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.dto.LibraryEntryStatusDto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.PaginationUtil;

@RestController
@RequestMapping("/api/my/library/books")
public class MyLibraryResource {

    private final MyLibraryService myLibraryService;

    public MyLibraryResource(MyLibraryService myLibraryService) {
        this.myLibraryService = myLibraryService;
    }

    @PutMapping("/{bookId}")
    public Mono<LibraryEntryDTO> addBook(@PathVariable long bookId) {
        return myLibraryService.addBook(bookId);
    }

    @GetMapping
    public Mono<ResponseEntity<List<LibraryEntryDTO>>> getMyLibrary(
        @org.springdoc.core.annotations.ParameterObject @PageableDefault(
            size = 20,
            sort = "id",
            direction = Sort.Direction.DESC
        ) Pageable pageable,
        @RequestParam(required = false) ReadingStatus status,
        @RequestParam(required = false) Boolean favorite,
        ServerHttpRequest request
    ) {
        return myLibraryService.findAllForCurrentUser(pageable, status, favorite).map(page ->
            ResponseEntity.ok()
                .headers(PaginationUtil.generatePaginationHttpHeaders(PaginationUri.fromRequest(request), page))
                .body(page.getContent())
        );
    }

    @PatchMapping("/{bookId}/status")
    public Mono<LibraryEntryDTO> updateStatus(@PathVariable long bookId, @Valid @RequestBody LibraryEntryStatusDto body) {
        return myLibraryService.updateStatus(bookId, body.getStatus());
    }

    public record FavoriteRequest(@NotNull Boolean favorite) {}

    @PatchMapping("/{bookId}/favorite")
    public Mono<LibraryEntryDTO> updateFavorite(@PathVariable long bookId, @Valid @RequestBody FavoriteRequest body) {
        return myLibraryService.updateFavorite(bookId, body.favorite());
    }

    @DeleteMapping("/{bookId}")
    public Mono<ResponseEntity<Void>> removeBook(@PathVariable long bookId) {
        return myLibraryService.removeBook(bookId).thenReturn(ResponseEntity.noContent().build());
    }
}
