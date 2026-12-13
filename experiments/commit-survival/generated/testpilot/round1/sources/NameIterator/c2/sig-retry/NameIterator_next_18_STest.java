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
        assertTrue(iterator.hasNext());
        assertEquals("alpha", iterator.next());

        // Advance by one segment using the bulk‑skip method and verify the new current segment
        iterator.next(1);               // skips "beta" without returning it
        assertTrue(iterator.hasNext());
        assertEquals("beta", iterator.next());

        // Advance to the last segment and verify it
        assertTrue(iterator.hasNext());
        assertEquals("gamma", iterator.next());

        // After moving past the last segment there is no current segment;
        // the iterator should report that it has no further elements.
        assertFalse(iterator.hasNext());

        // Verify that skipping two segments from a fresh iterator lands on the last one
        NameIterator check = new NameIterator("alpha.beta.gamma");
        check.next(2);                  // skip "alpha" and "beta"
        assertTrue(check.hasNext());
        assertEquals("gamma", check.next());
        assertFalse(check.hasNext());
    }
}
