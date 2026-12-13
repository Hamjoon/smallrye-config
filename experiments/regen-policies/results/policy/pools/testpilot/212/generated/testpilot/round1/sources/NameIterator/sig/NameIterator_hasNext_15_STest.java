package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_STest {

    @Test
    public void testHasNext() {
        // A typical dotted name – hasNext should be true until all parts are consumed
        NameIterator it = new NameIterator("a.b.c");
        assertTrue("hasNext should be true before any iteration", it.hasNext());

        // Consume first part
        it.next();
        assertTrue("hasNext should still be true after first part", it.hasNext());

        // Consume second part
        it.next();
        assertTrue("hasNext should still be true after second part", it.hasNext());

        // Consume third (last) part
        it.next();
        assertFalse("hasNext should be false after all parts are consumed", it.hasNext());

        // Empty name – hasNext must be false immediately
        NameIterator emptyIt = new NameIterator("");
        assertFalse("hasNext should be false for an empty name", emptyIt.hasNext());
    }
}
