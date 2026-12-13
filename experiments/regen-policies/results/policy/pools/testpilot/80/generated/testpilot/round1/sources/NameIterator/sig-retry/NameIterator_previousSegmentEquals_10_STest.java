package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create a NameIterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // No segment has been visited yet – previousSegmentEquals should be false for any input
        assertFalse("Before any next() call, previousSegmentEquals must be false",
                iterator.previousSegmentEquals("foo"));

        // Move to the first segment ("foo")
        iterator.next();                     // advance to first segment
        String first = iterator.getSegment(); // retrieve the current segment
        assertEquals("foo", first);
        // The previous segment is now "foo"
        assertTrue("previousSegmentEquals should return true for the just‑visited segment",
                iterator.previousSegmentEquals("foo"));
        assertFalse("previousSegmentEquals should return false for a non‑matching segment",
                iterator.previousSegmentEquals("bar"));

        // Move to the second segment ("bar")
        iterator.next();                     // advance to second segment
        String second = iterator.getSegment(); // retrieve the current segment
        assertEquals("bar", second);
        // The previous segment is still "foo"
        assertTrue("previousSegmentEquals should still match the first segment after moving forward",
                iterator.previousSegmentEquals("foo"));
        assertFalse("previousSegmentEquals should not match the current segment",
                iterator.previousSegmentEquals("bar"));

        // Move to the third segment ("baz")
        iterator.next();                     // advance to third segment
        String third = iterator.getSegment(); // retrieve the current segment
        assertEquals("baz", third);
        // The previous segment is now "bar"
        assertTrue("previousSegmentEquals should now match the second segment",
                iterator.previousSegmentEquals("bar"));
        assertFalse("previousSegmentEquals should not match any other segment",
                iterator.previousSegmentEquals("foo"));
    }
}
