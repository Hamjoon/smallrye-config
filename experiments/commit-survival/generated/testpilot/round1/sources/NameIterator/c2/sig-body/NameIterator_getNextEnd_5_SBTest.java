package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getNextEnd_5_SBTest {

    @Test
    public void testGetNextEnd() {
        // Simple name with a dot delimiter
        NameIterator iterator1 = new NameIterator("foo.bar");
        int end1 = iterator1.getNextEnd();
        // The dot is at index 3 (0‑based)
        assertEquals("Delimiter '.' should be at index 3", 3, end1);

        // Name without any delimiter – should return the length of the string
        NameIterator iterator2 = new NameIterator("foobar");
        int end2 = iterator2.getNextEnd();
        assertEquals("No delimiter – should return length of the name", 6, end2);

        // Name with multiple delimiters – first call should return the first delimiter position
        NameIterator iterator3 = new NameIterator("alpha.beta.gamma");
        int end3 = iterator3.getNextEnd();
        // The first dot is at index 5
        assertEquals("First delimiter '.' should be at index 5", 5, end3);
    }
}
