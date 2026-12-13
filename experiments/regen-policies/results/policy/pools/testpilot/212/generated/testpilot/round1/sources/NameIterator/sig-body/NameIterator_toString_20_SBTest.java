package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class NameIterator_toString_20_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create an instance with a known name
        NameIterator iterator = new NameIterator("example");

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // 1. pos == -1  -> "*example"
        posField.setInt(iterator, -1);
        assertEquals("*example", iterator.toString());

        // 2. pos == name.length() -> "example*"
        posField.setInt(iterator, "example".length());
        assertEquals("example*", iterator.toString());

        // 3. pos in the middle (e.g., 2) -> "ex*mple"
        posField.setInt(iterator, 2);
        assertEquals("ex*mple", iterator.toString());
    }
}
