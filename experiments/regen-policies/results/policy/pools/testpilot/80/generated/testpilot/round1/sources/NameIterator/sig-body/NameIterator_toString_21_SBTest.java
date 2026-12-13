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
 *   <li>0 <= pos < name.length()</li>
 * </ul>
 */
public class NameIterator_toString_21_SBTest {

    @Test
    public void testToString() throws Exception {
        // Common name used for all three scenarios
        String name = "abcdef";

        // 1. pos == -1  →  "*"+name
        NameIterator iteratorMinusOne = new NameIterator(name);
        setPos(iteratorMinusOne, -1);
        assertEquals("*" + name, iteratorMinusOne.toString());

        // 2. pos == name.length()  →  name+"*"
        NameIterator iteratorAtEnd = new NameIterator(name);
        setPos(iteratorAtEnd, name.length());
        assertEquals(name + "*", iteratorAtEnd.toString());

        // 3. pos in the middle (e.g., 2) → replace character at pos with '*'
        int middlePos = 2; // replaces the third character ('c')
        NameIterator iteratorMiddle = new NameIterator(name);
        setPos(iteratorMiddle, middlePos);
        String expectedMiddle = name.substring(0, middlePos) + '*' + name.substring(middlePos + 1);
        assertEquals(expectedMiddle, iteratorMiddle.toString());
    }

    /**
     * Utility method to set the private {@code pos} field of {@link NameIterator}
     * via reflection.
     */
    private static void setPos(NameIterator iterator, int pos) throws Exception {
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);
        posField.setInt(iterator, pos);
    }
}
