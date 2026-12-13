package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class NameIterator_toString_21_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Prepare a NameIterator with a known name
        NameIterator iterator = new NameIterator("abc");

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Case 1: pos == -1  -> "*abc"
        posField.setInt(iterator, -1);
        assertEquals("*abc", iterator.toString());

        // Case 2: pos == name.length() (3) -> "abc*"
        posField.setInt(iterator, 3);
        assertEquals("abc*", iterator.toString());

        // Case 3: pos in the middle (1) -> "a*c"
        posField.setInt(iterator, 1);
        assertEquals("a*c", iterator.toString());

        // Additional sanity check: pos == 0 -> "*bc"
        posField.setInt(iterator, 0);
        assertEquals("*bc", iterator.toString());
    }
}
