package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link NameIterator#toString()} covering the three distinct branches:
 * <ul>
 *   <li>pos == -1</li>
 *   <li>pos == name.length()</li>
 *   <li>any other position</li>
 * </ul>
 */
public class NameIterator_toString_21_SBTest {

    /**
     * Helper that uses reflection to set the private {@code pos} field of a {@link NameIterator}.
     */
    private static void setPos(NameIterator it, int p) {
        try {
            Field posField = NameIterator.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(it, p);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that reads a private field via reflection (used only for assertions).
     */
    private static Object getField(NameIterator it, String fieldName) {
        try {
            Field f = NameIterator.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(it);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1. pos == -1  →  "*" + name
        // --------------------------------------------------------------------
        NameIterator itMinusOne = new NameIterator("myConfig");
        setPos(itMinusOne, -1);
        assertEquals("*myConfig", itMinusOne.toString());

        // --------------------------------------------------------------------
        // 2. pos == name.length()  →  name + "*"
        // --------------------------------------------------------------------
        NameIterator itAtEnd = new NameIterator("myConfig");
        setPos(itAtEnd, "myConfig".length());
        assertEquals("myConfig*", itAtEnd.toString());

        // --------------------------------------------------------------------
        // 3. pos in the middle (e.g., 2) → name with a single '*' replacing the char at pos
        //    For name "abcd" and pos 2 we expect "ab*d"
        // --------------------------------------------------------------------
        NameIterator itMiddle = new NameIterator("abcd");
        setPos(itMiddle, 2);
        assertEquals("ab*d", itMiddle.toString());

        // --------------------------------------------------------------------
        // Additional sanity: ensure that calling toString does not alter the fields.
        // --------------------------------------------------------------------
        assertEquals(2, getField(itMiddle, "pos"));
        assertEquals("abcd", getField(itMiddle, "name"));
    }
}
