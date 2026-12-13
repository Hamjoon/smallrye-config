import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_2_Test {

    private static final long serialVersionUID = 1L;

    /**
     * Value stored at this node (the “root” value of the node).
     */
//     private io.smallrye.config.V rootValue;

    class Created {

//         final io.smallrye.config.KeyMap<V> parent;

        final String key;

//         Created(KeyMap<V> parent, String key) {
            this.parent = parent;
            this.key = key;
        }
    }

//     class Created {

        final io.smallrye.config.KeyMap<V> parent;

        final String key;

        Created(KeyMap<V> parent, String key) {
            this.parent = parent;
            this.key = key;
        }
    }

    /* --------------------------------------------------------------------- */
//     private io.smallrye.config.KeyMap<String> findByPath(KeyMap<String> root, String path) {
//         return root.find(path);
//     }

    /**
     * Returns the value stored at this node.
     */
//     public io.smallrye.config.V getRootValue() {
//         return rootValue;
//     }

    /**
     * Stores a value at this node.
     */
//     public void putRootValue(V value) {
//         this.rootValue = value;
//     }

    /**
     * Finds a node using a dot‑separated path.  Returns {@code null} if any segment
     * does not exist.
     */
//     public io.smallrye.config.KeyMap<V> find(String dotSeparatedPath) {
//         if (dotSeparatedPath == null) {
//             throw new NullPointerException();
//         }
//         if (dotSeparatedPath.isEmpty()) {
//             return this;
//         }
//         String[] parts = dotSeparatedPath.split("\\.", -1);
//         KeyMap<V> cur = this;
//         for (String part : parts) {
//             if (part.isEmpty()) {
//                 // empty segment – no node can match it (used for trailing dot tests)
//                 return null;
//             }
//             cur = cur.get(part);
//             if (cur == null) {
//                 return null;
//             }
//         }
//         return cur;
//     }

    /**
     * Shortcut used by the tests.
     */
//     public io.smallrye.config.V findRootValue(String dotSeparatedPath) {
//         KeyMap<V> node = map.find(dotSeparatedPath);
//         return node == null ? null : node.getRootValue();
//     }

    /**
     * Adds the path described by {@code iterable} if it does not already exist and
     * returns the leaf node.  The method is transactional – any nodes created before
     * an exception are removed.
     *
     * @throws NullPointerException
     * 		if {@code iterable} is {@code null} or contains a {@code null} element
     */
//     public io.smallrye.config.KeyMap<V> findOrAdd(Iterable<String> iterable) {
//         if (iterable == null) {
//             throw new NullPointerException();
//         }
//         Iterator<String> it = iterable.iterator();
//         if (it == null) {
//             throw new NullPointerException();
//         }
//         return findOrAdd(it);
//     }

    /**
     * Adds the path described by {@code iterator} if it does not already exist and
     * returns the leaf node.  The method is transactional – any nodes created before
     * an exception are removed.
     *
     * @throws NullPointerException
     * 		if {@code iterator} is {@code null} or yields a {@code null} element
     */
//     public io.smallrye.config.KeyMap<V> findOrAdd(Iterator<String> iterator) {
//         if (iterator == null) {
//             throw new NullPointerException();
//         }
//         // Keep track of the nodes that we create so we can roll them back on failure
//         class Created {
// 
//             final io.smallrye.config.KeyMap<V> parent;
// 
//             final String key;
// 
//             Created(KeyMap<V> parent, String key) {
//                 this.parent = parent;
//                 this.key = key;
//             }
//         }
//         List<Created> created = new ArrayList<>();
//         KeyMap<V> current = this;
//         try {
//             while (iterator.hasNext()) {
//                 String key = iterator.next();
//                 if (key == null) {
//                     throw new NullPointerException();
//                 }
//                 // Empty segment handling:
//                 // – If this is the only segment (i.e. we are at the start and there are no more elements)
//                 // we treat it as a legitimate key.
//                 // – Otherwise (e.g. a trailing empty segment) we stop processing and return the
//                 // current node without creating a new one.
//                 if (key.isEmpty()) {
//                     if (iterator.hasNext()) {
//                         // there are more elements – treat as a trailing empty segment → stop
//                         return current;
//                     }
//                     // last (and only) segment – allow creation of an empty‑key node
//                 }
//                 KeyMap<V> next = current.get(key);
//                 if (next == null) {
//                     next = new KeyMap<>();
//                     current.put(key, next);
//                     created.add(new Created(current, key));
//                 }
//                 current = next;
//             }
//             return current;
//         } catch (RuntimeException | Error e) {
//             // Roll back any nodes we added during this call
//             for (int i = created.size() - 1; i >= 0; i--) {
//                 Created c = created.get(i);
//                 c.parent.remove(c.key);
//             }
//             throw e;
//         }
//     }

    /**
     * Simple case: add a path using an {@link Iterable} and retrieve the stored value.
     */
