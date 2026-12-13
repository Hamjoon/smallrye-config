package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_appendTo_22_SBTest {

    @Test
    public void testAppendTo() {
        // Create a NameIterator for a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Advance the iterator two steps so that the "previous segments" are "alpha.beta"
        assertTrue(iterator.hasNext());
        iterator.next(); // now at "beta"
        assertTrue(iterator.hasNext());
        iterator.next(); // now at "gamma"

        // Build a StringBuilder and invoke appendTo
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);

        // The StringBuilder should now contain the concatenated previous segments
        assertEquals("alpha.beta", sb.toString());
    }
}
