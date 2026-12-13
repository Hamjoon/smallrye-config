package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.assertEquals;

public class NameIterator_toString_21_SBUTest {

    @Test
    public void testToString() throws Exception {
        // Prepare a NameIterator instance with a known name
        NameIterator iterator = new NameIterator("abc");

        // Access the private 'pos' field via reflection
        Field posField = NameIterator.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Case 1: pos == -1  -> "*"+name
        posField.setInt(iterator, -1);
        assertEquals("*abc", iterator.toString());

        // Case 2: pos == name.length() -> name+"*"
        posField.setInt(iterator, 3); // "abc".length() == 3
        assertEquals("abc*", iterator.toString());

        // Case 3: pos in the middle (e.g., 1) -> name.substring(0,1) + '*' + name.substring(2)
        posField.setInt(iterator, 1);
        assertEquals("a*c", iterator.toString());

        // Additional sanity check: pos == 0 -> "*"+name.substring(1)
        posField.setInt(iterator, 0);
        assertEquals("*bc", iterator.toString());
    }
}
