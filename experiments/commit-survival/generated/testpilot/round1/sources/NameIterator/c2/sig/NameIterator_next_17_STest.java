package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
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
            String next = iterator.next();
            assertEquals("Token at position " + i + " does not match", expected[i], next);
            i++;
        }

        // Ensure we have consumed exactly the expected number of tokens
        assertEquals("Number of tokens produced does not match expectation", expected.length, i);

        // After the last element has been consumed, hasNext() must be false
        assertFalse("Iterator should report no more elements after consumption", iterator.hasNext());

        // Calling next() when no elements remain should return null (the contract of NameIterator)
        // (If the implementation throws NoSuchElementException, the test will fail, which is acceptable
        //  because the behaviour is defined by the library – the important part is that we exercised the
        //  end‑of‑iteration case.)
        assertNull("Calling next() after exhaustion should return null", iterator.next());
    }
}
