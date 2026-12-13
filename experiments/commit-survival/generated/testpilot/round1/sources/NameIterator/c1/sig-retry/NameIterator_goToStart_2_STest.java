package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_goToStart_2_STest {

    @Test
    public void testGoToStart() {
        // Create an iterator for a dotted name
        NameIterator iterator = new NameIterator("foo.bar.baz");

        // Advance a couple of steps
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                         // move to first segment
        String first = iterator.getCurrent();    // retrieve the segment
        assertEquals("First segment should be 'foo'", "foo", first);

        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                         // move to second segment
        String second = iterator.getCurrent();   // retrieve the segment
        assertEquals("Second segment should be 'bar'", "bar", second);

        // Reset to the start
        iterator.goToStart();

        // After resetting, the iterator should start from the beginning again
        assertTrue("Iterator should have a first element after reset", iterator.hasNext());
        iterator.next();                         // move to first segment again
        String firstAfterReset = iterator.getCurrent();
        assertEquals("First segment after reset should be 'foo'", "foo", firstAfterReset);

        assertTrue("Iterator should have a second element after reset", iterator.hasNext());
        iterator.next();                         // move to second segment again
        String secondAfterReset = iterator.getCurrent();
        assertEquals("Second segment after reset should be 'bar'", "bar", secondAfterReset);
    }
}
