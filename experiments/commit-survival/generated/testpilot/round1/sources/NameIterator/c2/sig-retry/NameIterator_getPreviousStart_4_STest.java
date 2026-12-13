package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_STest {

    @Test
    public void testGetPreviousStart() {
        // The name to be iterated
        String name = "alpha.beta.gamma";

        // Create the iterator
        NameIterator iterator = new NameIterator(name);

        // First segment: "alpha"
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                                 // advance to first segment
        String first = iterator.getSegment();            // retrieve the segment
        assertEquals("alpha", first);
        // After the first call, previous start should be the index of the first segment (0)
        assertEquals(0, iterator.getPreviousStart());

        // Second segment: "beta"
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                                 // advance to second segment
        String second = iterator.getSegment();           // retrieve the segment
        assertEquals("beta", second);
        // The start index of "beta" is just after the first dot (index 6)
        assertEquals(6, iterator.getPreviousStart());

        // Third segment: "gamma"
        assertTrue("Iterator should have a third element", iterator.hasNext());
        iterator.next();                                 // advance to third segment
        String third = iterator.getSegment();            // retrieve the segment
        assertEquals("gamma", third);
        // The start index of "gamma" is just after the second dot (index 11)
        assertEquals(11, iterator.getPreviousStart());

        // No more segments
        assertFalse("Iterator should be exhausted", iterator.hasNext());
        // The previous start should still point to the start of the last segment
        assertEquals(11, iterator.getPreviousStart());
    }
}
