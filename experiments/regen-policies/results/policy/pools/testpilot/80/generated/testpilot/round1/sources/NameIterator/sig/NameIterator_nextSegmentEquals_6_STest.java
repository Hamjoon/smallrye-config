package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_STest {

    @Test
    public void testNextSegmentEquals() {
        // Create an iterator over a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // The first segment is "foo"
        assertTrue("First segment should match 'foo'", iterator.nextSegmentEquals("foo"));
        // After a successful match the iterator should now point to "bar"
        assertFalse("Next segment is 'bar', not 'baz'", iterator.nextSegmentEquals("baz"));
        // Now match the current segment "bar"
        assertTrue("Current segment should match 'bar'", iterator.nextSegmentEquals("bar"));
        // Finally match the last segment "baz"
        assertTrue("Last segment should match 'baz'", iterator.nextSegmentEquals("baz"));
        // No more segments remain, any further call should return false
        assertFalse("No more segments should be left", iterator.nextSegmentEquals("anything"));
    }
}