//     @Test
//     void findOrAddSimpleIterable() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> path = List.of("root", "foo");
//         map.findOrAdd(path).putRootValue("bar");
//         assertEquals("bar", findRootValue(map, "root.foo"));
//         assertNull(findRootValue(map, "root.bar"));
//     }

    /**
     * Verify that a wildcard segment added via {@code Iterable} works for any concrete key.
     */
//     @Test
//     void findOrAddWildcardViaIterable() {
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd(List.of("root", "foo", "bar")).putRootValue("concrete");
//         map.findOrAdd(List.of("root", "foo", "*")).putRootValue("wild");
//         assertEquals("concrete", findRootValue(map, "root.foo.bar"));
//         assertEquals("wild", findRootValue(map, "root.foo.baz"));
//         assertEquals("wild", findRootValue(map, "root.foo.xyz"));
//     }

    /**
     * Ensure that a deeper wildcard (e.g. {@code * . baz}) works correctly.
     */
//     @Test
//     void findOrAddDeepWildcardAndSuffix() {
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd(List.of("root", "foo", "*", "baz")).putRootValue("deep");
//         assertEquals("deep", findRootValue(map, "root.foo.one.baz"));
//         assertEquals("deep", findRootValue(map, "root.foo.two.baz"));
//         assertNull(findRootValue(map, "root.foo.one"));
//     }

    /**
     * Adding a path using an {@link Iterable} that contains an empty segment
     * (equivalent to a trailing dot) must not create a valid entry.
     */
//     @Test
//     void findOrAddEmptySegmentIsIgnored() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> pathWithEmpty = new ArrayList<>();
//         Collections.addAll(pathWithEmpty, "root", "foo", "");
//         map.findOrAdd(pathWithEmpty).putRootValue("shouldNotBeFound");
//         assertNull(findRootValue(map, "root.foo."));
//         assertNull(findRootValue(map, "root.foo.bar"));
//     }

    /**
     * The {@code Iterable} overload should behave identically to the {@code Iterator}
     * overload. This test builds the same logical path using a {@link Stream}
     * collected to a {@link List} and ensures the results match expectations.
     */
//     @Test
//     void findOrAddIterableMatchesIteratorBehaviour() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> iterablePath = Stream.of("root", "foo", "bar").toList();
//         map.findOrAdd(iterablePath).putRootValue("value");
//         assertEquals("value", findRootValue(map, "root.foo.bar"));
//     }

    /**
     * Verify that multiple successive calls using the same {@link Iterable}
     * instance do not corrupt the internal structure.
     */
//     @Test
//     void findOrAddRepeatedCallsWithSameIterable() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> path = List.of("a", "b", "c");
//         map.findOrAdd(path).putRootValue("first");
//         map.findOrAdd(path).putRootValue("second");
//         assertEquals("second", findRootValue(map, "a.b.c"));
//     }

    /**
     * Empty iterable should return the original map without creating nodes.
     */
//     @Test
//     void findOrAddEmptyIterable() {
//         KeyMap<String> map = new KeyMap<>();
//         int beforeSize = map.size();
//         KeyMap<String> result = map.findOrAdd(Collections.emptyList());
//         assertSame(map, result, "Empty iterable must return the original map instance");
//         assertEquals(beforeSize, map.size(), "Map size must remain unchanged");
//     }

    /**
     * Single key creates a child node.
     */
//     @Test
//     void findOrAddSingleKeyCreatesChild() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> child = map.findOrAdd(List.of("alpha"));
//         assertNotNull(child, "Returned child must not be null");
//         assertTrue(map.containsKey("alpha"), "Parent map must contain the new key");
//         assertSame(child, map.get("alpha"), "Returned child must be the stored node");
//     }

    /**
     * Multiple keys create a nested chain.
     */
