import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_keySet_Test {

//     class LocalMutatingKeyMap<V> extends KeyMap<V> {

//         @Override
//         public io.smallrye.config.KeyMap<V> find(final String path) {
//             // Mutate the map during iteration: add a new dummy entry.
//             this.put("mutated", new KeyMap<>());
//             return super.find(path);
//         }
    }

    /**
     * Helper subclass that mutates the map during a {@code find()} call.
     * Used by the concurrent‑modification test.
     */
//     class LocalMutatingKeyMap<V> extends KeyMap<V> {

        @Override
        public io.smallrye.config.KeyMap<V> find(final String path) {
            // Mutate the map during iteration: add a new dummy entry.
            this.put("mutated", new KeyMap<>());
            return super.find(path);
        }
    }

    /**
     * Another helper subclass that mutates the map during a {@code find()} call.
     */
//     class MutatingKeyMap<V> extends KeyMap<V> {

//         @Override
//         public io.smallrye.config.KeyMap<V> find(final String path) {
//             // Mutate the map during iteration: add a new dummy entry.
//             this.put("mutated", new KeyMap<>());
//             return super.find(path);
//         }
    }

//     class LocalMutatingKeyMap<V> extends KeyMap<V> {

        @Override
        public io.smallrye.config.KeyMap<V> find(final String path) {
            // Mutate the map during iteration: add a new dummy entry.
            this.put("mutated", new KeyMap<>());
            return super.find(path);
        }
    }

//     @Test
//     void keySet_simpleHierarchy() {
//         KeyMap<String> map = new KeyMap<>();
//         // Build a small hierarchy
//         map.findOrAdd("root.foo").putRootValue("bar");
//         map.findOrAdd("root.foo.bar").putRootValue("baz");
//         map.findOrAdd("root.foo.bar.*").putRootValue("baz");
//         map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
//         // Verify that the values can be retrieved (sanity check)
//         assertEquals("bar", map.findRootValue("root.foo"));
//         assertEquals("baz", map.findRootValue("root.foo.bar"));
//         assertEquals("baz", map.findRootValue("root.foo.bar.x"));
//         assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
//         // Exercise the method under test
//         Set<String> keys = map.keySet();
//         // Expected keys: the four leaf entries that have a root value
//         assertEquals(4, keys.size(), "Unexpected number of keys returned by keySet()");
//         assertTrue(keys.contains("root.foo"));
//         assertTrue(keys.contains("root.foo.bar"));
//         assertTrue(keys.contains("root.foo.bar.x"));
//         assertTrue(keys.contains("root.foo.bar.x.baz"));
//     }

//     @Test
//     void keySet_withArrayNotation() {
//         KeyMap<String> map = new KeyMap<>();
//         // Add entries that use array‑style brackets
//         map.findOrAdd("list[0]").putRootValue("first");
//         map.findOrAdd("list[0].foo").putRootValue("nested");
//         map.findOrAdd("list[1]").putRootValue("second");
//         map.findOrAdd("list[1].bar").putRootValue("secondNested");
//         // Sanity checks for retrieval
//         assertEquals("first", map.findRootValue("list[0]"));
//         assertEquals("nested", map.findRootValue("list[0].foo"));
//         assertEquals("second", map.findRootValue("list[1]"));
//         assertEquals("secondNested", map.findRootValue("list[1].bar"));
//         // Invoke keySet()
//         Set<String> keys = map.keySet();
//         // All leaf keys that have a root value should be present
//         assertEquals(4, keys.size(), "Unexpected number of keys for array‑style entries");
//         assertTrue(keys.contains("list[0]"));
//         assertTrue(keys.contains("list[0].foo"));
//         assertTrue(keys.contains("list[1]"));
//         assertTrue(keys.contains("list[1].bar"));
//     }

//     @Test
//     void keySet_mixedStarAndBracket() {
//         KeyMap<String> map = new KeyMap<>();
//         // Mix star wildcard and bracket notation
//         map.findOrAdd("map.key.*").putRootValue("wild");
//         map.findOrAdd("map.key.*[0]").putRootValue("indexed");
//         map.findOrAdd("map.key.*[0].sub").putRootValue("deep");
//         // Verify look‑ups via wildcard handling
//         assertEquals("wild", map.findRootValue("map.key.one"));
//         assertEquals("indexed", map.findRootValue("map.key.one[0]"));
//         assertEquals("deep", map.findRootValue("map.key.one[0].sub"));
//         // keySet should flatten the structure correctly
//         Set<String> keys = map.keySet();
//         // Expected leaf keys
//         assertEquals(3, keys.size(), "Unexpected number of keys for mixed wildcard/bracket scenario");
//         assertTrue(keys.contains("map.key.one"));
//         assertTrue(keys.contains("map.key.one[0]"));
//         assertTrue(keys.contains("map.key.one[0].sub"));
//     }

