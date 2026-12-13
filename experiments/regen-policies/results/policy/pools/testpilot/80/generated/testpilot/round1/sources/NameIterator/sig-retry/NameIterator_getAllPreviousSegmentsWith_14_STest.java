package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegmentsWith_14_STest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // The name consists of three dot‑separated segments.
        NameIterator it = new NameIterator("foo.bar.baz");

        // No segment has been consumed yet – there are no previous segments.
        assertEquals("qux", it.getAllPreviousSegmentsWith("qux"));

        // Consume the first segment ("foo").
        assertTrue(it.hasNext());
        it.next(); // now positioned after "foo"

        // One previous segment ("foo") should be prefixed to the suffix.
        assertEquals("foo.qux", it.getAllPreviousSegmentsWith("qux"));

        // Consume the second segment ("bar").
        assertTrue(it.hasNext());
        it.next(); // now positioned after "foo.bar"

        // Two previous segments ("foo" and "bar") should be prefixed to the suffix.
        assertEquals("foo.bar.qux", it.getAllPreviousSegmentsWith("qux"));

        // Consume the third segment ("baz").
        assertTrue(it.hasNext());
        it.next(); // now positioned after "foo.bar.baz"

        // All three previous segments should be prefixed to the suffix.
        assertEquals("foo.bar.baz.qux", it.getAllPreviousSegmentsWith("qux"));

        // No more segments left.
        assertFalse(it.hasNext());
    }
}
