package kz.kutuphane.domain;

import static kz.kutuphane.domain.LibraryEntryTestSamples.*;
import static kz.kutuphane.domain.ShelfBookTestSamples.*;
import static kz.kutuphane.domain.ShelfTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import kz.kutuphane.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShelfBookTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShelfBook.class);
        ShelfBook shelfBook1 = getShelfBookSample1();
        ShelfBook shelfBook2 = new ShelfBook();
        assertThat(shelfBook1).isNotEqualTo(shelfBook2);

        shelfBook2.setId(shelfBook1.getId());
        assertThat(shelfBook1).isEqualTo(shelfBook2);

        shelfBook2 = getShelfBookSample2();
        assertThat(shelfBook1).isNotEqualTo(shelfBook2);
    }

    @Test
    void shelfTest() {
        ShelfBook shelfBook = getShelfBookRandomSampleGenerator();
        Shelf shelfBack = getShelfRandomSampleGenerator();

        shelfBook.setShelf(shelfBack);
        assertThat(shelfBook.getShelf()).isEqualTo(shelfBack);

        shelfBook.shelf(null);
        assertThat(shelfBook.getShelf()).isNull();
    }

    @Test
    void libraryEntryTest() {
        ShelfBook shelfBook = getShelfBookRandomSampleGenerator();
        LibraryEntry libraryEntryBack = getLibraryEntryRandomSampleGenerator();

        shelfBook.setLibraryEntry(libraryEntryBack);
        assertThat(shelfBook.getLibraryEntry()).isEqualTo(libraryEntryBack);

        shelfBook.libraryEntry(null);
        assertThat(shelfBook.getLibraryEntry()).isNull();
    }
}
