package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // The iterator is created with a dotted name. By default the iterator is positioned
        // after the last segment, therefore previousSegmentEquals should compare against the
        // last segment ("bar").
        NameIterator it = new NameIterator("foo.bar");

        // Positive case – the previous segment exactly matches the supplied substring.
        assertTrue("The previous segment should equal \"bar\"",
                it.previousSegmentEquals("bar", 0, 3));

        // Negative case – the previous segment does not match the supplied substring.
        assertFalse("The previous segment should not equal \"baz\"",
                it.previousSegmentEquals("baz", 0, 3));

        // Using an offset/length that points to the same characters inside a larger string.
        String other = "xxbarxx";
        // offset 2, length 3 -> the substring "bar"
        assertTrue("The previous segment should equal the substring \"bar\" inside a larger string",
                it.previousSegmentEquals(other, 2, 3));

        // Mismatch when the length is longer than the actual segment.
        assertFalse("A longer substring cannot match the previous segment",
                it.previousSegmentEquals("barbaz", 0, 6));
    }
}
