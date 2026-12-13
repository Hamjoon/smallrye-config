package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_STest {

    @Test
    public void testPreviousSegmentEquals() {
        // Create an iterator for a dotted name
        NameIterator it = new NameIterator("first.second.third");

        // No segment has been visited yet – there is no previous segment
        assertFalse("No previous segment should be present before any iteration",
                it.previousSegmentEquals("first"));

        // Visit the first segment
        assertEquals("first", it.next());

        // Still no previous segment after the first call to next()
        assertFalse("Previous segment should still be absent after first next()",
                it.previousSegmentEquals("first"));

        // Visit the second segment
        assertEquals("second", it.next());

        // Now the previous segment is "first"
        assertTrue("Previous segment should be 'first' after second next()",
                it.previousSegmentEquals("first"));
        assertFalse("Previous segment should not be 'second' after second next()",
                it.previousSegmentEquals("second"));

        // Visit the third segment
        assertEquals("third", it.next());

        // The previous segment is now "second"
        assertTrue("Previous segment should be 'second' after third next()",
                it.previousSegmentEquals("second"));
        assertFalse("Previous segment should not be 'first' after third next()",
                it.previousSegmentEquals("first"));
    }
}
