package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class NameIterator_next_18_STest {

    @Test
    public void testNext() {
        // Create an iterator for a dotted name with three segments
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // The iterator should start at the first segment
        assertEquals("alpha", iterator.getSegment());

        // Advance by one segment and verify the new current segment
        iterator.next(1);
        assertEquals("beta", iterator.getSegment());

        // Advance by the remaining two segments in a single call
        iterator.next(2);
        // After moving past the last segment there is no current segment;
        // the iterator should report that it has no further elements.
        assertFalse(iterator.hasNext());

        // However, the internal state after the last successful move should
        // point to the last segment ("gamma").
        // To verify this we move back one step using a fresh iterator.
        NameIterator check = new NameIterator("alpha.beta.gamma");
        check.next(2); // skip "alpha" and "beta"
        assertEquals("gamma", check.getSegment());
    }
}
