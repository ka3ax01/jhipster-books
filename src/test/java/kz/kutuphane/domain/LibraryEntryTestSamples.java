package kz.kutuphane.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class LibraryEntryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static LibraryEntry getLibraryEntrySample1() {
        return new LibraryEntry().id(1L);
    }

    public static LibraryEntry getLibraryEntrySample2() {
        return new LibraryEntry().id(2L);
    }

    public static LibraryEntry getLibraryEntryRandomSampleGenerator() {
        return new LibraryEntry().id(longCount.incrementAndGet());
    }
}
