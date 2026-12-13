package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator over a dotted name with three segments
        NameIterator it = new NameIterator("foo.bar.baz");

        // Before any call to next() there is no previous segment
        assertFalse("No previous segment should be present before iteration",
                it.previousSegmentEquals("foo"));

        // First segment: "foo"
        it.next();                                 // advance to first segment
        String first = it.getSegment();            // retrieve the current segment
        assertEquals("foo", first);
        // Still no previous segment after the first call
        assertFalse("Previous segment should still be absent after first segment",
                it.previousSegmentEquals("foo"));

        // Second segment: "bar"
        it.next();                                 // advance to second segment
        String second = it.getSegment();           // retrieve the current segment
        assertEquals("bar", second);
        // Now the previous segment is "foo"
        assertTrue("Previous segment should be 'foo' after reading 'bar'",
                it.previousSegmentEquals("foo"));
        // It must not match any other value
        assertFalse("Previous segment should not be 'baz' after reading 'bar'",
                it.previousSegmentEquals("baz"));

        // Third segment: "baz"
        it.next();                                 // advance to third segment
        String third = it.getSegment();            // retrieve the current segment
        assertEquals("baz", third);
        // The previous segment is now "bar"
        assertTrue("Previous segment should be 'bar' after reading 'baz'",
                it.previousSegmentEquals("bar"));
        // It must not match the first segment any longer
        assertFalse("Previous segment should not be 'foo' after reading 'baz'",
                it.previousSegmentEquals("foo"));
    }
}
