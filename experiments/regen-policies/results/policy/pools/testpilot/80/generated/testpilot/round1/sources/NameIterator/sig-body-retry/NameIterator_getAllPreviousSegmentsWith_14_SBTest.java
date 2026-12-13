package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link NameIterator#getAllPreviousSegmentsWith(String)}.
 */
public class NameIterator_getAllPreviousSegmentsWith_14_SBTest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // -----------------------------------------------------------------
        // Scenario 1 – the iterator reports no previous segment (position == -1)
        // -----------------------------------------------------------------
        NameIterator iteratorNoPrev = new NameIterator("any.name");
        // By default a freshly created iterator is at position -1, i.e. no previous segment.
        String suffix = "suffixValue";
        assertEquals("When position is -1 the suffix should be returned unchanged",
                suffix,
                iteratorNoPrev.getAllPreviousSegmentsWith(suffix));

        // -----------------------------------------------------------------
        // Scenario 2 – there is a previous segment (position >= 0)
        // -----------------------------------------------------------------
        // name = "my.prop.name"
        NameIterator iteratorPrev = new NameIterator("my.prop.name");
        // Advance the iterator once so that its internal position points to the first dot
        // (index 2). After this call the iterator's state matches the situation we want to test.
        iteratorPrev.next(); // moves position to the index of the first '.'

        String expected = "my." + suffix;
        assertEquals("When position >= 0 the method should return the prefix up to the position "
                        + "followed by a dot and the supplied suffix",
                expected,
                iteratorPrev.getAllPreviousSegmentsWith(suffix));
    }
}
