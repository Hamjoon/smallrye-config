package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fixed tests for {@link NameIterator#getPreviousSegment()}.
 *
 * <p>The {@code NameIterator} starts positioned *before* the first segment.
 * Calling {@code getPreviousSegment()} directly therefore throws a
 * {@code NoSuchElementException}. To obtain the last segment we first
 * advance the iterator to the end (using {@code hasNext()} / {@code next()})
 * and only then call {@code getPreviousSegment()}.</p>
 */
public class NameIterator_getPreviousSegment_12_SBTest {

    private static String getLastSegment(String name) {
        NameIterator it = new NameIterator(name);
        // Move the iterator to the end of the name
        while (it.hasNext()) {
            it.next();
        }
        // Now we can safely ask for the previous segment (the last one)
        return it.getPreviousSegment();
    }

    @Test
    public void testGetPreviousSegment() {
        // Simple name without any delimiter – should return the whole string
        assertEquals("single", getLastSegment("single"));

        // Name with dot delimiters – should return the last segment
        assertEquals("name", getLastSegment("my.prop.name"));

        // Name with underscore delimiters – should also return the last segment
        assertEquals("name", getLastSegment("my_prop_name"));

        // Mixed delimiters – the method should stop at the first delimiter it meets while walking backwards
        assertEquals("name", getLastSegment("my.prop_name"));

        // Name ending with a delimiter – the previous segment is empty (nothing before the trailing delimiter)
        assertEquals("", getLastSegment("my.prop."));

        // Name that starts with a delimiter – the previous segment is the whole string after the leading delimiter
        assertEquals("hidden", getLastSegment(".hidden"));

        // Name consisting only of delimiters – should return an empty string
        assertEquals("", getLastSegment("..."));
    }
}
