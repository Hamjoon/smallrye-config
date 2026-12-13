package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_STest {

    @Test
    public void testGetNextEnd() {
        // Simple name without any separator – should return the length of the string
        NameIterator it1 = new NameIterator("foobar");
        assertEquals("No separator – end should be string length", 6, it1.getNextEnd());

        // Name with a dot separator – should return the index of the dot
        NameIterator it2 = new NameIterator("foo.bar");
        assertEquals("Dot separator – end should be index of '.'", 3, it2.getNextEnd());

        // Name with an array index separator – should return the index of the '.' that follows the array part
        NameIterator it3 = new NameIterator("foo[0].bar");
        assertEquals("Bracket separator – end should be index of '.' after the array part", 6, it3.getNextEnd());

        // Empty name – should return 0
        NameIterator it4 = new NameIterator("");
        assertEquals("Empty string – end should be 0", 0, it4.getNextEnd());

        // Name that starts with a separator – should return 0 (empty segment before the separator)
        NameIterator it5 = new NameIterator(".foo");
        assertEquals("Leading dot – end should be 0", 0, it5.getNextEnd());

        // Name that ends with a separator – should return the index of that trailing separator
        NameIterator it6 = new NameIterator("foo.");
        assertEquals("Trailing dot – end should be index of '.'", 3, it6.getNextEnd());

        // Name with multiple separators – getNextEnd always points to the first separator from the start
        NameIterator it7 = new NameIterator("a.b.c");
        assertEquals("Multiple dots – first end should be index of first '.'", 1, it7.getNextEnd());

        // Name with mixed separators – first separator is '[' and the end is the '.' after the array part
        NameIterator it8 = new NameIterator("a[0].b");
        assertEquals("Mixed separators – first end should be index of '.' after the array part", 4, it8.getNextEnd());
    }
}
