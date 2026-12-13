package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NameIterator_getPosition_3_SBDTest {

    @Test
    public void testGetPosition() {
        // The iterator should start with a cursor position of -1
        NameIterator iterator = new NameIterator("a.b.c");
        assertEquals("Initial position should be -1", -1, iterator.getPosition());

        String name = "a.b.c";
        int previousPos = -1;

        // Iterate through all segments and verify that the position moves forward
        while (iterator.hasNext()) {
            iterator.next();                     // advance the iterator
            String segment = iterator.getSegment(); // retrieve the current segment
            int currentPos = iterator.getPosition();

            // The position must always be within the bounds of the original string
            assertThat("Position must be between 0 and name length after a call to next()",
                    currentPos, allOf(greaterThanOrEqualTo(0), lessThanOrEqualTo(name.length())));

            // The position must strictly increase with each call to next()
            assertTrue("Position should increase after each next()", currentPos > previousPos);
            previousPos = currentPos;
        }

        // After the last element has been consumed, the cursor should be at the end of the string
        assertEquals("After iteration the position should be at the end of the string",
                name.length(), iterator.getPosition());

        // No more elements should be available
        assertFalse("Iterator should report no more elements", iterator.hasNext());
    }
}
