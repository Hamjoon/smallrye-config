package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // Test with a non‑empty map
        KeyMap<String> map = new KeyMap<>();
        map.put("first", "one");
        map.put("second", "two");
        String any = map.getAny();
        // getAny() should return one of the stored values
        assertThat(any, Matchers.isOneOf("one", "two"));

        // Test with an empty map
        KeyMap<String> empty = new KeyMap<>();
        assertNull(empty.getAny());
    }
}
