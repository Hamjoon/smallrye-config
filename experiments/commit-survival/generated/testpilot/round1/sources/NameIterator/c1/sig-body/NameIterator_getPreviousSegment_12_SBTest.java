package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_SBTest {

    @Test
    public void testGetPreviousSegment() {
        // Create a NameIterator for a simple dotted name
        NameIterator iterator = new NameIterator("my.prop.name");

        // The first call should return the last segment ("name")
        String first = iterator.getPreviousSegment();
        assertEquals("name", first);

        // The second call should return the previous segment ("prop")
        String second = iterator.getPreviousSegment();
        assertEquals("prop", second);

        // The third call should return the first segment ("my")
        String third = iterator.getPreviousSegment();
        assertEquals("my", third);

        // No more segments are left – the method should return null
        String fourth = iterator.getPreviousSegment();
        assertNull(fourth);
    }
}
