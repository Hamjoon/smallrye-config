package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link NameIterator#next()} method.
 * The test verifies that the internal cursor (field {@code pos}) is advanced
 * after invoking {@code next()}.
 */
public class NameIterator_next_17_SBTest {

    @Test
    public void testNext() throws Exception {
        // Create an iterator for a simple dotted name.
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Access the private field that stores the current position.
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Record the initial position.
        int initialPos = (int) posField.get(iterator);

        // First call to next() should move the cursor forward.
        iterator.next();
        int afterFirstNext = (int) posField.get(iterator);
        assertTrue("Position should advance after first next()", afterFirstNext > initialPos);

        // Second call to next() should advance it further.
        iterator.next();
        int afterSecondNext = (int) posField.get(iterator);
        assertTrue("Position should advance after second next()", afterSecondNext > afterFirstNext);
    }
}
