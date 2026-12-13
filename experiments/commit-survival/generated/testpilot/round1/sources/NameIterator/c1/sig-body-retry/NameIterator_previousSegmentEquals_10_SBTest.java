package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_previousSegmentEquals_10_SBTest {

    @Test
    public void testPreviousSegmentEquals() {
        // The name consists of three segments separated by '.'
        NameIterator it = new NameIterator("foo.bar.baz");

        // Move to the first segment ("foo")
        it.next(); // iterator is positioned after "foo"
        // At this point there is still no previous segment, so we must not call previousSegmentEquals()
        // (the method throws NoSuchElementException when no previous segment exists)

        // Move to the second segment ("bar")
        it.next(); // iterator is positioned after "bar"
        // The previous segment is now "foo"
        assertTrue("Previous segment should be 'foo' after second next()", it.previousSegmentEquals("foo"));
        assertFalse("Previous segment should not be 'bar' after second next()", it.previousSegmentEquals("bar"));
        assertFalse("Previous segment should not match a longer string", it.previousSegmentEquals("foo.bar"));

        // Move to the third segment ("baz")
        it.next(); // iterator is positioned after "baz"
        // The previous segment is now "bar"
        assertTrue("Previous segment should be 'bar' after third next()", it.previousSegmentEquals("bar"));
        assertFalse("Previous segment should not be 'foo' after third next()", it.previousSegmentEquals("foo"));
    }
}
