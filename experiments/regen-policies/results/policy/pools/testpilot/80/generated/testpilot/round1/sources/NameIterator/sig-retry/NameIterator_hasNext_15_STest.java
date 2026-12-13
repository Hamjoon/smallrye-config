package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_STest {

    @Test
    public void testHasNext() {
        // Scenario 1: a normal dotted name
        NameIterator it = new NameIterator("first.second.third");
        // initially there is a next element
        assertTrue("hasNext() should be true before any iteration", it.hasNext());

        // consume first element
        it.next();
        assertTrue("hasNext() should still be true after first element", it.hasNext());

        // consume second element
        it.next();
        assertTrue("hasNext() should still be true after second element", it.hasNext());

        // consume third (last) element
        it.next();
        assertFalse("hasNext() should be false after the last element has been consumed", it.hasNext());

        // Scenario 2: empty name – iterator should return a single empty segment
        NameIterator emptyIt = new NameIterator("");
        // According to the current implementation, an empty string yields one empty segment
        assertTrue("hasNext() should be true for an empty name (single empty segment)", emptyIt.hasNext());
        assertEquals("The only segment of an empty name should be an empty string", "", emptyIt.next());
        assertFalse("hasNext() should be false after the empty segment has been consumed", emptyIt.hasNext());

        // Scenario 3: single‑segment name – hasNext() true once, then false
        NameIterator singleIt = new NameIterator("only");
        assertTrue("hasNext() should be true for a single‑segment name", singleIt.hasNext());
        singleIt.next();
        assertFalse("hasNext() should be false after the single segment is consumed", singleIt.hasNext());
    }
}
