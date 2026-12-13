package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_SBTest {

    @Test
    public void testGetNextEnd() {
        // 1. Name without any segment delimiter – should return the length of the name
        NameIterator itNoDelimiter = new NameIterator("simple");
        int endNoDelimiter = itNoDelimiter.getNextEnd();
        assertEquals("When no delimiter is present, getNextEnd should return the name length",
                "simple".length(), endNoDelimiter);

        // 2. Name with a dot delimiter – should return the index of the first dot
        NameIterator itDot = new NameIterator("foo.bar");
        int endDot = itDot.getNextEnd();
        assertEquals("getNextEnd should return the index of the first '.' delimiter",
                3, endDot); // 'foo' is 3 characters long

        // 3. Name with a hyphen – SmallRye's NameIterator does NOT treat '-' as a segment delimiter,
        //    therefore getNextEnd should return the full length of the name.
        NameIterator itHyphen = new NameIterator("alpha-beta");
        int endHyphen = itHyphen.getNextEnd();
        assertEquals("Hyphens are not treated as delimiters; getNextEnd should return the name length",
                "alpha-beta".length(), endHyphen);
    }
}
