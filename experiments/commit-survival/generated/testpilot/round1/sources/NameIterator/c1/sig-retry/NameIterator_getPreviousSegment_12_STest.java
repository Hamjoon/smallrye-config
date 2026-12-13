package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_STest {

    @Test
    public void testGetPreviousSegment() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Before any call to next() there is no previous segment
        assertNull("Previous segment should be null before iteration", iterator.getPreviousSegment());

        // First segment
        iterator.next(); // advance to first segment
        String first = iterator.getCurrentSegment();
        assertEquals("alpha", first);
        // After the first segment there is still no previous segment (nothing before the first)
        assertNull("Previous segment should be null after first element", iterator.getPreviousSegment());

        // Second segment
        iterator.next(); // advance to second segment
        String second = iterator.getCurrentSegment();
        assertEquals("beta", second);
        // Now the previous segment should be the first one
        assertEquals("alpha", iterator.getPreviousSegment());

        // Third segment
        iterator.next(); // advance to third segment
        String third = iterator.getCurrentSegment();
        assertEquals("gamma", third);
        // The previous segment should now be the second one
        assertEquals("beta", iterator.getPreviousSegment());
    }
}
