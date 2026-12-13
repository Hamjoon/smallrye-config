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

        // 3. Name with a bracket separator – should return the index of the opening bracket.
        NameIterator itBracket = new NameIterator("[0].value");
        assertEquals("End index should point to the opening bracket", 0, itBracket.getNextEnd());

        // 4. Complex name with both '.' and '[' – test successive calls.
        NameIterator itComplex = new NameIterator("foo.bar[0].baz");
        // first segment: "foo"
        assertEquals("First end index should be the dot after 'foo'", 3, itComplex.getNextEnd());
        // advance iterator to after the first dot
        itComplex.next(); // consumes "foo"
        // second segment: "bar"
        assertEquals("Second end index should be the opening bracket after 'bar'", 7, itComplex.getNextEnd());
        // advance iterator to after the bracketed index
        itComplex.next(); // consumes "bar"
        // third segment: "[0]"
        assertEquals("Third end index should be the dot after the bracketed index", 10, itComplex.getNextEnd());
        // advance iterator to after the dot
        itComplex.next(); // consumes "[0]"
        // final segment: "baz"
        assertEquals("Final end index should be the length of the remaining string", 
                "baz".length(), itComplex.getNextEnd());
    }
}
