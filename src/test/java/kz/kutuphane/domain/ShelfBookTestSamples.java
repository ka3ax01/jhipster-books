package kz.kutuphane.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class ShelfBookTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ShelfBook getShelfBookSample1() {
        return new ShelfBook().id(1L);
    }

    public static ShelfBook getShelfBookSample2() {
        return new ShelfBook().id(2L);
    }

    public static ShelfBook getShelfBookRandomSampleGenerator() {
        return new ShelfBook().id(longCount.incrementAndGet());
    }
}
