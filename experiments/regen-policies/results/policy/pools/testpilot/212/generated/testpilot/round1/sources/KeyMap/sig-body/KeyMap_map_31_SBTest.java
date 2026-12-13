package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.util.IdentityHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class KeyMap_map_31_SBTest {

    @Test
    public void testMap() {
        // Build a hierarchy:
        // root
        //   ├─ root value = "root"
        //   ├─ key "a" → child (root value = "child")
        //   └─ any → anyMap (root value = "any")
        KeyMap<String> root = new KeyMap<>();
        root.putRootValue("root");

        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("child");
        root.put("a", child);

        KeyMap<String> anyMap = new KeyMap<>();
        anyMap.putRootValue("any");
        root.putAny(anyMap);

        // conversion that prefixes the supplied param
        BiFunction<String, String, String> conversion = (param, value) -> param + ":" + value;

        // First mapping – cache is empty
        IdentityHashMap<KeyMap<String>, KeyMap<String>> cache = new IdentityHashMap<>();
        KeyMap<String> mappedRoot = root.map("p", conversion, cache);

        // Verify structure and converted values
        assertNotNull("Mapped root must not be null", mappedRoot);
        assertEquals("p:root", mappedRoot.getRootValue());

        KeyMap<String> mappedChild = mappedRoot.get("a");
        assertNotNull("Mapped child must not be null", mappedChild);
        assertEquals("p:child", mappedChild.getRootValue());

        KeyMap<String> mappedAny = mappedRoot.getAny();
        assertNotNull("Mapped any map must not be null", mappedAny);
        assertEquals("p:any", mappedAny.getRootValue());

        // Verify that the cache now contains the mapping
        assertSame("Cache must contain the mapped root", mappedRoot, cache.get(root));

        // Second mapping with the same cache – should return the same instance (cached)
        KeyMap<String> mappedRootAgain = root.map("p", conversion, cache);
        assertSame("Second call with same cache must return cached instance", mappedRoot, mappedRootAgain);
    }
}
