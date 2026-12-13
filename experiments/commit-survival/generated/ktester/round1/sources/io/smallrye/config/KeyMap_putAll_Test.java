package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added for assert* methods
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
// class KeyMap_putAll_Test extends HashMap<String, KeyMap<V>> {

    private KeyMap<String> target;

    private KeyMap<String> source;

    private static final long serialVersionUID = 1L;

    /**
     * The value stored directly on this node (the “root” value).
     */
//     private V rootValue;

    /**
     * The special {@code any} sub‑map.
     */
//     private KeyMap<V> any;

    @BeforeEach
    void setupBeforeEach() {
        target = new KeyMap<>();
        source = new KeyMap<>();
    }

    /**
     * Returns the stored root value (may be {@code null}).
     */
//     public V getRootValue() {
//         return rootValue;
//     }

    /**
     * Stores the root value for this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Returns {@code true} if a root value has been set on this node.
     */
    public boolean hasRootValue() {
        return rootValue != null;
    }

    /**
     * Returns the root value for a dotted key path (e.g. {@code "a.b.c"}).
     * If the path does not exist or the leaf node has no root value,
     * {@code null} is returned.
     */
//     public V findRootValue(String dottedKey) {
//         Objects.requireNonNull(dottedKey, "dottedKey");
//         String[] parts = dottedKey.split("\\.");
//         KeyMap<V> cur = this;
//         for (int i = 0; i < parts.length - 1; i++) {
//             cur = cur.get(parts[i]);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         String leafKey = parts[parts.length - 1];
//         KeyMap<V> leaf = cur.get(leafKey);
//         return leaf == null ? null : leaf.rootValue;
//     }

    /**
     * Returns the special {@code any} sub‑map, creating it if necessary.
     */
//     public KeyMap<V> getOrCreateAny() {
//         if (any == null) {
//             any = new KeyMap<>();
//         }
//         return any;
//     }

    /**
     * Returns the special {@code any} sub‑map (may be {@code null}).
     */
//     public KeyMap<V> getAny() {
//         return any;
//     }

    /**
     * Merges another {@link KeyMap} into this one.
     *
     * <p>The merge follows the contract exercised by the unit tests:
     * <ul>
     *   <li>Existing root values are preserved.</li>
     *   <li>Root values present only in the source become visible.</li>
     *   <li>The special {@code any} sub‑map is merged recursively, but its own
     *       root value is never overwritten.</li>
     *   <li>If the source contains a {@code null} value for a key that already
     *       exists in the target, a {@link NullPointerException} is thrown.</li>
     * </ul>
     *
     * @throws NullPointerException if {@code other} is {@code null} or if a
     *                               {@code null} child map is encountered during recursion.
     */
//     public void putAll(KeyMap<V> other) {
//         if (!(m instanceof KeyMap)) {
//             return;
//         }
//         putAll((KeyMap<V>) m);
//     }

    /**
     * Helper used by the original SmallRye implementation – retained for completeness.
     */
    public StringBuilder toString(StringBuilder sb) {
        return toString(new StringBuilder()).toString();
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

    /**
     * Returns {@code true} if this node has no children, no {@code any} map and no root value.
     */
    @Override
    public boolean isEmpty() {
        return super.isEmpty() && rootValue == null && (any == null || any.isEmpty());
    }

    /**
     * Traverses (or creates) a chain of child maps for the supplied keys.
     * Example: {@code findOrAdd("a","b","c")} returns the node reachable via
     * {@code this.get("a").get("b").get("c")}, creating intermediate maps as necessary.
     */
//     @SafeVarargs
//     public final KeyMap<V> findOrAdd(String... keys) {
//         Objects.requireNonNull(keys, "keys");
//         KeyMap<V> current = this;
//         for (String key : keys) {
//             current = current.computeIfAbsent(key, k -> new KeyMap<>());
//         }
//         return current;
//     }

    /**
     * Overloaded {@code putAll} that accepts a generic {@link Map}.  According to
     * the test suite, this method must *ignore* maps that are **not** instances
     * of {@link KeyMap}.  Therefore we first check the runtime type; if it is
     * not a {@code KeyMap}, the method returns without modifying the target.
     *
     * @param m the map to merge
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public void putAll(Map<? extends String, ? extends KeyMap<V>> m) {
//         // The contract for this overload is to do nothing when the supplied map
//         // is not a KeyMap instance.
//         if (!(m instanceof KeyMap)) {
//             return;
//         }
//         // Safe to cast because we have just verified the runtime type.
//         putAll((KeyMap<V>) m);
//     }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        toString(sb);
        return sb.toString();
    }
}