package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_SBTest {

    @Test
    public void testGetNextEnd() {
        // case 1: name contains a segment delimiter ('.')
        NameIterator iteratorWithDelimiter = new NameIterator("foo.bar");
        int endWithDelimiter = iteratorWithDelimiter.getNextEnd();
        // The delimiter '.' is at index 3 (0‑based)
        assertEquals("The end index should point to the delimiter position", 3, endWithDelimiter);

        // case 2: name does not contain any delimiter – the iterator should return the length of the name
        NameIterator iteratorWithoutDelimiter = new NameIterator("foobar");
        int endWithoutDelimiter = iteratorWithoutDelimiter.getNextEnd();
        assertEquals("When no delimiter is present, getNextEnd should return the length of the name",
                "foobar".length(), endWithoutDelimiter);
    }
}
