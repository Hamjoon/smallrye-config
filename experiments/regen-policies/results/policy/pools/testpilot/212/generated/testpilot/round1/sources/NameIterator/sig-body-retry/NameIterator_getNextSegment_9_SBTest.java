package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment() {
        // Prepare a NameIterator with a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // -----------------------------------------------------------------
        // First segment – getNextSegment returns the current segment without
        // advancing the iterator.  Therefore we do **not** call iterator.next()
        // before the first call.
        // -----------------------------------------------------------------
        StringBuilder sb1 = new StringBuilder();
        StringBuilder ret1 = iterator.getNextSegment(sb1);
        assertSame("The returned StringBuilder should be the same instance passed in", sb1, ret1);
        assertEquals("First segment should be 'foo'", "foo", sb1.toString());

        // Advance the iterator to the second segment.
        // iterator.next() returns the current segment (which we already read)
        // and moves the internal cursor forward.
        iterator.next();

        // -----------------------------------------------------------------
        // Second segment – after the explicit advance the iterator now points
        // to the second token.
        // -----------------------------------------------------------------
        StringBuilder sb2 = new StringBuilder();
        StringBuilder ret2 = iterator.getNextSegment(sb2);
        assertSame(sb2, ret2);
        assertEquals("Second segment should be 'bar'", "bar", sb2.toString());

        // Advance to the third segment.
        iterator.next();

        // -----------------------------------------------------------------
        // Third (last) segment
        // -----------------------------------------------------------------
        StringBuilder sb3 = new StringBuilder();
        StringBuilder ret3 = iterator.getNextSegment(sb3);
        assertSame(sb3, ret3);
        assertEquals("Third segment should be 'baz'", "baz", sb3.toString());

        // No more segments – after consuming the last token we advance once more.
        iterator.next();

        // -----------------------------------------------------------------
        // When no more segments are present the builder should stay empty.
        // -----------------------------------------------------------------
        StringBuilder sb4 = new StringBuilder();
        StringBuilder ret4 = iterator.getNextSegment(sb4);
        assertSame(sb4, ret4);
        assertEquals("When no more segments are present the builder should stay empty", "", sb4.toString());
    }
}
