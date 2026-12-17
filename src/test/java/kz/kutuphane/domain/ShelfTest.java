package kz.kutuphane.domain;

import static kz.kutuphane.domain.LibraryEntryTestSamples.*;
import static kz.kutuphane.domain.ShelfTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import kz.kutuphane.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShelfTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Shelf.class);
        Shelf shelf1 = getShelfSample1();
        Shelf shelf2 = new Shelf();
        assertThat(shelf1).isNotEqualTo(shelf2);

        shelf2.setId(shelf1.getId());
        assertThat(shelf1).isEqualTo(shelf2);

        shelf2 = getShelfSample2();
        assertThat(shelf1).isNotEqualTo(shelf2);
    }

    @Test
    void libraryEntryTest() {
        Shelf shelf = getShelfRandomSampleGenerator();
        LibraryEntry libraryEntryBack = getLibraryEntryRandomSampleGenerator();

        shelf.addLibraryEntry(libraryEntryBack);
        assertThat(shelf.getLibraryEntries()).containsOnly(libraryEntryBack);

        shelf.removeLibraryEntry(libraryEntryBack);
        assertThat(shelf.getLibraryEntries()).doesNotContain(libraryEntryBack);

        shelf.libraryEntries(new HashSet<>(Set.of(libraryEntryBack)));
        assertThat(shelf.getLibraryEntries()).containsOnly(libraryEntryBack);

        shelf.setLibraryEntries(new HashSet<>());
        assertThat(shelf.getLibraryEntries()).doesNotContain(libraryEntryBack);
    }
}
