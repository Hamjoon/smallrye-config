package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("foo.bar.baz");

        // Before any segment is read there is no previous segment
        assertFalse("No previous segment should be present initially",
                it.previousSegmentEquals("foo"));

        // Read the first segment ("foo")
        String first = it.next(); // use the correct iterator method
        assertEquals("foo", first);
        // Still no previous segment after the first call
        assertFalse("Previous segment should still be absent after first segment",
                it.previousSegmentEquals("foo"));

        // Read the second segment ("bar")
        String second = it.next(); // use the correct iterator method
        assertEquals("bar", second);
        // Now the previous segment is "foo"
        assertTrue("Previous segment should match \"foo\" after reading second segment",
                it.previousSegmentEquals("foo"));
        assertFalse("Previous segment should not match \"bar\" after reading second segment",
                it.previousSegmentEquals("bar"));

        // Read the third segment ("baz")
        String third = it.next(); // use the correct iterator method
        assertEquals("baz", third);
        // Now the previous segment is "bar"
        assertTrue("Previous segment should match \"bar\" after reading third segment",
                it.previousSegmentEquals("bar"));
        assertFalse("Previous segment should not match \"foo\" after reading third segment",
                it.previousSegmentEquals("foo"));

        // After the iterator is exhausted, the last previous segment remains unchanged
        assertTrue("After exhaustion, previous segment should still be \"bar\"",
                it.previousSegmentEquals("bar"));
    }
}
