package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_STest {

    @Test
    public void testGetNextEnd() {
        // 1. Simple name without any separators – should return the length of the string.
        NameIterator itSimple = new NameIterator("simple");
        assertEquals("End index for a name without separators should be the length",
                "simple".length(), itSimple.getNextEnd());

        // 2. Name with a dot separator – should return the index of the dot.
        NameIterator itDot = new NameIterator("foo.bar");
        assertEquals("End index should point to the dot separator", 3, itDot.getNextEnd());

        // 3. Name with a bracket separator – should return the index of the dot that follows the bracketed part.
        // For "[0].value" the iterator treats "[0]" as a single segment, so the next separator is the dot at index 3.
        NameIterator itBracket = new NameIterator("[0].value");
        assertEquals("End index should point to the dot after the bracketed segment", 3, itBracket.getNextEnd());

        // 4. Complex name with both '.' and '[' – test successive calls.
        NameIterator itComplex = new NameIterator("foo.bar[0].baz");
        // first segment: "foo"
        assertEquals("First end index should be the dot after 'foo'", 3, itComplex.getNextEnd());
        itComplex.next(); // consumes "foo"

        // second segment: "bar[0]"
        // The iterator treats the whole "bar[0]" as one segment, so the next separator is the dot after the closing bracket.
        assertEquals("Second end index should be the dot after the bracketed segment", 10, itComplex.getNextEnd());
        itComplex.next(); // consumes "bar[0]"

        // final segment: "baz"
        // No further separators, so the end index should be the length of the whole string.
        assertEquals("Final end index should be the length of the remaining string",
                "foo.bar[0].baz".length(), itComplex.getNextEnd());
    }
}
