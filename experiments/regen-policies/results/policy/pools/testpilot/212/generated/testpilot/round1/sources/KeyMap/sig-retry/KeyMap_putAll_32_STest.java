package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link KeyMap#putAll(java.util.Map)} implementation.
 *
 * <p>The {@code KeyMap} type used in SmallRye Config stores values that are themselves
 * {@code KeyMap} instances (i.e. a hierarchical map).  Therefore the test creates
 * simple leaf maps that contain a single entry {@code "value" -> <actual‑value>}.
 * The test then verifies that {@code putAll} correctly merges the maps without
 * mutating the source.</p>
 */
public class KeyMap_putAll_32_STest {

    /** Helper that creates a leaf {@code KeyMap} containing a single entry {@code "value" -> val}. */
    private static KeyMap<String> leaf(String val) {
        KeyMap<String> leaf = new KeyMap<>();
        leaf.put("value", val);
        return leaf;
    }

    @Test
    public void testPutAll() {
        // Prepare the target map with two entries
        KeyMap<String> target = new KeyMap<>();
        target.put("a", leaf("1"));
        target.put("b", leaf("2"));

        // Prepare the source map – one entry overlaps with the target,
        // the other is new
        KeyMap<String> source = new KeyMap<>();
        source.put("b", leaf("override"));
        source.put("c", leaf("3"));

        // Execute the method under test
        target.putAll(source);

        // Verify that the target now contains the merged view:
        // - original entry "a" is unchanged
        // - entry "b" has been replaced by the source value
        // - entry "c" has been added
        assertEquals(3, target.size());

        assertEquals("1", target.get("a").get("value"));
        assertEquals("override", target.get("b").get("value"));
        assertEquals("3", target.get("c").get("value"));

        // Verify that the source map itself has not been altered by the operation
        assertEquals(2, source.size());
        assertEquals("override", source.get("b").get("value"));
        assertEquals("3", source.get("c").get("value"));
    }
}
