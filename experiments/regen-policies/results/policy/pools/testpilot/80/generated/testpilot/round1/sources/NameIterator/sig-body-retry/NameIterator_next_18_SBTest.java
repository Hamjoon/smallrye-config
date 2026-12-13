package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code NameIterator#next(int)} method.
 * The method is expected to invoke {@code next()} the specified number of times,
 * advancing the iterator accordingly.
 */
public class NameIterator_next_18_SBTest {

    @Test
    public void testNext() {
        // Create a NameIterator over three segments.
        NameIterator original = new NameIterator("one.two.three");

        // Spy on the instance so we can verify how many times the zero‑arg next() is called.
        NameIterator iterator = Mockito.spy(original);

        // Clear any interactions that might have happened during construction.
        Mockito.clearInvocations(iterator);

        // Advance two segments using the method under test.
        iterator.next(2);

        // Verify that the zero‑arg next() method was invoked exactly twice.
        Mockito.verify(iterator, Mockito.times(2)).next();

        // After advancing two segments, the current segment should be the last one.
        assertEquals("three", iterator.get());

        // Consume the last segment.
        iterator.next();

        // No more segments should be left.
        assertFalse(iterator.hasNext());
    }
}
