package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_STest {

    @Test
    public void testGetPreviousStart() {
        // Multi‑segment name
        NameIterator multi = new NameIterator("foo.bar");

        // Before any call to next() the iterator does not have a previous segment.
        // The current implementation throws NoSuchElementException in this state.
        assertThrows(NoSuchElementException.class, multi::getPreviousStart);

        // First segment
        assertTrue(multi.hasNext());
        multi.next();
        // After the first next() the previous start should point to the beginning of "foo"
        assertEquals(0, multi.getPreviousStart());

        // Second segment
        assertTrue(multi.hasNext());
        multi.next();
        // After the second next() the previous start should point to the beginning of "bar"
        assertEquals(4, multi.getPreviousStart());

        // No more segments – hasNext() should now be false and the previous start stays unchanged
        assertFalse(multi.hasNext());
        assertEquals(4, multi.getPreviousStart());

        // Single‑segment name
        NameIterator single = new NameIterator("single");

        // Same behaviour before the first next()
        assertThrows(NoSuchElementException.class, single::getPreviousStart);

        assertTrue(single.hasNext());
        single.next();
        // After the first (and only) next() the previous start should be 0
        assertEquals(0, single.getPreviousStart());

        // No further segments
        assertFalse(single.hasNext());
        assertEquals(0, single.getPreviousStart());
    }
}
