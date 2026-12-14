package kz.kutuphane.domain;

import static kz.kutuphane.domain.BookTestSamples.*;
import static kz.kutuphane.domain.LibraryEntryTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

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
}
