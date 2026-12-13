package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_2_Test {

    private KeyMap<String> target;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh target map for each test
        target = new KeyMap<>();
    }

    @Test
    void putAll_WithKeyMap_MergesAndOverrides() {
        // Arrange – target already contains a value for "a"
        target.findOrAdd("a").putRootValue("old");
        target.findOrAdd("c").putRootValue("keep");
        // Source KeyMap with an overriding value for "a" and a new entry "b"
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue("new");
        source.findOrAdd("b").putRootValue("added");
        // Act
        target.putAll(source);
        // Assert – overridden, added and untouched entries
        assertEquals("new", target.findRootValue("a"), "Value for key 'a' should be overridden");
        assertEquals("added", target.findRootValue("b"), "Value for key 'b' should be added");
        assertEquals("keep", target.findRootValue("c"), "Existing unrelated key should stay unchanged");
    }

    @Test
    void putAll_WithRegularMap_MergesAndOverrides() {
        // Arrange – target contains a value for "x"
        target.findOrAdd("x").putRootValue("original");
        target.findOrAdd("y").putRootValue("stay");
        // Build a regular HashMap<String, KeyMap<String>>
        Map<String, KeyMap<String>> map = new HashMap<>();
        // Entry that overrides "x"
        KeyMap<String> overrideNode = new KeyMap<>();
        // root of this sub‑map
        overrideNode.findOrAdd("").putRootValue("overridden");
        map.put("x", overrideNode);
        // New entry "z"
        KeyMap<String> newNode = new KeyMap<>();
        newNode.findOrAdd("").putRootValue("newValue");
        map.put("z", newNode);
        // Act
        target.putAll(map);
        // Assert
        assertEquals("overridden", target.findRootValue("x"), "Key 'x' should be overridden by map entry");
        assertEquals("newValue", target.findRootValue("z"), "Key 'z' should be added from map entry");
        assertEquals("stay", target.findRootValue("y"), "Key 'y' should remain unchanged");
    }

    @Test
    void putAll_WithEmptyMap_NoChanges() {
        // Arrange – populate target with a couple of entries
        target.findOrAdd("alpha").putRootValue("1");
        target.findOrAdd("beta").putRootValue("2");
        // Empty source maps
        KeyMap<String> emptyKeyMap = new KeyMap<>();
        Map<String, KeyMap<String>> emptyRegularMap = new HashMap<>();
        // Act – both overloads with empty maps
        target.putAll(emptyKeyMap);
        target.putAll(emptyRegularMap);
        // Assert – original entries are still present and unchanged
        assertEquals("1", target.findRootValue("alpha"));
        assertEquals("2", target.findRootValue("beta"));
        assertEquals(2, target.keySet().size(), "Only the original two keys should be present");
    }

    /**
     * Verify that when the argument implements {@code KeyMap}, the overload
     * {@code putAll(KeyMap)} is used and the exact {@code KeyMap} instances
     * from the source become the values in the target (no copies are made).
     */
    @Test
    void putAll_WithKeyMapArgument_CopiesReferences() {
        // Arrange – source KeyMap with two entries, each having a root value
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue("1");
        source.findOrAdd("b").putRootValue("2");
        // Act – delegate to the overload via the Map version
        target.putAll(source);
        // Assert – the target contains the same KeyMap objects (identity)
        KeyMap<String> aInTarget = target.get("a");
        KeyMap<String> bInTarget = target.get("b");
        assertNotNull(aInTarget, "Entry 'a' must exist in target");
        assertNotNull(bInTarget, "Entry 'b' must exist in target");
        assertSame(source.get("a"), aInTarget, "The stored value for 'a' should be the same instance as in source");
        assertSame(source.get("b"), bInTarget, "The stored value for 'b' should be the same instance as in source");
        // Also verify root values are correctly accessible
        assertEquals("1", target.findRootValue("a"));
        assertEquals("2", target.findRootValue("b"));
    }

    /**
     * When the source {@code KeyMap} contains a key that already exists in the
     * target, the existing mapping must be replaced (overwritten) with the
     * source's mapping.
     */
    @Test
    void putAll_WithKeyMapArgument_OverridesExisting() {
        // Arrange – target already has key "x" with root value "old"
        target.findOrAdd("x").putRootValue("old");
        // Source KeyMap: overrides "x" and adds a new key "y"
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x").putRootValue("new");
        source.findOrAdd("y").putRootValue("yVal");
        // Act
        target.putAll(source);
        // Assert – "x" is replaced, "y" is added, and no other keys are affected
        assertEquals("new", target.findRootValue("x"), "Existing key 'x' should be overwritten by source");
        assertEquals("yVal", target.findRootValue("y"), "New key 'y' should be added from source");
    }

    /**
     * Passing {@code null} to {@code putAll(Map)} should result in a
     * {@link NullPointerException}. The implementation delegates to
     * {@code super.putAll(null)} which throws the exception.
     */
    @Test
    void putAll_WithNullArgument_ThrowsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> target.putAll((Map<String, KeyMap<String>>) null), "Calling putAll(null) should throw NullPointerException");
    }
}
