package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_STest {

    @Test
    public void testGetPreviousStart() {
        // Multi‑segment name
        NameIterator multi = new NameIterator("foo.bar");
        // Before any call to next() the previous start must be the sentinel value (-1)
        assertEquals(-1, multi.getPreviousStart());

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
        assertEquals(-1, single.getPreviousStart());

        assertTrue(single.hasNext());
        single.next();
        // After the first (and only) next() the previous start should be 0
        assertEquals(0, single.getPreviousStart());

        // No further segments
        assertFalse(single.hasNext());
        assertEquals(0, single.getPreviousStart());
    }
}
