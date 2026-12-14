package kz.kutuphane.service.mapper;

import static kz.kutuphane.domain.ShelfAsserts.*;
import static kz.kutuphane.domain.ShelfTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShelfMapperTest {

    private ShelfMapper shelfMapper;

    @BeforeEach
    void setUp() {
        shelfMapper = new ShelfMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getShelfSample1();
        var actual = shelfMapper.toEntity(shelfMapper.toDto(expected));
        assertShelfAllPropertiesEquals(expected, actual);
    }
}
