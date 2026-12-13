package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#goToStart()}.
 */
public class NameIterator_goToStart_2_SBTest {

    @Test
    public void testGoToStart() throws Exception {
        // Create an iterator with a multi‑segment name so that we can advance it.
        NameIterator iterator = new NameIterator("first.second.third");

        // Advance the iterator at least once – the internal position should become >= 0.
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next(); // move to the first segment

        // Verify via reflection that the internal position is no longer the initial -1.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int posAfterFirstNext = (int) posField.get(iterator);
        assertTrue("Position should be >= 0 after calling next()", posAfterFirstNext >= 0);

        // Now reset the iterator to the start.
        iterator.goToStart();

        // The internal position must be reset to -1.
        int posAfterReset = (int) posField.get(iterator);
        assertEquals("goToStart() should reset position to -1", -1, posAfterReset);

        // After resetting, the iterator must behave as if it were newly created.
        assertTrue("Iterator should have a next element after reset", iterator.hasNext());
        iterator.next(); // should again move to the first segment without throwing

        // Use getSegment() (the current part) rather than getName() which returns the whole name.
        String firstSegment = iterator.getSegment();
        assertEquals("first", firstSegment);
    }
}