//     @Test
//     void keySet_EmptyMap() {
//         // When the KeyMap is empty, keySet() should return an empty set.
//         KeyMap<String> map = new KeyMap<>();
//         Set<String> keys = map.keySet();
//         assertTrue(keys.isEmpty(), "keySet() of an empty map must be empty");
//     }

//     @Test
//     void keySet_SingleRootValue() {
//         // Single key "foo" with a root value, no children.
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("foo").putRootValue("value");
//         Set<String> keys = map.keySet();
//         assertEquals(Set.of("foo"), keys, "Only the root key should be present");
//     }

//     @Test
//     void keySet_NestedChildKey() {
//         // Top‑level key "parent" whose child "child" has a root value.
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("parent").findOrAdd("child").putRootValue("v");
//         Set<String> keys = map.keySet();
//         assertEquals(Set.of("parent.child"), keys, "Nested child key should be concatenated with a dot");
//     }

//     @Test
//     void keySet_ArraySyntaxBracketEnd() {
//         // Top‑level key ends with "[" and its child starts with "]".
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("list[").findOrAdd("]").putRootValue("v");
//         Set<String> keys = map.keySet();
//         assertEquals(Set.of("list[]"), keys, "Bracket‑end concatenation should omit the dot");
//     }

//     @Test
//     void keySet_MixedBracketAndDot() {
//         // "config" has two children: "[0]" (array‑style) and "sub".
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("config").findOrAdd("[0]").putRootValue("v0");
//         map.findOrAdd("config").findOrAdd("sub").putRootValue("vsub");
//         Set<String> keys = map.keySet();
//         Set<String> expected = new HashSet<>();
//         expected.add("config[0]");
//         expected.add("config.sub");
//         assertEquals(expected, keys, "Mixed bracket and dot children must be represented correctly");
//     }

//     @Test
//     void keySet_DeepNestedMultipleLevels() {
//         // Three‑level nesting: a → b → c with a root value only at the deepest level.
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("deep");
//         Set<String> keys = map.keySet();
//         assertEquals(Set.of("a.b.c"), keys, "Fully‑qualified path of deepest leaf should be returned");
//     }

//     @Test
//     void keySet_ChildWithoutRootValueButGrandchildHas() {
//         // "x" has no root value, but its child "y" does.
//         KeyMap<String> map = new KeyMap<>();
//         // no root value on "x"
//         map.findOrAdd("x");
//         map.findOrAdd("x").findOrAdd("y").putRootValue("v");
//         Set<String> keys = map.keySet();
//         assertEquals(Set.of("x.y"), keys, "Only the leaf with a root value should appear");
//     }

//     @Test
//     void keySet_MultipleChildrenCombination() {
//         // Root contains "a" (root value) and "b.c" (nested root value).
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd("a").putRootValue("va");
//         map.findOrAdd("b").findOrAdd("c").putRootValue("vc");
//         Set<String> keys = map.keySet();
//         Set<String> expected = new HashSet<>();
//         expected.add("a");
//         expected.add("b.c");
//         assertEquals(expected, keys, "Both simple and nested keys must be present");
//     }

//     @Test
//     void keySet_NullKeyNPE() {
//         // Inserting a null key should cause a NullPointerException when keySet() is called.
//         KeyMap<String> map = new KeyMap<>();
//         // Directly use the underlying HashMap put to insert a null key.
//         map.put(null, new KeyMap<>());
//         assertThrows(NullPointerException.class, map::keySet, "Calling keySet() with a null key in the map must throw NPE");
//     }

//     @Test
//     void keySet_CyclicReferenceStackOverflow() {
//         // Build a cycle: a → b → c → (back to root)
//         KeyMap<String> root = new KeyMap<>();
//         KeyMap<String> a = root.findOrAdd("a");
//         KeyMap<String> b = a.findOrAdd("b");
//         // Introduce the cycle by putting the root as a child of b under key "c"
//         b.put("c", root);
//         // The recursive traversal in keySet() should eventually overflow the stack.
//         assertThrows(StackOverflowError.class, root::keySet, "A cyclic map structure should cause StackOverflowError during keySet()");
//     }

//     @Test
//     void keySet_ConcurrentModificationExceptionDuringKeySet() {
//         // Subclass KeyMap to mutate the map while keySet() iterates over it.
//         class LocalMutatingKeyMap<V> extends KeyMap<V> {
// 
//             @Override
//             public io.smallrye.config.KeyMap<V> find(final String path) {
//                 // Mutate the map during iteration: add a new dummy entry.
//                 this.put("mutated", new KeyMap<>());
//                 return super.find(path);
//             }
//         }
//         LocalMutatingKeyMap<String> map = new LocalMutatingKeyMap<>();
//         // Add a normal entry so that find() will be invoked during keySet().
//         map.findOrAdd("normal").putRootValue("v");
//         // Expect a ConcurrentModificationException because the underlying map is modified
//         // while its iterator (used in keySet()) is active.
//         assertThrows(ConcurrentModificationException.class, map::keySet, "Mutating the map during keySet() iteration must trigger CME");
//     }
}