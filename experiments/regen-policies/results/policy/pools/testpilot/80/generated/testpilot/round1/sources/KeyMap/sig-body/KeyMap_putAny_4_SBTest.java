package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_putAny_4_SBTest {

    @Test
    public void testPutAny() throws Exception {
        // Create three distinct KeyMap instances
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> firstAny = new KeyMap<>();
        KeyMap<String> secondAny = new KeyMap<>();

        // 1. Initial state: 'any' should be null, putting firstAny returns null
        KeyMap<String> returned1 = map.putAny(firstAny);
        assertNull("First call should return null because previous any was null", returned1);

        // Verify that the internal 'any' field now references firstAny
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        assertSame("Internal any field should now be firstAny", firstAny, anyField.get(map));

        // 2. Replace the existing 'any' with secondAny, expecting firstAny as the old value
        KeyMap<String> returned2 = map.putAny(secondAny);
        assertSame("Second call should return the previous any (firstAny)", firstAny, returned2);

        // Verify that the internal 'any' field now references secondAny
        assertSame("Internal any field should now be secondAny", secondAny, anyField.get(map));

        // 3. Set 'any' back to null, expecting secondAny as the old value
        KeyMap<String> returned3 = map.putAny(null);
        assertSame("Putting null should return the previous any (secondAny)", secondAny, returned3);
        assertNull("Internal any field should now be null", anyField.get(map));
    }
}
