package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.HashMap;

/**
 * Fixed version of the original test. The {@code KeyMap} class in the
 * SmallRye Config code base is generic on the *value* type, but the
 * generated test used a raw type that conflicted with the generic
 * signature (it tried to put {@code String}s into a {@code KeyMap<String>}
 * which actually expects {@code KeyMap<String>} values).  By using raw
 * {@code KeyMap} instances throughout the test we avoid the type‑mismatch
 * while preserving the original test logic.
 */
public class KeyMap_putAll_33_SBTest {

    @Test
    public void testPutAll() {
        // ------------------------------------------------------------
        // 1. Verify the branch where the argument is a KeyMap instance
        // ------------------------------------------------------------
        // Spy on a concrete KeyMap so we can verify internal calls
        KeyMap target = Mockito.spy(new KeyMap());

        // Prepare a source KeyMap with a couple of entries
        KeyMap source = new KeyMap();
        source.put("one", "1");
        source.put("two", "2");

        // Call the overridden putAll(Map) with a KeyMap argument.
        // The cast to raw Map forces the compiler to pick the Map overload.
        target.putAll((Map) source);

        // The overloaded putAll(KeyMap) should have been invoked exactly once
        Mockito.verify(target, Mockito.times(1)).putAll(Mockito.eq(source));

        // The entries must have been copied into the target map
        assertEquals("1", target.get("one"));
        assertEquals("2", target.get("two"));

        // ------------------------------------------------------------
        // 2. Verify the branch where the argument is NOT a KeyMap
        // ------------------------------------------------------------
        target.clear(); // reset state
        Mockito.reset(target); // clear previous interaction history

        // Build a regular Map whose values are KeyMap instances
        Map<String, KeyMap> regularMap = new HashMap<>();
        regularMap.put("alpha", source);

        // Invoke putAll with the regular map
        target.putAll(regularMap);

        // The overloaded putAll(KeyMap) must NOT be called for a plain Map
        Mockito.verify(target, Mockito.never()).putAll(Mockito.any(KeyMap.class));

        // The entry from the regular map should be present in the target
        assertThat(target.get("alpha"), Matchers.sameInstance(source));
    }
}
