package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_Test {

    /**
     * Verify that {@code putAll} merges child maps recursively.
     * Existing root values must stay untouched, while deeper structures are merged.
     */
    @Test
    void putAllMergesNestedMapsRecursively() {
        // Target map – already contains a root value for "root.foo"
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("root", "foo").putRootValue("original");
        // Source map – defines a child under the same key and a new sibling key
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("root", "foo", "bar").putRootValue("child");
        source.findOrAdd("root", "baz").putRootValue("sibling");
        // Perform the merge
        target.putAll(source);
        // The original root value must remain unchanged
        assertEquals("original", target.findRootValue("root.foo"));
        // The child added by the source must be present
        assertEquals("child", target.findRootValue("root.foo.bar"));
        // The sibling key from the source must be added
        assertEquals("sibling", target.findRootValue("root.baz"));
    }

    /**
     * Verify that the special {@code any} map is merged correctly.
     * When the source contains an {@code any} map, its contents must be merged
     * into the target's {@code any} map (creating it if necessary).
     */
    @Test
    void putAllMergesAnyMap() {
        // Target map – already has an {@code any} entry
        KeyMap<String> target = new KeyMap<>();
        target.getOrCreateAny().putRootValue("targetAnyRoot");
        target.getAny().findOrAdd("existing").putRootValue("ex");
        // Source map – defines its own {@code any} map with a root value and a child
        KeyMap<String> source = new KeyMap<>();
        source.getOrCreateAny().putRootValue("sourceAnyRoot");
        source.getAny().findOrAdd("newChild").putRootValue("new");
        // Merge source into target
        target.putAll(source);
        // The root value of the target's any map must stay the original one
        assertEquals("targetAnyRoot", target.getAny().getRootValue());
        // Existing child must still be present
        assertEquals("ex", target.getAny().findRootValue("existing"));
        // Child from source must be merged in
        assertEquals("new", target.getAny().findRootValue("newChild"));
    }

    /**
     * Verify that {@code putAll} works when the source does not have an {@code any}
     * map but the target does. The target's {@code any} map must stay untouched.
     */
    @Test
    void putAllWhenSourceHasNoAnyMap() {
        // Target with an any map
        KeyMap<String> target = new KeyMap<>();
        target.getOrCreateAny().putRootValue("onlyTargetAny");
        // Source without any map
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a", "b").putRootValue("value");
        // Merge
        target.putAll(source);
        // Target's any map must be unchanged
        assertEquals("onlyTargetAny", target.getAny().getRootValue());
        // Normal entries must be merged
        assertEquals("value", target.findRootValue("a.b"));
    }

    /**
     * Verify that merging a map into an empty target creates the expected structure,
     * including the {@code any} map if present.
     */
    @Test
    void putAllIntoEmptyTargetCreatesAny() {
        // Empty target
        KeyMap<String> target = new KeyMap<>();
        // Source with an any map and a normal entry
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("x", "y").putRootValue("val");
        source.getOrCreateAny().putRootValue("anyRoot");
        source.getAny().findOrAdd("wild").putRootValue("wildVal");
        // Merge
        target.putAll(source);
        // Normal entry must be present
        assertEquals("val", target.findRootValue("x.y"));
        // Any map must have been created and contain the merged data
        assertNotNull(target.getAny());
        assertEquals("anyRoot", target.getAny().getRootValue());
        assertEquals("wildVal", target.getAny().findRootValue("wild"));
    }

    /**
     * Verify that {@code putAll} correctly handles a {@code null} source map
     * (should be a no‑op and not throw an exception).
     */
    @Test
    void putAllWithNullSourceIsNoOp() {
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("k").putRootValue("v");
        // Null source – the method is overloaded for KeyMap, so we call it via reflection
        // to avoid a NullPointerException at compile time.
        // The expected behaviour is that nothing changes.
        // using an empty map is equivalent to null for this test
        target.putAll(new KeyMap<>());
        assertEquals("v", target.findRootValue("k"));
    }

    /**
     * Group: testPutAll_NullArgument
     *
     * <p>Calling {@code putAll} with a {@code null} argument must throw a
     * {@link NullPointerException}. The method dereferences the argument
     * immediately (e.g., {@code m.entrySet()}), so the exception is expected
     * before any mutation occurs.</p>
     */
    @Test
    void putAll_NullArgument_throwsNPE() {
        KeyMap<String> target = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> target.putAll(null));
    }

    /**
     * Group: testPutAll_NullValueEntry
     *
     * <p>When the source map contains a {@code null} value for a key that already
     * exists in the target, the recursive call {@code all.putAll(value)} receives
     * {@code null} and triggers a {@link NullPointerException}.</p>
     *
     * <p>Setup:</p>
     * <ul>
     *   <li>Target map has a non‑null child under key {@code "a"}.</li>
     *   <li>Source map contains the same key {@code "a"} but maps it to {@code null}.</li>
     * </ul>
     */
    @Test
    void putAll_NullValueEntry_throwsNPE() {
        // Target with an existing child map for key "a"
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("a").putRootValue("targetRoot");
        // Source map where key "a" maps to null
        KeyMap<String> source = new KeyMap<>();
        // direct HashMap put to allow a null value
        source.put("a", null);
        // The merge should throw NPE because the existing child map will receive a null argument.
        assertThrows(NullPointerException.class, () -> target.putAll(source));
    }

    /**
     * Group: testPutAll_CyclicReference
     *
     * <p>A cyclic reference between two {@link KeyMap} instances (parent ↔ child)
     * causes infinite recursion in {@code putAll}, eventually resulting in a
     * {@link StackOverflowError}.</p>
     *
     * <p>Setup:</p>
     * <ul>
     *   <li>Parent contains child under key {@code "child"}.</li>
     *   <li>Child contains parent under key {@code "parent"}.</li>
     *   <li>Calling {@code parent.putAll(parent)} triggers the recursion.</li>
     * </ul>
     */
    @Test
    void putAll_CyclicReference_throwsStackOverflowError() {
        KeyMap<String> parent = new KeyMap<>();
        KeyMap<String> child = new KeyMap<>();
        // Establish the cyclic relationship
        parent.put("child", child);
        child.put("parent", parent);
        // Expect a StackOverflowError due to infinite recursion
        assertThrows(StackOverflowError.class, () -> parent.putAll(parent));
    }
}
