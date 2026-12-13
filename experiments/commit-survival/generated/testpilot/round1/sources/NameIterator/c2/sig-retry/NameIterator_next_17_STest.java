package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class NameIterator_next_17_STest {

    @Test
    public void testNext() {
        // A complex name that includes normal segments, an indexed segment and a trailing segment
        String configName = "foo.bar[0].baz";
        NameIterator iterator = new NameIterator(configName);

        // Expected sequence of tokens returned by next()
        String[] expected = new String[] { "foo", "bar", "[0]", "baz" };
        int i = 0;

        // Iterate while the iterator reports that there are more elements
        while (iterator.hasNext()) {
            // advance the iterator
            iterator.next();
            // retrieve the current token
            String token = iterator.getToken();
            assertEquals("Token at position " + i + " does not match", expected[i], token);
            i++;
        }

        // Ensure we have consumed exactly the expected number of tokens
        assertEquals("Number of tokens produced does not match expectation", expected.length, i);

        // After the last element has been consumed, hasNext() must be false
        assertFalse("Iterator should report no more elements after consumption", iterator.hasNext());

        // Calling next() when no elements remain should throw NoSuchElementException
        try {
            iterator.next();
            fail("Calling next() after exhaustion should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
