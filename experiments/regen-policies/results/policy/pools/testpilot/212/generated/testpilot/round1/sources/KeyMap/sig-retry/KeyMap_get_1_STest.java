package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_get_1_STest {

    @Test
    public void testGet() {
        // Use Object as the generic type so that String values can be stored
        KeyMap<Object> map = new KeyMap<>();
        map.put("a.b", "valueAB");
        map.put("a.c", "valueAC");
        map.put("d", "valueD");

        // Retrieve a sub‑map for the prefix "a" using the (String, int, int) overload.
        // The substring defined by offs=0 and len=1 of "a.b" is "a".
        KeyMap<Object> subMap = map.get("a.b", 0, 1);
        assertNotNull("Sub‑map for prefix 'a' should not be null", subMap);

        // The sub‑map should contain the remaining parts of the original keys.
        // For key "a.b" the remaining part is "b", for "a.c" it is "c".
        assertThat(subMap.get("b"), is((Object) "valueAB"));
        assertThat(subMap.get("c"), is((Object) "valueAC"));

        // Keys that are not under the prefix "a" must not be present in the sub‑map.
        assertNull("Key 'd' should not be present in the sub‑map", subMap.get("d"));
    }
}
