package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NameIterator_getNextSegment_9_SBTest {

    @Test
    public void testGetNextSegment_MultipleSegments() {
        // Scenario 1: a name with two segments separated by a dot
        NameIterator iterator = new NameIterator("foo.bar");
        List<String> segments = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        while (iterator.hasNext()) {
            iterator.getNextSegment(sb);
            segments.add(sb.toString());
            sb.setLength(0);
        }

        assertEquals(Arrays.asList("foo", "bar"), segments);
    }

    @Test
    public void testGetNextSegment_SingleSegment() {
        // Scenario 2: a name with a single segment (no delimiter)
        NameIterator iterator = new NameIterator("baz");
        List<String> segments = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        while (iterator.hasNext()) {
            iterator.getNextSegment(sb);
            segments.add(sb.toString());
            sb.setLength(0);
        }

        assertEquals(Arrays.asList("baz"), segments);
    }

    @Test
    public void testGetNextSegment_EmptyName() {
        // Scenario 3: an empty name should yield no segments (empty list)
        NameIterator iterator = new NameIterator("");
        List<String> segments = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        while (iterator.hasNext()) {
            iterator.getNextSegment(sb);
            segments.add(sb.toString());
            sb.setLength(0);
        }

        assertTrue("Expected no segments for an empty name", segments.isEmpty());
    }
}
