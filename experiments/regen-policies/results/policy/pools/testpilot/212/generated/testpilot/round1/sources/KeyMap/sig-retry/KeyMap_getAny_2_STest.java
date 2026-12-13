package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // Test with a non‑empty map
        KeyMap<String> map = new KeyMap<>();
        // The current KeyMap API expects values that are themselves KeyMap instances.
        map.put("first", new KeyMap<>());
        map.put("second", new KeyMap<>());

        KeyMap<String> any = map.getAny();

        // getAny() should return one of the stored sub‑maps (i.e., a non‑null KeyMap)
        assertNotNull("getAny() should not return null for a non‑empty map", any);
        assertThat(any, instanceOf(KeyMap.class));

        // Test with an empty map
        KeyMap<String> empty = new KeyMap<>();
        assertNull("getAny() should return null for an empty map", empty.getAny());
    }
}
