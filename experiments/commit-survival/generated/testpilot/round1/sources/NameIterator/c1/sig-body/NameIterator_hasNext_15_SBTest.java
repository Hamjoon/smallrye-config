package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_SBTest {

    @Test
    public void testHasNext() {
        // Normal non‑empty name – hasNext should be true at the start
        NameIterator iterator = new NameIterator("abc");
        assertTrue("hasNext() should be true before any consumption", iterator.hasNext());

        // Consume all characters using next()
        while (iterator.hasNext()) {
            iterator.next(); // advance the internal position
        }

        // After the last character has been consumed, hasNext must be false
        assertFalse("hasNext() should be false after the whole name has been consumed", iterator.hasNext());

        // Empty name – hasNext must be false immediately
        NameIterator emptyIterator = new NameIterator("");
        assertFalse("hasNext() should be false for an empty name", emptyIterator.hasNext());
    }
}
