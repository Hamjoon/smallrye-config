package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SUTest {

    @Test
    public void testGet() {
        // Arrange – create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "value1");
        map.put("foo.baz", "value2");

        // Act & Assert – retrieve using the full key (offset 0, full length)
        assertEquals("value1", map.get("foo.bar", 0, "foo.bar".length()));

        // Act & Assert – retrieve using a prefixed string and explicit offset/length
        String prefixedKey = "prefix.foo.bar";
        int offset = "prefix.".length();               // start of the real key inside the string
        int length = "foo.bar".length();               // length of the real key
        assertEquals("value1", map.get(prefixedKey, offset, length));

        // Act & Assert – request a key that does not exist; should return null
        assertNull(map.get("foo.qux", 0, "foo.qux".length()));
    }
}
