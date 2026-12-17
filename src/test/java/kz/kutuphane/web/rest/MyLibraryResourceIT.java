package kz.kutuphane.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockUser;

import java.util.Map;
import kz.kutuphane.IntegrationTest;
import kz.kutuphane.domain.*;
import kz.kutuphane.repository.LibraryEntryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.test.web.reactive.server.WebTestClient;

@IntegrationTest
@AutoConfigureWebTestClient
class MyLibraryResourceIT {

    private static final String URL = "/api/my/library/books";

    @Autowired
    WebTestClient client;

    @Autowired
    R2dbcEntityTemplate db;

    @Autowired
    LibraryEntryRepository entries;

    @Test
    void managesOnlyTheCurrentUsersLibrary() {
        User user = db.insert(UserResourceIT.createEntity()).block();
        User other = db.insert(UserResourceIT.createEntity()).block();
        Book book = db.insert(BookResourceIT.createEntity()).block();
        Shelf shelf = db.insert(new Shelf().name("Test shelf").user(user)).block();
        var owner = client.mutateWith(mockUser(user.getLogin()));
        var stranger = client.mutateWith(mockUser(other.getLogin()));
        String path = URL + "/" + book.getId();
        try {
            for (int i = 0; i < 2; i++) {
                owner
                    .put()
                    .uri(path)
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectBody()
                    .jsonPath("$.book.title")
                    .isEqualTo(book.getTitle())
                    .jsonPath("$.status")
                    .isEqualTo("UNSET")
                    .jsonPath("$.favorite")
                    .isEqualTo(false);
            }
            var entry = entries.findByBookIdAndUserId(book.getId(), user.getId()).block();
            owner
                .put()
                .uri("/api/my/shelves/" + shelf.getId() + "/books/" + book.getId())
                .exchange()
                .expectStatus()
                .isNoContent();
            stranger.delete().uri(path).exchange().expectStatus().isNotFound();
            stranger
                .patch()
                .uri(path + "/status")
                .bodyValue(Map.of("status", "READ"))
                .exchange()
                .expectStatus()
                .isNotFound();
            stranger.get().uri(URL).exchange().expectStatus().isOk().expectHeader().valueEquals("X-Total-Count", "0");
            owner
                .patch()
                .uri(path + "/status")
                .bodyValue(Map.of("status", "READING"))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.status")
                .isEqualTo("READING");
            owner
                .patch()
                .uri(path + "/favorite")
                .bodyValue(Map.of("favorite", true))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.favorite")
                .isEqualTo(true);
            owner
                .get()
                .uri(URL + "?page=0&size=1&favorite=true&status=READING")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "1")
                .expectBody()
                .jsonPath("$[0].book.title")
                .isEqualTo(book.getTitle());
            owner
                .get()
                .uri(URL + "?favorite=false")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "0");
            owner.delete().uri(path).exchange().expectStatus().isNoContent();
            assertThat(entries.findById(entry.getId()).block()).isNull();
            assertThat(
                db
                    .select(Book.class)
                    .matching(
                        org.springframework.data.relational.core.query.Query.query(
                            org.springframework.data.relational.core.query.Criteria.where("id").is(book.getId())
                        )
                    )
                    .exists()
                    .block()
            ).isTrue();
        } finally {
            db.getDatabaseClient()
                .sql("DELETE FROM rel_shelf__library_entry WHERE shelf_id = :id")
                .bind("id", shelf.getId())
                .then()
                .block();
            db.getDatabaseClient().sql("DELETE FROM library_entry WHERE user_id = :id").bind("id", user.getId()).then().block();
            db.delete(shelf).block();
            db.delete(book).block();
            db.delete(other).block();
            db.delete(user).block();
        }
    }
}
