package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_goToStart_2_STest {

    @Test
    public void testGoToStart() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Initially the iterator should be positioned at the start
        assertTrue("Iterator should be at start initially", iterator.isAtStart());

        // Advance to the first segment and remember it
        String firstSegment = iterator.next(); // should be "foo"
        assertEquals("First segment should be 'foo'", "foo", firstSegment);
        assertFalse("Iterator should no longer be at start after one next()", iterator.isAtStart());

        // Advance to the second segment
        String secondSegment = iterator.next(); // should be "bar"
        assertEquals("Second segment should be 'bar'", "bar", secondSegment);

        // Now reset the iterator to the start
        iterator.goToStart();

        // After resetting, the iterator must report being at the start again
        assertTrue("Iterator should be at start after goToStart()", iterator.isAtStart());

        // The next call should return the original first segment again
        String firstAgain = iterator.next();
        assertEquals("First segment after goToStart should be the same as before", firstSegment, firstAgain);
    }
}
