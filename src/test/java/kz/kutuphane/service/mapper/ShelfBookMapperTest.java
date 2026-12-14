package kz.kutuphane.service.mapper;

import static kz.kutuphane.domain.ShelfBookAsserts.*;
import static kz.kutuphane.domain.ShelfBookTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShelfBookMapperTest {

    private ShelfBookMapper shelfBookMapper;

    @BeforeEach
    void setUp() {
        shelfBookMapper = new ShelfBookMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getShelfBookSample1();
        var actual = shelfBookMapper.toEntity(shelfBookMapper.toDto(expected));
        assertShelfBookAllPropertiesEquals(expected, actual);
    }
}
