package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPosition_3_STest {

    @Test
    public void testGetPosition() {
        // Sample configuration name with several delimiters
        String name = "a.b.c";
        NameIterator iterator = new NameIterator(name);

        // At the very beginning the position must be 0
        assertEquals("Initial position should be 0", 0, iterator.getPosition());

        int previousPosition = iterator.getPosition();

        // Iterate over all parts and verify that the position strictly increases
        while (iterator.hasNext()) {
            // Move to the next token
            iterator.next();

            // Retrieve the token that has just been consumed
            String part = iterator.getPart();

            int currentPosition = iterator.getPosition();

            // The iterator must have moved forward after each call to next()
            assertTrue("Position should increase after consuming part '" + part + "'",
                    currentPosition > previousPosition);

            previousPosition = currentPosition;
        }

        // After the iteration the position must be equal to the length of the original string
        assertEquals("After full iteration the position should equal the string length",
                name.length(), iterator.getPosition());
    }
}
