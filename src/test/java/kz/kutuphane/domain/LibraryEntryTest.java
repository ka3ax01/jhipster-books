package kz.kutuphane.domain;

import static kz.kutuphane.domain.BookTestSamples.*;
import static kz.kutuphane.domain.LibraryEntryTestSamples.*;
import static kz.kutuphane.domain.ShelfTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import kz.kutuphane.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LibraryEntryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LibraryEntry.class);
        LibraryEntry libraryEntry1 = getLibraryEntrySample1();
        LibraryEntry libraryEntry2 = new LibraryEntry();
        assertThat(libraryEntry1).isNotEqualTo(libraryEntry2);

        libraryEntry2.setId(libraryEntry1.getId());
        assertThat(libraryEntry1).isEqualTo(libraryEntry2);

        libraryEntry2 = getLibraryEntrySample2();
        assertThat(libraryEntry1).isNotEqualTo(libraryEntry2);
    }

    @Test
    void bookTest() {
        LibraryEntry libraryEntry = getLibraryEntryRandomSampleGenerator();
        Book bookBack = getBookRandomSampleGenerator();

        libraryEntry.setBook(bookBack);
        assertThat(libraryEntry.getBook()).isEqualTo(bookBack);

        libraryEntry.book(null);
        assertThat(libraryEntry.getBook()).isNull();
    }

    @Test
    void shelfTest() {
        LibraryEntry libraryEntry = getLibraryEntryRandomSampleGenerator();
        Shelf shelfBack = getShelfRandomSampleGenerator();

        libraryEntry.addShelf(shelfBack);
        assertThat(libraryEntry.getShelves()).containsOnly(shelfBack);
        assertThat(shelfBack.getLibraryEntries()).containsOnly(libraryEntry);

        libraryEntry.removeShelf(shelfBack);
        assertThat(libraryEntry.getShelves()).doesNotContain(shelfBack);
        assertThat(shelfBack.getLibraryEntries()).doesNotContain(libraryEntry);

        libraryEntry.shelves(new HashSet<>(Set.of(shelfBack)));
        assertThat(libraryEntry.getShelves()).containsOnly(shelfBack);
        assertThat(shelfBack.getLibraryEntries()).containsOnly(libraryEntry);

        libraryEntry.setShelves(new HashSet<>());
        assertThat(libraryEntry.getShelves()).doesNotContain(shelfBack);
        assertThat(shelfBack.getLibraryEntries()).doesNotContain(libraryEntry);
    }
}
