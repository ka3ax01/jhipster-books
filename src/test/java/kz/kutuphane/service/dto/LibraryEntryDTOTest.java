package kz.kutuphane.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import kz.kutuphane.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class LibraryEntryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(LibraryEntryDTO.class);
        LibraryEntryDTO libraryEntryDTO1 = new LibraryEntryDTO();
        libraryEntryDTO1.setId(1L);
        LibraryEntryDTO libraryEntryDTO2 = new LibraryEntryDTO();
        assertThat(libraryEntryDTO1).isNotEqualTo(libraryEntryDTO2);
        libraryEntryDTO2.setId(libraryEntryDTO1.getId());
        assertThat(libraryEntryDTO1).isEqualTo(libraryEntryDTO2);
        libraryEntryDTO2.setId(2L);
        assertThat(libraryEntryDTO1).isNotEqualTo(libraryEntryDTO2);
        libraryEntryDTO1.setId(null);
        assertThat(libraryEntryDTO1).isNotEqualTo(libraryEntryDTO2);
    }
}
