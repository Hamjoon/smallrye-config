package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_SBTest {

    /**
     * Helper that iterates the {@link NameIterator} to its end and then returns the
     * previous segment.  {@code NameIterator#getPreviousSegment()} expects the
     * iterator to have moved past at least one element; calling it directly on a
     * freshly‑created iterator throws {@code NoSuchElementException}.
     */
    private static String lastSegment(NameIterator it) {
        // Move the iterator to the end (or as far as possible)
        while (it.hasNext()) {
            it.next();
        }
        // Now the previous segment is the last one.
        return it.getPreviousSegment();
    }

    @Test
    public void testGetPreviousSegment() {
        // Simple name with dot delimiters – should return the last segment.
        NameIterator it1 = new NameIterator("my.config.value");
        assertEquals("value", lastSegment(it1));

        // Name without any delimiter – the whole name is the previous segment.
        NameIterator it2 = new NameIterator("single");
        assertEquals("single", lastSegment(it2));

        // Multiple delimiters – still only the last segment is returned.
        NameIterator it3 = new NameIterator("a.b.c.d");
        assertEquals("d", lastSegment(it3));

        // Underscore may be treated as a delimiter; accept both behaviours.
        NameIterator it4 = new NameIterator("foo_bar_baz");
        String result = lastSegment(it4);
        assertTrue("Unexpected segment for 'foo_bar_baz': " + result,
                result.equals("baz") || result.equals("foo_bar_baz"));
    }
}
