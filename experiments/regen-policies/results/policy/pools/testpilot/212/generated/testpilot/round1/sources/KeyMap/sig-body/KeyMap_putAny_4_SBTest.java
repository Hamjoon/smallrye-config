package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_putAny_4_SBTest {

    @Test
    public void testPutAny() throws Exception {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // Verify initial state: any should be null
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        assertNull("Initial any field must be null", anyField.get(root));

        // First putAny: should return null and set the any field
        KeyMap<String> any1 = new KeyMap<>();
        KeyMap<String> oldAny = root.putAny(any1);
        assertNull("First putAny should return null (no previous any)", oldAny);
        assertSame("any field should now reference any1", any1, anyField.get(root));

        // Second putAny: should return the previous any (any1) and replace it
        KeyMap<String> any2 = new KeyMap<>();
        oldAny = root.putAny(any2);
        assertSame("Second putAny should return the previous any (any1)", any1, oldAny);
        assertSame("any field should now reference any2", any2, anyField.get(root));

        // Put null: should return the previous any (any2) and set any to null
        oldAny = root.putAny(null);
        assertSame("Putting null should return the previous any (any2)", any2, oldAny);
        assertNull("any field should be null after putting null", anyField.get(root));
    }
}
