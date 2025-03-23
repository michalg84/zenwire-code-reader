package com.galka.hid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MappedTest {

    @Test
    void withPrefix() {
        final Mapped mapped = new Mapped("prefixKKlJ675", Status.TEXT_MAPPING_FINISHED, null);
        assertEquals("KKlJ675", mapped.getResultWithoutPrefix("prefix"));
    }

    @Test
    void withoutPrefix() {
        final Mapped mapped = new Mapped("KKlJ675", Status.TEXT_MAPPING_FINISHED, null);
        assertEquals("KKlJ675", mapped.getResultWithoutPrefix("prefix"));
    }

    @Test
    void noPrefix() {
        final Mapped mapped = new Mapped("prefixKKlJ675", Status.TEXT_MAPPING_FINISHED, null);
        assertEquals("prefixKKlJ675", mapped.getResultWithoutPrefix(""));
    }
}