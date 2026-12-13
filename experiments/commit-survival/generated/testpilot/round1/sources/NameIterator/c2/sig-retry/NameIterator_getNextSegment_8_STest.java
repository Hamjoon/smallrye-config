package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NameIterator_getNextSegment_8_STest {

    @Test
    public void testGetNextSegment() {
        // A name with simple segments and an indexed segment
        NameIterator iterator = new NameIterator("foo.bar[0].baz");

        // First segment
        assertEquals("foo", iterator.getNextSegment());
        // advance to the next segment
        iterator.next();

        // Second segment – the array index is part of the segment
        assertEquals("bar[0]", iterator.getNextSegment());
        // advance to the next segment
        iterator.next();

        // Third (final) segment
        assertEquals("baz", iterator.getNextSegment());
        // advance past the last segment
        iterator.next();

        // After the last segment there is nothing left; getNextSegment should return null
        assertThat(iterator.getNextSegment(), Matchers.nullValue());
    }
}
