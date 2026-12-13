package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NameIterator#next(int)}.
 */
public class NameIterator_next_18_STest {

    @Test
    public void testNext() {
        // Create an iterator over a dot‑separated name
        NameIterator iterator = new NameIterator("alpha.beta.gamma.delta");

        // The first call to next() should return the first segment
        assertEquals("alpha", iterator.next());

        // Advance by one segment (skip "beta")
        iterator.next(1);
        // The next segment should now be "gamma"
        assertEquals("gamma", iterator.next());

        // Advance by zero segments – iterator state must stay unchanged
        iterator.next(0);
        // The remaining segment should be "delta"
        assertEquals("delta", iterator.next());

        // After consuming all segments, hasNext() must be false
        assertFalse(iterator.hasNext());

        // Calling next(int) with a count larger than the remaining segments
        // should simply exhaust the iterator without throwing an exception.
        NameIterator overrun = new NameIterator("one.two");
        overrun.next(5); // skip past the end
        assertFalse(overrun.hasNext());
    }
}
