package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // Create an iterator over a dotted name with three segments
        NameIterator it = new NameIterator("foo.bar.baz");

        // The first segment equals "foo" – should return true.
        // nextSegmentEquals only checks the current segment; we must advance manually.
        assertTrue("First segment should match \"foo\"", it.nextSegmentEquals("foo"));
        // Advance to the next segment
        it.next();

        // The second segment equals "bar" – should also return true.
        assertTrue("Second segment should match \"bar\"", it.nextSegmentEquals("bar"));
        // Advance to the next segment
        it.next();

        // The third segment is "baz". Asking for a non‑matching value should return false.
        assertFalse("Third segment does not match \"qux\"", it.nextSegmentEquals("qux"));
        // After a failed match the iterator should still be positioned on the same segment,
        // therefore a correct match now must succeed.
        assertTrue("Third segment should now match \"baz\"", it.nextSegmentEquals("baz"));
        // Advance past the last segment
        it.next();

        // The iterator is now exhausted; any further call must return false.
        assertFalse("No more segments – any match must be false", it.nextSegmentEquals("anything"));
    }
}
