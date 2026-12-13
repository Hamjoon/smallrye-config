package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code goToStart()} method of {@link NameIterator}.
 * The method should reset the internal cursor (field {@code pos}) to {@code -1}.
 */
public class NameIterator_goToStart_2_SBTest {

    @Test
    public void testGoToStart() throws Exception {
        // Create an iterator with a simple name – the actual content is irrelevant for the test.
        NameIterator iterator = new NameIterator("some.property.name");

        // Use reflection to obtain the private {@code pos} field.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // After construction the iterator should already be at the start (pos == -1),
        // but we call goToStart() explicitly to verify the contract.
        iterator.goToStart();
        int posAfterStart = (int) posField.get(iterator);
        assertEquals("goToStart() should set pos to -1", -1, posAfterStart);

        // Advance the iterator once so that the internal position changes.
        if (iterator.hasNext()) {
            iterator.next(); // move cursor forward
        }

        // Verify that the position is no longer -1.
        int posAfterAdvance = (int) posField.get(iterator);
        assertNotEquals("Position should have changed after next()", -1, posAfterAdvance);

        // Call goToStart() again and ensure the position is reset.
        iterator.goToStart();
        int posReset = (int) posField.get(iterator);
        assertEquals("goToStart() should reset pos back to -1", -1, posReset);
    }
}