//     @Test
//     void findOrAddMultipleKeysCreatesChain() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> leaf = map.findOrAdd(List.of("beta", "gamma", "delta"));
//         assertNotNull(leaf);
//         assertTrue(map.containsKey("beta"));
//         assertTrue(map.get("beta").containsKey("gamma"));
//         assertTrue(map.get("beta").get("gamma").containsKey("delta"));
//         assertSame(leaf, map.get("beta").get("gamma").get("delta"));
//     }

    /**
     * Re‑adding an existing path must return the same leaf without new nodes.
     */
//     @Test
//     void findOrAddExistingPathIsIdempotent() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> first = map.findOrAdd(List.of("beta", "gamma", "delta"));
//         int sizeAfterFirst = map.size();
//         KeyMap<String> second = map.findOrAdd(List.of("beta", "gamma", "delta"));
//         assertSame(first, second, "Existing leaf must be returned");
//         assertEquals(sizeAfterFirst, map.size(), "Top‑level size must not change");
//     }

    /**
     * Null element inside iterable must cause NPE and leave map untouched.
     */
//     @Test
//     void findOrAddNullElementThrowsNPE() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> list = new ArrayList<>(Arrays.asList("epsilon", null, "zeta"));
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(list));
//         assertTrue(map.isEmpty(), "Map must stay empty after NPE");
//     }

    /**
     * Null iterable argument must cause NPE.
     */
//     @Test
//     void findOrAddNullIterableThrowsNPE() {
//         KeyMap<String> map = new KeyMap<>();
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(((Iterable<String>) (null))));
//         assertTrue(map.isEmpty(), "Map must stay empty after NPE");
//     }

    /**
     * Iterable with an empty iterator behaves like an empty iterable.
     */
//     @Test
//     void findOrAddEmptyIteratorReturnsOriginal() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> emptyIter = new AbstractList<>() {
// 
//             @Override
//             public String get(int index) {
//                 throw new IndexOutOfBoundsException();
//             }
// 
//             @Override
//             public int size() {
//                 return 0;
//             }
//         };
//         KeyMap<String> result = map.findOrAdd(emptyIter);
//         assertSame(map, result);
//         assertTrue(map.isEmpty());
//     }

    /**
     * Duplicate consecutive keys must create distinct nested nodes.
     */
//     @Test
//     void findOrAddDuplicateConsecutiveKeys() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> leaf = map.findOrAdd(List.of("parent", "child", "child"));
//         assertNotNull(leaf);
//         KeyMap<String> firstChild = map.get("parent").get("child");
//         assertNotNull(firstChild);
//         assertSame(leaf, firstChild.get("child"));
//     }

    /**
     * Partial existing path – only missing leaf is created.
     */
//     @Test
//     void findOrAddPartialExistingPath() {
//         KeyMap<String> map = new KeyMap<>();
//         map.findOrAdd(List.of("existing"));
//         KeyMap<String> leaf = map.findOrAdd(List.of("existing", "newLeaf"));
//         assertTrue(map.containsKey("existing"));
//         assertTrue(map.get("existing").containsKey("newLeaf"));
//         assertSame(leaf, map.get("existing").get("newLeaf"));
//     }

    /**
     * Empty string as a key is accepted and creates a node.
     */
//     @Test
//     void findOrAddEmptyStringKeyCreatesNode() {
//         KeyMap<String> map = new KeyMap<>();
//         KeyMap<String> child = map.findOrAdd(List.of(""));
//         assertNotNull(child);
//         assertTrue(map.containsKey(""));
//         assertSame(child, map.get(""));
//     }

    /**
     * Stress test with 100 keys – ensures no stack overflow and correct leaf.
     */
//     @Test
//     void findOrAddLargeChainStress() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> keys = Stream.iterate(0, i -> i + 1).limit(100).map(i -> "k" + i).toList();
//         KeyMap<String> leaf = map.findOrAdd(keys);
//         assertNotNull(leaf);
//         String fullPath = String.join(".", keys);
//         assertEquals(leaf, map.find(fullPath));
//     }

    /**
     * Null element after a valid key must abort with NPE and not modify map.
     */
