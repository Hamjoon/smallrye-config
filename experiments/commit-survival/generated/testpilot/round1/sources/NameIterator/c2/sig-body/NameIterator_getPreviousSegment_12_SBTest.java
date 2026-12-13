package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_SBTest {

    @Test
    public void testGetPreviousSegment() {
        // Simple multi‑segment name – should return the last segment.
        NameIterator it1 = new NameIterator("foo.bar.baz");
        assertEquals("baz", it1.getPreviousSegment());

        // Single segment – the whole name is returned.
        NameIterator it2 = new NameIterator("single");
        assertEquals("single", it2.getPreviousSegment());

        // Empty name – should return an empty string.
        NameIterator it3 = new NameIterator("");
        assertEquals("", it3.getPreviousSegment());

        // Name with a leading delimiter – the last segment is still the trailing part.
        NameIterator it4 = new NameIterator(".leading");
        assertEquals("leading", it4.getPreviousSegment());

        // Name with a trailing delimiter – the segment after the last delimiter is empty.
        NameIterator it5 = new NameIterator("trailing.");
        assertEquals("", it5.getPreviousSegment());

        // Name with consecutive delimiters – the last non‑empty segment is returned.
        NameIterator it6 = new NameIterator("a..b");
        assertEquals("b", it6.getPreviousSegment());

        // Verify that repeated calls do not change the result (method is stateless).
        NameIterator it7 = new NameIterator("x.y");
        assertEquals("y", it7.getPreviousSegment());
        assertEquals("y", it7.getPreviousSegment());
    }
}
