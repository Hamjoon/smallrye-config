package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code goToStart()} method of {@link NameIterator}.
 * The method should reset the internal cursor (field {@code pos}) to {@code -1},
 * causing the iterator to start from the beginning on the next call to {@code next()}.
 */
public class NameIterator_goToStart_2_SBTest {

    @Test
    public void testGoToStart() throws Exception {
        // Create an iterator over a simple dotted name.
        NameIterator iterator = new NameIterator("alpha.beta.gamma");

        // Advance the iterator once so that the internal position is no longer -1.
        assertTrue("Iterator should have a next element", iterator.hasNext());
        iterator.next();                     // moves pos to 0
        String first = iterator.getToken(); // retrieve the token produced by next()
        assertEquals("alpha", first);

        // Verify via reflection that the internal position is indeed not -1.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int posBefore = (int) posField.get(iterator);
        assertNotEquals("Position should have changed after next()", -1, posBefore);

        // Reset the iterator to the start.
        iterator.goToStart();

        // The internal position must now be -1.
        int posAfter = (int) posField.get(iterator);
        assertEquals("goToStart() must reset position to -1", -1, posAfter);

        // After resetting, the iterator should behave as if it were brand‑new.
        assertTrue("Iterator should have a next element after reset", iterator.hasNext());
        iterator.next();                     // move to first token again
        String firstAgain = iterator.getToken();
        assertEquals("First element after reset must be the same as the original first element",
                     "alpha", firstAgain);
    }
}
