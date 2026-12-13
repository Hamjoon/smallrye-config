package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousSegment_12_SBTest {

    @Test
    public void testGetPreviousSegment() {
        // Simple name without any delimiter – should return the whole string
        NameIterator it1 = new NameIterator("single");
        assertEquals("single", it1.getPreviousSegment());

        // Name with dot delimiters – should return the last segment
        NameIterator it2 = new NameIterator("my.prop.name");
        assertEquals("name", it2.getPreviousSegment());

        // Name with underscore delimiters – should also return the last segment
        NameIterator it3 = new NameIterator("my_prop_name");
        assertEquals("name", it3.getPreviousSegment());

        // Mixed delimiters – the method should stop at the first delimiter it meets while walking backwards
        NameIterator it4 = new NameIterator("my.prop_name");
        assertEquals("name", it4.getPreviousSegment());

        // Name ending with a delimiter – the previous segment is empty (nothing before the trailing delimiter)
        NameIterator it5 = new NameIterator("my.prop.");
        assertEquals("", it5.getPreviousSegment());

        // Name that starts with a delimiter – the previous segment is the whole string after the leading delimiter
        NameIterator it6 = new NameIterator(".hidden");
        assertEquals("hidden", it6.getPreviousSegment());

        // Name consisting only of delimiters – should return an empty string
        NameIterator it7 = new NameIterator("...");
        assertEquals("", it7.getPreviousSegment());
    }
}
