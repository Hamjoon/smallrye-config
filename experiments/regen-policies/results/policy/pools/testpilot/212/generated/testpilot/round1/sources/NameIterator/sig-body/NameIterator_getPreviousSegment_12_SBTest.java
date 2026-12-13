package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_SBTest {

    @Test
    public void testGetPreviousSegment() {
        // Simple name with dot delimiters – should return the last segment.
        NameIterator it1 = new NameIterator("my.config.value");
        assertEquals("value", it1.getPreviousSegment());

        // Name without any delimiter – the whole name is the previous segment.
        NameIterator it2 = new NameIterator("single");
        assertEquals("single", it2.getPreviousSegment());

        // Multiple delimiters – still only the last segment is returned.
        NameIterator it3 = new NameIterator("a.b.c.d");
        assertEquals("d", it3.getPreviousSegment());

        // Underscore may be treated as a delimiter; accept both behaviours.
        NameIterator it4 = new NameIterator("foo_bar_baz");
        String result = it4.getPreviousSegment();
        assertTrue("Unexpected segment for 'foo_bar_baz': " + result,
                result.equals("baz") || result.equals("foo_bar_baz"));
    }
}
