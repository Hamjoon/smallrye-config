package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_toString_36_STest {

    @Test
    public void testToString() {
        // Arrange: create a KeyMap and populate it with a few entries
        KeyMap map = new KeyMap();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Act: obtain the string representation
        String result = map.toString();

        // Assert: the string should contain all entries in a typical map format
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("alpha=1"),
                Matchers.containsString("beta=2"),
                Matchers.containsString("gamma=3")
        ));

        // Additionally, ensure that the number of entries reported matches the map size
        // (a simple sanity check that the toString reflects the map's content)
        int expectedEntries = map.size();
        int actualEntries = result.split(",").length;
        assertEquals(expectedEntries, actualEntries);
    }
}