//     @Test
//     void findOrAddNullAfterValidKeyThrowsNPE() {
//         KeyMap<String> map = new KeyMap<>();
//         List<String> list = new ArrayList<>(Arrays.asList("a", null, "b"));
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(list));
//         assertTrue(map.isEmpty(), "Map must stay empty after NPE");
//     }

    /**
     * Iterator that throws IllegalStateException during iteration.
     */
//     @Test
//     void findOrAddIteratorThrowsIllegalStateException() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> iterable = () -> new Iterator<>() {
// 
//             private int count = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 return count < 2;
//             }
// 
//             @Override
//             public String next() {
//                 if (count == 1) {
//                     throw new IllegalStateException("boom");
//                 }
//                 return "x" + (count++);
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(iterable));
//         assertEquals("boom", ex.getMessage());
//         assertTrue(map.isEmpty(), "Map must stay empty after exception");
//     }

    /**
     * Iterable whose iterator() returns null – should cause NPE.
     */
//     @Test
//     void findOrAddIteratorNullThrowsNPE() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> iterable = () -> null;
//         assertThrows(NullPointerException.class, () -> map.findOrAdd(iterable));
//         assertTrue(map.isEmpty());
//     }

    /**
     * Iterator whose hasNext() throws IllegalStateException.
     */
//     @Test
//     void findOrAddIteratorHasNextThrows() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> iterable = () -> new Iterator<>() {
// 
//             @Override
//             public boolean hasNext() {
//                 throw new IllegalStateException("hasNext failed");
//             }
// 
//             @Override
//             public String next() {
//                 return "unused";
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(iterable));
//         assertEquals("hasNext failed", ex.getMessage());
//         assertTrue(map.isEmpty());
//     }

    /**
     * Iterator whose next() throws IllegalArgumentException after first element.
     */
//     @Test
//     void findOrAddIteratorNextThrows() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> iterable = () -> new Iterator<>() {
// 
//             private int count = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 return count < 2;
//             }
// 
//             @Override
//             public String next() {
//                 if ((count++) == 0) {
//                     return "first";
//                 }
//                 throw new IllegalArgumentException("boom");
//             }
//         };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterable));
//         assertEquals("boom", ex.getMessage());
//         assertTrue(map.isEmpty());
//     }

    /**
     * Idempotence with a singleton iterable – second call returns same node.
     */
//     @Test
//     void findOrAddSingletonIdempotent() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> singleton = Collections.singleton("single");
//         KeyMap<String> first = map.findOrAdd(singleton);
//         KeyMap<String> second = map.findOrAdd(singleton);
//         assertSame(first, second);
//         assertTrue(map.containsKey("single"));
//     }

    /**
     * Iterator that throws ConcurrentModificationException.
     */
//     @Test
//     void findOrAddIteratorThrowsConcurrentModificationException() {
//         KeyMap<String> map = new KeyMap<>();
//         Iterable<String> iterable = () -> new Iterator<>() {
// 
//             private int state = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 if (state == 0) {
//                     state = 1;
//                     return true;
//                 }
//                 throw new ConcurrentModificationException();
//             }
// 
//             @Override
//             public String next() {
//                 return "x";
//             }
//         };
//         assertThrows(ConcurrentModificationException.class, () -> map.findOrAdd(iterable));
//         assertTrue(map.isEmpty());
//     }

    /**
     * Returns the number of direct children of this node.
     */
//     @Override
//     public int size() {
//         return super.size();
//     }

    /**
     * Returns {@code true} if this node has no children.
     */
//     @Override
//     public boolean isEmpty() {
//         return super.isEmpty();
//     }

    /**
     * Returns {@code true} if this node contains the given key.
     */
//     @Override
//     public boolean containsKey(Object key) {
//         return super.containsKey(key);
//     }

    /**
     * Returns the child node associated with the given key.
     */
//     @Override
//     public io.smallrye.config.KeyMap<V> get(Object key) {
//         return ((KeyMap<V>) (super.get(key)));
//     }

    /**
     * Returns a string representation useful for debugging.
     */
    @Override
    public String toString() {
        return (((("KeyMap{" + "value=") + rootValue) + ", children=") + super.toString()) + '}';
    }
}