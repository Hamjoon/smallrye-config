package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_STest {

    @Test
    public void testNextSegmentEquals() {
        // 1. Simple true match on the first segment
        NameIterator it = new NameIterator("foo.bar.baz");
        assertTrue(it.nextSegmentEquals("foo", 0, 3));
        // the iterator must not have advanced – the next call should still return "foo"
        assertEquals("foo", it.nextSegment());

        // 2. Length mismatch – segment is longer than the supplied substring
        it = new NameIterator("foobar.qux");
        assertFalse(it.nextSegmentEquals("foo", 0, 3));

        // 3. Different characters – same length but not equal
        it = new NameIterator("foo.bar");
        assertFalse(it.nextSegmentEquals("fop", 0, 3));

        // 4. Match with a non‑zero offset in the other string
        it = new NameIterator("alpha.beta");
        String other = "xxalphaYY";
        // "alpha" starts at offset 2 and has length 5
        assertTrue(it.nextSegmentEquals(other, 2, 5));
        // iterator still points to the first segment
        assertEquals("alpha", it.nextSegment());

        // 5. Last segment matches exactly
        it = new NameIterator("last");
        assertTrue(it.nextSegmentEquals("lastword", 0, 4));

        // 6. Supplied length exceeds the actual segment length – should be false
        it = new NameIterator("last");
        assertFalse(it.nextSegmentEquals("lastword", 0, 5));

        // 7. Empty name – there is no segment to compare, must return false
        it = new NameIterator("");
        assertFalse(it.nextSegmentEquals("anything", 0, 1));
    }
}
