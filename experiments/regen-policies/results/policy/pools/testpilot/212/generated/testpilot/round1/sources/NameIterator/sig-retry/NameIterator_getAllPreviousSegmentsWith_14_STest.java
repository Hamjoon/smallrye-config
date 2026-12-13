package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegmentsWith_14_STest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // When no segment has been consumed, there are no previous segments.
        // The method should simply return the supplied suffix.
        assertEquals("prefix", iterator.getAllPreviousSegmentsWith("prefix"));

        // Consume all segments so that the iterator is positioned after the last one.
        while (iterator.hasNext()) {
            iterator.next();
        }

        // Now the previous segments are "foo.bar.baz". The suffix should be appended
        // to those segments, separated by a dot.
        assertEquals("foo.bar.baz.qux", iterator.getAllPreviousSegmentsWith("qux"));
    }
}
