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

        // Empty name – according to the current implementation hasNext() returns true initially
        NameIterator emptyIterator = new NameIterator("");
        assertTrue("hasNext() should be true for an empty name (no characters have been consumed yet)",
                emptyIterator.hasNext());

        // Consuming the (non‑existent) character should make hasNext() false
        if (emptyIterator.hasNext()) {
            emptyIterator.next();
        }
        assertFalse("hasNext() should be false after attempting to consume an empty name",
                emptyIterator.hasNext());
    }
}
