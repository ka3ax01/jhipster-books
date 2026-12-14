package kz.kutuphane.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ShelfTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Shelf getShelfSample1() {
        return new Shelf().id(1L).name("name1");
    }

    public static Shelf getShelfSample2() {
        return new Shelf().id(2L).name("name2");
    }

    public static Shelf getShelfRandomSampleGenerator() {
        return new Shelf().id(longCount.incrementAndGet()).name(UUID.randomUUID().toString());
    }
}
