package kz.kutuphane.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockUser;

import java.util.Map;
import kz.kutuphane.IntegrationTest;
import kz.kutuphane.domain.Book;
import kz.kutuphane.domain.User;
import kz.kutuphane.service.dto.ShelfDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.test.web.reactive.server.WebTestClient;

@IntegrationTest
@AutoConfigureWebTestClient
class MyShelfResourceIT {

    private static final String URL = "/api/my/shelves";

    @Autowired
    private WebTestClient client;

    @Autowired
    private R2dbcEntityTemplate db;

    private User user;
    private WebTestClient owner;

    @BeforeEach
    void setUp() {
        user = db.insert(UserResourceIT.createEntity()).block();
        owner = client.mutateWith(mockUser(user.getLogin()));
    }

    @AfterEach
    void cleanUp() {
        removeUserData("DELETE FROM rel_shelf__library_entry WHERE shelf_id IN (SELECT id FROM shelf WHERE user_id = :userId)");
        removeUserData("DELETE FROM shelf WHERE user_id = :userId");
        removeUserData("DELETE FROM library_entry WHERE user_id = :userId");
        db.delete(user).block();
    }

    private void removeUserData(String sql) {
        db.getDatabaseClient().sql(sql).bind("userId", user.getId()).then().block();
    }

    private String createShelf(String name) {
        ShelfDTO shelf = owner
            .post()
            .uri(URL)
            .bodyValue(Map.of("name", name))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ShelfDTO.class)
            .returnResult()
            .getResponseBody();
        assertThat(shelf.getName()).isEqualTo(name.strip());
        assertThat(shelf.getUser().getLogin()).isEqualTo(user.getLogin());
        return URL + "/" + shelf.getId();
    }

    @Test
    void validatesNamesAndRestrictsAccessToOwner() {
        owner.post().uri(URL).bodyValue(Map.of("name", "  ")).exchange().expectStatus().isBadRequest();
        String shelf = createShelf("  Java  ");
        User other = db.insert(UserResourceIT.createEntity()).block();
        try {
            var stranger = client.mutateWith(mockUser(other.getLogin()));
            stranger.get().uri(URL).exchange().expectStatus().isOk().expectHeader().valueEquals("X-Total-Count", "0");
            stranger
                .get()
                .uri(shelf + "/books")
                .exchange()
                .expectStatus()
                .isNotFound();
            stranger.patch().uri(shelf).bodyValue(Map.of("name", "Other")).exchange().expectStatus().isNotFound();
            stranger
                .put()
                .uri(shelf + "/books/1")
                .exchange()
                .expectStatus()
                .isNotFound();
            stranger.delete().uri(shelf).exchange().expectStatus().isNotFound();
            owner
                .patch()
                .uri(shelf)
                .bodyValue(Map.of("name", "Spring"))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.name")
                .isEqualTo("Spring");
            createShelf("Web");
            owner
                .get()
                .uri(URL + "?size=1&page=1&sort=name,asc")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "2")
                .expectBody()
                .jsonPath("$[0].name")
                .isEqualTo("Web");
        } finally {
            db.delete(other).block();
        }
    }

    @Test
    void standardEntryDeletionAlsoRemovesMemberships() {
        String shelf = createShelf("Shared repository");
        Book book = db.insert(BookResourceIT.createEntity()).block();
        try {
            var entry = owner
                .put()
                .uri("/api/my/library/books/" + book.getId())
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(kz.kutuphane.service.dto.LibraryEntryDTO.class)
                .returnResult()
                .getResponseBody();
            owner
                .put()
                .uri(shelf + "/books/" + book.getId())
                .exchange()
                .expectStatus()
                .isNoContent();
            client
                .mutateWith(mockUser("admin").roles("ADMIN"))
                .delete()
                .uri("/api/library-entries/" + entry.getId())
                .exchange()
                .expectStatus()
                .isNoContent();
            owner
                .get()
                .uri(shelf + "/books")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "0");
        } finally {
            removeUserData("DELETE FROM rel_shelf__library_entry WHERE shelf_id IN (SELECT id FROM shelf WHERE user_id = :userId)");
            removeUserData("DELETE FROM library_entry WHERE user_id = :userId");
            db.delete(book).block();
        }
    }

    @Test
    void keepsMembershipIndependentAcrossShelvesAndLibrary() {
        String shelf = createShelf("First");
        String second = createShelf("Second");
        Book book = db.insert(BookResourceIT.createEntity()).block();
        String path = "/books/" + book.getId();
        try {
            owner
                .put()
                .uri(shelf + path)
                .exchange()
                .expectStatus()
                .isNotFound();
            owner
                .put()
                .uri("/api/my/library" + path)
                .exchange()
                .expectStatus()
                .isOk();
            for (String target : new String[] { shelf, shelf, second }) {
                owner
                    .put()
                    .uri(target + path)
                    .exchange()
                    .expectStatus()
                    .isNoContent();
            }
            owner.patch().uri(shelf).bodyValue(Map.of("name", "Renamed")).exchange().expectStatus().isOk();
            owner
                .get()
                .uri("/api/my/library/books")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$[0].shelves.length()")
                .isEqualTo(2);
            owner
                .get()
                .uri(shelf + "/books?size=1")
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
                .uri(shelf + "/books?page=1&size=1")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "1")
                .expectBody()
                .jsonPath("$.length()")
                .isEqualTo(0);
            owner
                .delete()
                .uri(shelf + path)
                .exchange()
                .expectStatus()
                .isNoContent();
            owner
                .delete()
                .uri(shelf + path)
                .exchange()
                .expectStatus()
                .isNotFound();
            owner
                .get()
                .uri(second + "/books")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("X-Total-Count", "1");
            owner.delete().uri(second).exchange().expectStatus().isNoContent();
            owner
                .get()
                .uri(second + "/books")
                .exchange()
                .expectStatus()
                .isNotFound();
            owner.get().uri("/api/my/library/books").exchange().expectStatus().isOk().expectHeader().valueEquals("X-Total-Count", "1");
        } finally {
            removeUserData("DELETE FROM rel_shelf__library_entry WHERE shelf_id IN (SELECT id FROM shelf WHERE user_id = :userId)");
            removeUserData("DELETE FROM library_entry WHERE user_id = :userId");
            db.delete(book).block();
        }
    }
}
