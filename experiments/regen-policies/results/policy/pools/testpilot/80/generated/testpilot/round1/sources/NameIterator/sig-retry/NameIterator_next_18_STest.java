package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link NameIterator#next(int)}.
 *
 * The original test used the return value of {@link NameIterator#next()},
 * but in the current API {@code next()} is a {@code void} method that
 * advances the iterator. The segment that has just been consumed can be
 * obtained via {@link NameIterator#getSegment()}.
 */
public class NameIterator_next_18_STest {

    @Test
    public void testNext() {
        // Create an iterator over a dot‑separated name
        NameIterator iterator = new NameIterator("alpha.beta.gamma.delta");

        // The first call to next() should advance to the first segment
        iterator.next();                     // advance to "alpha"
        assertEquals("alpha", iterator.getSegment());

        // Advance by one segment (skip "beta")
        iterator.next(1);                    // skip "beta"
        iterator.next();                     // advance to "gamma"
        assertEquals("gamma", iterator.getSegment());

        // Advance by zero segments – iterator state must stay unchanged
        iterator.next(0);                    // no skip
        iterator.next();                     // advance to "delta"
        assertEquals("delta", iterator.getSegment());

        // After consuming all segments, hasNext() must be false
        assertFalse(iterator.hasNext());

        // Calling next(int) with a count larger than the remaining segments
        // should simply exhaust the iterator without throwing an exception.
        NameIterator overrun = new NameIterator("one.two");
        overrun.next(5);                     // skip past the end
        assertFalse(overrun.hasNext());
    }
}
