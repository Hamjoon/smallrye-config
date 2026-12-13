package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#toString()} covering the three distinct branches:
 * <ul>
 *   <li>position before the start of the name (pos == -1)</li>
 *   <li>position after the end of the name (pos == name.length())</li>
 *   <li>position inside the name (0 ≤ pos < name.length())</li>
 * </ul>
 */
public class NameIterator_toString_21_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Create an iterator with a known name.
        NameIterator iterator = new NameIterator("example");

        // ---- pos == -1  (asterisk before the whole name) ----
        setPos(iterator, -1);
        assertEquals("*example", iterator.toString());

        // ---- pos == name.length()  (asterisk after the whole name) ----
        setPos(iterator, "example".length());
        assertEquals("example*", iterator.toString());

        // ---- pos inside the name (replace the character at pos with '*') ----
        // Choose a middle position, e.g., 2 (the third character).
        setPos(iterator, 2);
        // "example" -> "ex*mple"
        assertEquals("ex*mple", iterator.toString());
    }

    /**
     * Uses reflection to set the private {@code pos} field of {@link NameIterator}.
     *
     * @param iterator the instance whose position is to be changed
     * @param pos the desired position value
     * @throws Exception if reflection fails
     */
    private static void setPos(NameIterator iterator, int pos) throws Exception {
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        posField.setInt(iterator, pos);
    }
}
