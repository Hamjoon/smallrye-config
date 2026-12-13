package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class NameIterator_toString_20_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Prepare a NameIterator with a known name
        NameIterator iterator = new NameIterator("abcd");

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Case 1: pos == -1  -> "*name"
        posField.setInt(iterator, -1);
        assertEquals("*abcd", iterator.toString());

        // Case 2: pos == name.length() -> "name*"
        posField.setInt(iterator, "abcd".length());
        assertEquals("abcd*", iterator.toString());

        // Case 3: pos in the middle -> replace character at pos with '*'
        // For example, pos = 2 on "abcd" should give "ab*d"
        posField.setInt(iterator, 2);
        assertEquals("ab*d", iterator.toString());
    }
}
