package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Test with a name that contains segment delimiters.
        // The last segment "baz" starts after the second '.' at index 8.
        NameIterator iteratorWithDelimiters = new NameIterator("foo.bar.baz");
        // Advance the iterator to the end so that a "previous" segment exists.
        while (iteratorWithDelimiters.hasNext()) {
            iteratorWithDelimiters.next();
        }
        int startWithDelimiters = iteratorWithDelimiters.getPreviousStart();
        assertEquals("The start index of the last segment should be after the last delimiter",
                     8, startWithDelimiters);

        // Test with a name that contains no delimiters.
        // The whole name is a single segment, so the start index should be 0.
        NameIterator iteratorWithoutDelimiters = new NameIterator("foobar");
        // Advance once (the only segment) so that a "previous" segment exists.
        while (iteratorWithoutDelimiters.hasNext()) {
            iteratorWithoutDelimiters.next();
        }
        int startWithoutDelimiters = iteratorWithoutDelimiters.getPreviousStart();
        assertEquals("When there is no delimiter the start index should be 0",
                     0, startWithoutDelimiters);
    }
}
