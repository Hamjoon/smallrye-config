package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NameIterator_toString_21_SBTest {

    @Test
    public void testToString() throws Exception {
        // Prepare a NameIterator instance with a known name
        NameIterator iterator = new NameIterator("config");

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // 1. pos == -1  →  "*config"
        posField.setInt(iterator, -1);
        assertEquals("*config", iterator.toString());

        // 2. pos == name.length() (6)  →  "config*"
        posField.setInt(iterator, "config".length());
        assertEquals("config*", iterator.toString());

        // 3. pos in the middle (e.g., 2)  →  "co*fig"
        posField.setInt(iterator, 2);
        assertEquals("co*fig", iterator.toString());
    }
}
