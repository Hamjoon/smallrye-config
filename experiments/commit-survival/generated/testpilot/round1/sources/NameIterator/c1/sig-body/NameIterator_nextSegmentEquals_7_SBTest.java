package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // 1. Exact match of the first segment
        NameIterator it1 = NameIterator.of("foo.bar");
        assertTrue("First segment should match \"foo\"", it1.nextSegmentEquals("foo", 0, 3));

        // 2. Length longer than the first segment – should fail because delimiter is reached first
        NameIterator it2 = NameIterator.of("foo.bar");
        assertFalse("Length longer than segment should return false", it2.nextSegmentEquals("foobar", 0, 6));

        // 3. Whole name matches the whole other string (no delimiter)
        NameIterator it3 = NameIterator.of("baz");
        assertTrue("Whole name should match whole other string", it3.nextSegmentEquals("baz", 0, 3));

        // 4. Other string shorter than the segment – should fail when segment still has characters left
        NameIterator it4 = NameIterator.of("baz");
        assertFalse("Shorter other string should return false", it4.nextSegmentEquals("ba", 0, 2));

        // 5. Mismatching character inside the segment
        NameIterator it5 = NameIterator.of("qux");
        assertFalse("Mismatching character should return false", it5.nextSegmentEquals("qax", 0, 3));

        // 6. Using a non‑zero offset in the other string
        NameIterator it6 = NameIterator.of("alpha.beta");
        String other = "xxalpha";
        assertTrue("Offset handling – segment \"alpha\" should match", it6.nextSegmentEquals(other, 2, 5));

        // 7. Segment delimiter after the matching part – should be true
        NameIterator it7 = NameIterator.of("one.two.three");
        assertTrue("First segment \"one\" should match", it7.nextSegmentEquals("one", 0, 3));

        // 8. Segment delimiter but extra characters in other string – should be false
        NameIterator it8 = NameIterator.of("one.two");
        assertFalse("Extra characters after matching segment should be false", it8.nextSegmentEquals("oneX", 0, 4));
    }
}
