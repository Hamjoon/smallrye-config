package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_11_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator over a dotted name
        NameIterator it = new NameIterator("foo.bar.baz");

        // Before any call to next(), there is no previous segment
        assertFalse(it.previousSegmentEquals("foo", 0, 3));

        // Move to the first segment ("foo")
        assertTrue(it.hasNext());
        it.next();                                 // advance to first segment
        String first = it.getSegment();            // retrieve the current segment
        assertEquals("foo", first);

        // Still no previous segment after the first element
        assertFalse(it.previousSegmentEquals("foo", 0, 3));

        // Move to the second segment ("bar")
        assertTrue(it.hasNext());
        it.next();                                 // advance to second segment
        String second = it.getSegment();           // retrieve the current segment
        assertEquals("bar", second);

        // Now the previous segment is "foo"
        assertTrue(it.previousSegmentEquals("foo", 0, 3));
        // Different length – should be false
        assertFalse(it.previousSegmentEquals("fo", 0, 2));
        // Same length but different content – should be false
        assertFalse(it.previousSegmentEquals("baz", 0, 3));

        // Move to the third segment ("baz")
        assertTrue(it.hasNext());
        it.next();                                 // advance to third segment
        String third = it.getSegment();            // retrieve the current segment
        assertEquals("baz", third);

        // Previous segment is now "bar"
        assertTrue(it.previousSegmentEquals("bar", 0, 3));
        // Verify that a mismatching substring fails
        assertFalse(it.previousSegmentEquals("foo", 0, 3));
    }
}
