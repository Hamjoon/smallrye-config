package io.smallrye.config;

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
        iterator.next();                         // move to first segment
        String firstSegment = iterator.getCurrent(); // retrieve the segment
        assertEquals("First segment should be 'foo'", "foo", firstSegment);
        assertFalse("Iterator should no longer be at start after one next()", iterator.isAtStart());

        // Advance to the second segment
        iterator.next();                         // move to second segment
        String secondSegment = iterator.getCurrent();
        assertEquals("Second segment should be 'bar'", "bar", secondSegment);

        // Now reset the iterator to the start
        iterator.goToStart();

        // After resetting, the iterator must report being at the start again
        assertTrue("Iterator should be at start after goToStart()", iterator.isAtStart());

        // The next call should return the original first segment again
        iterator.next();
        String firstAgain = iterator.getCurrent();
        assertEquals("First segment after goToStart should be the same as before", firstSegment, firstAgain);
    }
}
