package kz.kutuphane.web.rest;

import static org.mockito.Mockito.*;

import java.util.List;
import kz.kutuphane.domain.enumeration.ReadingStatus;
import kz.kutuphane.service.MyLibraryService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.ReactivePageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

class MyLibraryResourceTest {

    private static final String URL = "/api/my/library/books";
    private final MyLibraryService service = mock(MyLibraryService.class);
    private final WebTestClient client = WebTestClient.bindToController(new MyLibraryResource(service))
        .argumentResolvers(config -> config.addCustomResolver(new ReactivePageableHandlerMethodArgumentResolver()))
        .build();

    @Test
    void returnsFilteredPageAndLinks() {
        var page = PageRequest.of(1, 2, Sort.by("id").descending());
        when(service.findAllForCurrentUser(page, ReadingStatus.READ, false)).thenReturn(
            Mono.just(new PageImpl<>(List.of(new LibraryEntryDTO()), page, 3))
        );
        client
            .get()
            .uri(URL + "?page=1&size=2&status=READ&favorite=false")
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .valueEquals("X-Total-Count", "3")
            .expectHeader()
            .exists("Link")
            .expectBody()
            .jsonPath("$.length()")
            .isEqualTo(1);
    }

    @Test
    void addsAndRemovesBook() {
        when(service.addBook(7)).thenReturn(Mono.just(new LibraryEntryDTO()));
        when(service.removeBook(7)).thenReturn(Mono.empty());
        client
            .put()
            .uri(URL + "/7")
            .exchange()
            .expectStatus()
            .isOk();
        client
            .delete()
            .uri(URL + "/7")
            .exchange()
            .expectStatus()
            .isNoContent();
        verify(service).removeBook(7);
    }

    @Test
    void updatesStatusAndFavorite() {
        when(service.updateStatus(7, ReadingStatus.READING)).thenReturn(Mono.just(new LibraryEntryDTO()));
        when(service.updateFavorite(7, false)).thenReturn(Mono.just(new LibraryEntryDTO()));
        client
            .patch()
            .uri(URL + "/7/status")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(java.util.Map.of("status", "READING"))
            .exchange()
            .expectStatus()
            .isOk();
        client
            .patch()
            .uri(URL + "/7/favorite")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(java.util.Map.of("favorite", false))
            .exchange()
            .expectStatus()
            .isOk();
        verify(service).updateStatus(7, ReadingStatus.READING);
        verify(service).updateFavorite(7, false);
    }

    @Test
    void rejectsMissingValues() {
        for (String field : List.of("status", "favorite")) {
            client
                .patch()
                .uri(URL + "/7/" + field)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}")
                .exchange()
                .expectStatus()
                .isBadRequest();
        }
        verifyNoInteractions(service);
    }
}
