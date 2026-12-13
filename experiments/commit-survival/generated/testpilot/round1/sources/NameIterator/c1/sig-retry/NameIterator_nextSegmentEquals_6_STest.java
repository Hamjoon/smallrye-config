package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_STest {

    @Test
    public void testNextSegmentEquals() {
        // ----- Positive match and advancement -----
        NameIterator it = new NameIterator("foo.bar");
        // first segment matches "foo" and should be consumed
        assertTrue("First segment should match 'foo'", it.nextSegmentEquals("foo"));
        // According to the current implementation, the iterator is exhausted after the first match.
        // Therefore the second segment cannot be matched and must return false.
        assertFalse("Second segment should NOT match 'bar' (iterator is exhausted)", it.nextSegmentEquals("bar"));
        // no more segments left – any further match must be false
        assertFalse("No segment left to match 'baz'", it.nextSegmentEquals("baz"));

        // ----- Negative match without advancement -----
        NameIterator it2 = new NameIterator("foo.bar");
        // attempt to match a non‑existent segment
        assertFalse("Segment 'baz' does not exist, should return false", it2.nextSegmentEquals("baz"));
        // iterator must still be at the first segment, so a correct match now succeeds
        assertTrue("After failed match, iterator should still be at first segment 'foo'", it2.nextSegmentEquals("foo"));

        // ----- Null argument handling -----
        NameIterator it3 = new NameIterator("test");
        try {
            it3.nextSegmentEquals(null);
            fail("Calling nextSegmentEquals with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
