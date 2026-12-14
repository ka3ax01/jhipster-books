package kz.kutuphane.domain;

import static kz.kutuphane.domain.ShelfTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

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
}
