package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_toString_21_SUTest {

    @Test
    public void testToString() {
        String original = "alpha.beta.gamma";
        NameIterator iterator = new NameIterator(original);

        // initial state – toString should return the full name
        assertEquals("Initial toString should return the original name", original, iterator.toString());

        // consume first segment
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                         // advance to first segment
        String first = iterator.get();            // retrieve the current segment
        assertEquals("First segment should be 'alpha'", "alpha", first);
        assertEquals("After consuming first segment, toString should return the remainder",
                "beta.gamma", iterator.toString());

        // consume second segment
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                         // advance to second segment
        String second = iterator.get();           // retrieve the current segment
        assertEquals("Second segment should be 'beta'", "beta", second);
        assertEquals("After consuming second segment, toString should return the remainder",
                "gamma", iterator.toString());

        // consume last segment
        assertTrue("Iterator should have a third element", iterator.hasNext());
        iterator.next();                         // advance to third segment
        String third = iterator.get();          // retrieve the current segment
        assertEquals("Third segment should be 'gamma'", "gamma", third);
        assertFalse("Iterator should be exhausted", iterator.hasNext());
        assertEquals("When exhausted, toString should return an empty string", "", iterator.toString());
    }
}
