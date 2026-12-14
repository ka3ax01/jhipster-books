package kz.kutuphane.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import kz.kutuphane.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ShelfBookDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ShelfBookDTO.class);
        ShelfBookDTO shelfBookDTO1 = new ShelfBookDTO();
        shelfBookDTO1.setId(1L);
        ShelfBookDTO shelfBookDTO2 = new ShelfBookDTO();
        assertThat(shelfBookDTO1).isNotEqualTo(shelfBookDTO2);
        shelfBookDTO2.setId(shelfBookDTO1.getId());
        assertThat(shelfBookDTO1).isEqualTo(shelfBookDTO2);
        shelfBookDTO2.setId(2L);
        assertThat(shelfBookDTO1).isNotEqualTo(shelfBookDTO2);
        shelfBookDTO1.setId(null);
        assertThat(shelfBookDTO1).isNotEqualTo(shelfBookDTO2);
    }
}
