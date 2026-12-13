package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_Test {

    private KeyMap<String> target;

    private KeyMap<String> source;

    @BeforeEach
    void setupBeforeEach() {
        target = new KeyMap<>();
        source = new KeyMap<>();
    }

    /**
     * Verify that {@code putAll(KeyMap)} merges nested maps correctly.
     * Existing nodes are kept, new nodes are added, and the hierarchy is preserved.
     */
    @Test
    void testPutAllMergesNestedMaps() {
        // --- source map (the one we will merge into target) ---
        source.findOrAdd("root", "foo").putRootValue("srcFoo");
        source.findOrAdd("root", "foo", "bar").putRootValue("srcBar");
        source.findOrAdd("root", "new").putRootValue("srcNew");
        // --- target map (pre‑existing data) ---
        target.findOrAdd("root", "foo").putRootValue("tgtFoo");
        target.findOrAdd("root", "existing").putRootValue("tgtExisting");
        // Perform the merge
        target.putAll(source);
        // Existing values must stay unchanged
        assertEquals("tgtFoo", target.findRootValue("root.foo"));
        assertEquals("tgtExisting", target.findRootValue("root.existing"));
        // Values that only exist in the source must become visible in the target
        assertEquals("srcBar", target.findRootValue("root.foo.bar"));
        assertEquals("srcNew", target.findRootValue("root.new"));
    }

    /**
     * Verify that the special {@code any} sub‑map is merged as part of {@code putAll}.
     */
    @Test
    void testPutAllMergesAnySubMap() {
        // Populate the source's any node
        source.getOrCreateAny().putRootValue("anySrc");
        source.getOrCreateAny().findOrAdd("wild").putRootValue("wildSrc");
        // Populate the target's any node with a different value
        target.getOrCreateAny().putRootValue("anyTgt");
        target.getOrCreateAny().findOrAdd("wild").putRootValue("wildTgt");
        // Merge source into target
        target.putAll(source);
        // The root value of the any node is *not* overwritten – it stays the target's value
        assertEquals("anyTgt", target.getAny().getRootValue());
        // The child under any (key "wild") must be merged recursively,
        // preserving the target's existing value.
        assertEquals("wildTgt", target.getAny().findRootValue("wild"));
    }

    /**
     * The {@code putAll(Map)} overload should ignore maps that are not {@link KeyMap}
     * instances. This test ensures that no data is merged when a plain {@link HashMap}
     * is supplied.
     */
    @Test
    @SuppressWarnings("unchecked")
    void testPutAllWithNonKeyMapDoesNothing() {
        // Prepare a regular map that mimics the structure of a KeyMap but is not a KeyMap.
        Map<String, KeyMap<String>> plainMap = new HashMap<>();
        KeyMap<String> inner = new KeyMap<>();
        inner.putRootValue("value");
        plainMap.put("plainKey", inner);
        // Target map initially empty
        assertTrue(target.isEmpty());
        // The overridden putAll checks instanceof KeyMap and therefore should skip this map.
        target.putAll((Map) plainMap);
        // Verify that nothing was added.
        assertTrue(target.isEmpty());
    }

    /**
     * {@code putAll(KeyMap)} must throw {@link NullPointerException} when the argument is {@code null}.
     *
     * <p>Reason: the implementation iterates over {@code m.entrySet()}, which dereferences the
     * argument.</p>
     */
    @Test
    void testPutAll_NullArgument() {
        assertThrows(NullPointerException.class, () -> target.putAll((KeyMap<String>) null));
    }

    /**
     * When the source map contains a {@code null} value for a key that already exists in the target,
     * the recursive call {@code all.putAll(null)} should raise {@link NullPointerException}.
     *
     * <p>Setup:</p>
     * <ul>
     *   <li>Target already has a sub‑map for {@code "existingKey"}.</li>
     *   <li>Source has an entry {@code "existingKey" -> null}.</li>
     * </ul>
     */
    @Test
    void testPutAll_NullValueExistingKey() {
        // Ensure the target already contains a sub‑map for the key.
        target.findOrAdd("existingKey").putRootValue("tgtValue");
        // Directly put a null value into the source map (KeyMap extends HashMap).
        source.put("existingKey", null);
        // The call should throw NPE because the implementation will call
        // all.putAll(null) on the existing sub‑map.
        assertThrows(NullPointerException.class, () -> target.putAll(source));
    }
}
