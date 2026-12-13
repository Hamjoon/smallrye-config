package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getAllPreviousSegmentsWith_14_STest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Scenario 1: multiple segments – after iterating to the last segment,
        // the method should return all previous segments joined with the supplied suffix.
        NameIterator iterator = new NameIterator("foo.bar.baz");
        while (iterator.hasNext()) {
            // Consume the next segment
            iterator.next();
            // Stop once we have just consumed the final segment
            if (!iterator.hasNext()) {
                break;
            }
        }
        String withSuffix = iterator.getAllPreviousSegmentsWith("qux");
        assertEquals("foo.bar.qux", withSuffix);

        // Scenario 2: a single‑segment name – there are no previous segments,
        // so the method should simply return the suffix.
        NameIterator singleSegment = new NameIterator("single");
        String singleResult = singleSegment.getAllPreviousSegmentsWith("suffix");
        assertEquals("suffix", singleResult);
    }
}
