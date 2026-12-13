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

    @Test
    public void testToString() throws Exception {
        // --------------------------------------------------------------------
        // Helper to create a NameIterator and set its private fields via reflection.
        // --------------------------------------------------------------------
        java.util.function.BiConsumer<NameIterator, Integer> setPos = (it, p) -> {
            try {
                Field posField = NameIterator.class.getDeclaredField("pos");
                posField.setAccessible(true);
                posField.setInt(it, p);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        java.util.function.BiConsumer<NameIterator, String> setName = (it, n) -> {
            try {
                Field nameField = NameIterator.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(it, n);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------------
        // 1. pos == -1  →  "*" + name
        // --------------------------------------------------------------------
        NameIterator itMinusOne = new NameIterator("myConfig");
        setPos.accept(itMinusOne, -1);
        setName.accept(itMinusOne, "myConfig");
        assertEquals("*myConfig", itMinusOne.toString());

        // --------------------------------------------------------------------
        // 2. pos == name.length()  →  name + "*"
        // --------------------------------------------------------------------
        NameIterator itAtEnd = new NameIterator("myConfig");
        setPos.accept(itAtEnd, "myConfig".length());
        setName.accept(itAtEnd, "myConfig");
        assertEquals("myConfig*", itAtEnd.toString());

        // --------------------------------------------------------------------
        // 3. pos in the middle (e.g., 2) → name with a single '*' replacing the char at pos
        //    For name "abcd" and pos 2 we expect "ab*d"
        // --------------------------------------------------------------------
        NameIterator itMiddle = new NameIterator("abcd");
        setPos.accept(itMiddle, 2);
        setName.accept(itMiddle, "abcd");
        assertEquals("ab*d", itMiddle.toString());

        // --------------------------------------------------------------------
        // Additional sanity: ensure that calling toString does not alter the fields.
        // --------------------------------------------------------------------
        assertEquals(2, NameIterator.class.getDeclaredField("pos").getInt(itMiddle));
        assertEquals("abcd", NameIterator.class.getDeclaredField("name").get(itMiddle));
    }
}
