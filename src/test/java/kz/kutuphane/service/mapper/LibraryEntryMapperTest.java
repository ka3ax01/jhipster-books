package kz.kutuphane.service.mapper;

import static kz.kutuphane.domain.LibraryEntryAsserts.*;
import static kz.kutuphane.domain.LibraryEntryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryEntryMapperTest {

    private LibraryEntryMapper libraryEntryMapper;

    @BeforeEach
    void setUp() {
        libraryEntryMapper = new LibraryEntryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLibraryEntrySample1();
        var actual = libraryEntryMapper.toEntity(libraryEntryMapper.toDto(expected));
        assertLibraryEntryAllPropertiesEquals(expected, actual);
    }
}
