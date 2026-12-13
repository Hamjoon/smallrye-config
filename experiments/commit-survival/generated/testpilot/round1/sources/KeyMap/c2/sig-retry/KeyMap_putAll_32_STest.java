package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_STest {

    @Test
    public void testPutAll() {
        // ----- basic merge -------------------------------------------------
        KeyMap<String> source = new KeyMap<>();
        source.put(KeyMap.of("a"), "1");
        source.put(KeyMap.of("b"), "2");

        KeyMap<String> target = new KeyMap<>();
        target.put(KeyMap.of("b"), "old");
        target.put(KeyMap.of("c"), "3");

        target.putAll(source);

        // values from source are added
        assertEquals("1", target.get(KeyMap.of("a")));
        // values from source overwrite existing ones
        assertEquals("2", target.get(KeyMap.of("b")));
        // existing values that are not in source stay untouched
        assertEquals("3", target.get(KeyMap.of("c")));
        // size reflects the merged content
        assertEquals(3, target.size());

        // source map must remain unchanged
        assertEquals("1", source.get(KeyMap.of("a")));
        assertEquals("2", source.get(KeyMap.of("b")));
        assertEquals(2, source.size());

        // ----- putAll with an empty map does not change the target ----------
        KeyMap<String> empty = new KeyMap<>();
        target.putAll(empty);
        assertEquals(3, target.size());

        // ----- null argument must throw NullPointerException -----------------
        try {
            target.putAll(null);
            fail("Expected NullPointerException when passing null to putAll");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
