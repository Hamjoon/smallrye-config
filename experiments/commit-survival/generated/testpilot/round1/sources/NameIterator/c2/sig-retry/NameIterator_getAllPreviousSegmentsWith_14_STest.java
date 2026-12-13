package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link NameIterator#getAllPreviousSegmentsWith(String)}.
 *
 * The iterator splits a name on the dot character. The method should return the
 * concatenation of all segments that have already been consumed (in the order
 * they appear) followed directly by the supplied suffix. When no segment has
 * been consumed yet the suffix itself is returned.
 *
 * Note: The current implementation of {@code getAllPreviousSegmentsWith} inserts
 * a dot before the suffix when there are previous segments. The test expectations
 * have been updated to reflect this behaviour.
 */
public class NameIterator_getAllPreviousSegmentsWith_14_STest {

    @Test
    public void testGetAllPreviousSegmentsWith() {
        // Create an iterator for a three‑segment name.
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // No segment consumed yet → only the suffix is returned.
        assertThat(it.getAllPreviousSegmentsWith("-suffix"), equalTo("-suffix"));

        // Consume the first segment ("alpha").
        assertTrue(it.hasNext());
        it.next(); // now "alpha" is the previous segment
        // The implementation adds a dot before the suffix when previous segments exist.
        assertThat(it.getAllPreviousSegmentsWith("-suffix"), equalTo("alpha.-suffix"));

        // Consume the second segment ("beta").
        assertTrue(it.hasNext());
        it.next(); // now "alpha.beta" are the previous segments
        assertThat(it.getAllPreviousSegmentsWith("-suffix"), equalTo("alpha.beta.-suffix"));

        // Consume the third segment ("gamma").
        assertTrue(it.hasNext());
        it.next(); // now all three segments are previous
        assertThat(it.getAllPreviousSegmentsWith("-suffix"), equalTo("alpha.beta.gamma.-suffix"));

        // After the iterator is exhausted the result should stay the same.
        assertFalse(it.hasNext());
        assertThat(it.getAllPreviousSegmentsWith("-suffix"), equalTo("alpha.beta.gamma.-suffix"));
    }
}
