package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // When the map is empty, getAny() should return null
        KeyMap<String> emptyMap = new KeyMap<>();
        assertNull("getAny() on an empty KeyMap must return null", emptyMap.getAny());

        // When the map contains entries, getAny() should return one of the stored values
        KeyMap<String> map = new KeyMap<>();
        map.put("first", "value1");
        map.put("second", "value2");
        map.put("third", "value3");

        String anyValue = map.getAny();
        assertThat("getAny() should return one of the inserted values",
                anyValue,
                Matchers.isOneOf("value1", "value2", "value3"));
    }
}
