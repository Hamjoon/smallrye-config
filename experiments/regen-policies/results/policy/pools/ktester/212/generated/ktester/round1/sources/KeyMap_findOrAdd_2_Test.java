package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_2_Test {

    /* --------------------------------------------------------------------- */
    private KeyMap<String> findByPath(KeyMap<String> root, String path) {
        return root.find(path);
    }

    /**
     * Simple case: add a path using an {@link Iterable} and retrieve the stored value.
     */
    @Test
    void findOrAddSimpleIterable() {
        KeyMap<String> map = new KeyMap<>();
        List<String> path = List.of("root", "foo");
        map.findOrAdd(path).putRootValue("bar");
        assertEquals("bar", map.findRootValue("root.foo"));
        // A non‑existing sibling must return {@code null}
        assertNull(map.findRootValue("root.bar"));
    }

    /**
     * Verify that a wildcard segment added via {@code Iterable} works for any concrete key.
     */
    @Test
    void findOrAddWildcardViaIterable() {
        KeyMap<String> map = new KeyMap<>();
        // Add a concrete value first
        map.findOrAdd(List.of("root", "foo", "bar")).putRootValue("concrete");
        // Add a wildcard under the same parent
        map.findOrAdd(List.of("root", "foo", "*")).putRootValue("wild");
        // Concrete path should keep its own value
        assertEquals("concrete", map.findRootValue("root.foo.bar"));
        // Any other child under "root.foo" should resolve to the wildcard value
        assertEquals("wild", map.findRootValue("root.foo.baz"));
        assertEquals("wild", map.findRootValue("root.foo.xyz"));
    }

    /**
     * Ensure that a deeper wildcard (e.g. {@code * . baz}) works correctly.
     */
    @Test
    void findOrAddDeepWildcardAndSuffix() {
        KeyMap<String> map = new KeyMap<>();
        // root.foo.*.baz -> "deep"
        map.findOrAdd(List.of("root", "foo", "*", "baz")).putRootValue("deep");
        // The wildcard should match any intermediate segment before {@code baz}
        assertEquals("deep", map.findRootValue("root.foo.one.baz"));
        assertEquals("deep", map.findRootValue("root.foo.two.baz"));
        // Missing the final {@code baz} segment must not match
        assertNull(map.findRootValue("root.foo.one"));
    }

    /**
     * Adding a path using an {@link Iterable} that contains an empty segment
     * (equivalent to a trailing dot) must not create a valid entry.
     */
    @Test
    void findOrAddEmptySegmentIsIgnored() {
        KeyMap<String> map = new KeyMap<>();
        // Build an Iterable that ends with an empty string
        List<String> pathWithEmpty = new ArrayList<>();
        Collections.addAll(pathWithEmpty, "root", "foo", "");
        map.findOrAdd(pathWithEmpty).putRootValue("shouldNotBeFound");
        // The empty segment should break the lookup – the value is not reachable
        assertNull(map.findRootValue("root.foo."));
        // Normal sibling look‑ups remain unaffected
        assertNull(map.findRootValue("root.foo.bar"));
    }

    /**
     * The {@code Iterable} overload should behave identically to the {@code Iterator}
     * overload. This test builds the same logical path using a {@link Stream}
     * collected to a {@link List} and ensures the results match expectations.
     */
    @Test
    void findOrAddIterableMatchesIteratorBehaviour() {
        KeyMap<String> map = new KeyMap<>();
        List<String> iterablePath = Stream.of("root", "foo", "bar").toList();
        map.findOrAdd(iterablePath).putRootValue("value");
        // The same path expressed as a string works via the normal lookup API
        assertEquals("value", map.findRootValue("root.foo.bar"));
    }

    /**
     * Verify that multiple successive calls using the same {@link Iterable}
     * instance do not corrupt the internal structure.
     */
    @Test
    void findOrAddRepeatedCallsWithSameIterable() {
        KeyMap<String> map = new KeyMap<>();
        List<String> path = List.of("a", "b", "c");
        map.findOrAdd(path).putRootValue("first");
        // Second call should return the same node, allowing us to replace the value
        map.findOrAdd(path).putRootValue("second");
        assertEquals("second", map.findRootValue("a.b.c"));
    }

    /**
     * Empty iterable should return the original map without creating nodes.
     */
    @Test
    void findOrAddEmptyIterable() {
        KeyMap<String> map = new KeyMap<>();
        int beforeSize = map.size();
        KeyMap<String> result = map.findOrAdd(Collections.emptyList());
        assertSame(map, result, "Empty iterable must return the original map instance");
        assertEquals(beforeSize, map.size(), "Map size must remain unchanged");
    }

    /**
     * Single key creates a child node.
     */
    @Test
    void findOrAddSingleKeyCreatesChild() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd(List.of("alpha"));
        assertNotNull(child, "Returned child must not be null");
        assertTrue(map.containsKey("alpha"), "Parent map must contain the new key");
        assertSame(child, map.get("alpha"), "Returned child must be the stored node");
    }

    /**
     * Multiple keys create a nested chain.
     */
    @Test
    void findOrAddMultipleKeysCreatesChain() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> leaf = map.findOrAdd(List.of("beta", "gamma", "delta"));
        assertNotNull(leaf);
        assertTrue(map.containsKey("beta"));
        assertTrue(map.get("beta").containsKey("gamma"));
        assertTrue(map.get("beta").get("gamma").containsKey("delta"));
        assertSame(leaf, map.get("beta").get("gamma").get("delta"));
    }

    /**
     * Re‑adding an existing path must return the same leaf without new nodes.
     */
    @Test
    void findOrAddExistingPathIsIdempotent() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> first = map.findOrAdd(List.of("beta", "gamma", "delta"));
        // top‑level size
        int sizeAfterFirst = map.size();
        KeyMap<String> second = map.findOrAdd(List.of("beta", "gamma", "delta"));
        assertSame(first, second, "Existing leaf must be returned");
        assertEquals(sizeAfterFirst, map.size(), "Top‑level size must not change");
    }

    /**
     * Null element inside iterable must cause NPE and leave map untouched.
     */
    @Test
    void findOrAddNullElementThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        List<String> list = List.of("epsilon", null, "zeta");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(list));
        assertTrue(map.isEmpty(), "Map must stay empty after NPE");
    }

    /**
     * Null iterable argument must cause NPE.
     */
    @Test
    void findOrAddNullIterableThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> map.findOrAdd((Iterable<String>) null));
        assertTrue(map.isEmpty(), "Map must stay empty after NPE");
    }

    /**
     * Iterable with an empty iterator behaves like an empty iterable.
     */
    @Test
    void findOrAddEmptyIteratorReturnsOriginal() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> emptyIter = new AbstractList<>() {

            @Override
            public String get(int index) {
                throw new IndexOutOfBoundsException();
            }

            @Override
            public int size() {
                return 0;
            }
        };
        KeyMap<String> result = map.findOrAdd(emptyIter);
        assertSame(map, result);
        assertTrue(map.isEmpty());
    }

    /**
     * Duplicate consecutive keys must create distinct nested nodes.
     */
    @Test
    void findOrAddDuplicateConsecutiveKeys() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> leaf = map.findOrAdd(List.of("parent", "child", "child"));
        assertNotNull(leaf);
        // Verify the hierarchy: parent → child → child
        KeyMap<String> firstChild = map.get("parent").get("child");
        assertNotNull(firstChild);
        assertSame(leaf, firstChild.get("child"));
    }

    /**
     * Partial existing path – only missing leaf is created.
     */
    @Test
    void findOrAddPartialExistingPath() {
        KeyMap<String> map = new KeyMap<>();
        // Create the prefix "existing"
        map.findOrAdd(List.of("existing"));
        // Now add a new leaf under the existing prefix
        KeyMap<String> leaf = map.findOrAdd(List.of("existing", "newLeaf"));
        assertTrue(map.containsKey("existing"));
        assertTrue(map.get("existing").containsKey("newLeaf"));
        assertSame(leaf, map.get("existing").get("newLeaf"));
    }

    /**
     * Empty string as a key is accepted and creates a node.
     */
    @Test
    void findOrAddEmptyStringKeyCreatesNode() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd(List.of(""));
        assertNotNull(child);
        assertTrue(map.containsKey(""));
        assertSame(child, map.get(""));
    }

    /**
     * Stress test with 100 keys – ensures no stack overflow and correct leaf.
     */
    @Test
    void findOrAddLargeChainStress() {
        KeyMap<String> map = new KeyMap<>();
        List<String> keys = Stream.iterate(0, i -> i + 1).limit(100).map(i -> "k" + i).toList();
        KeyMap<String> leaf = map.findOrAdd(keys);
        assertNotNull(leaf);
        // Verify that the leaf is reachable via the full path
        String fullPath = String.join(".", keys);
        assertEquals(leaf, map.find(fullPath));
    }

    /**
     * Null element after a valid key must abort with NPE and not modify map.
     */
    @Test
    void findOrAddNullAfterValidKeyThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        List<String> list = List.of("a", null, "b");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(list));
        assertTrue(map.isEmpty(), "Map must stay empty after NPE");
    }

    /**
     * Iterator that throws IllegalStateException during iteration.
     */
    @Test
    void findOrAddIteratorThrowsIllegalStateException() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> iterable = () -> new Iterator<>() {

            private int count = 0;

            @Override
            public boolean hasNext() {
                return count < 2;
            }

            @Override
            public String next() {
                if (count == 1) {
                    throw new IllegalStateException("boom");
                }
                return "x" + count++;
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(iterable));
        assertEquals("boom", ex.getMessage());
        assertTrue(map.isEmpty(), "Map must stay empty after exception");
    }

    /**
     * Iterable whose iterator() returns null – should cause NPE.
     */
    @Test
    void findOrAddIteratorNullThrowsNPE() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> iterable = () -> null;
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iterable));
        assertTrue(map.isEmpty());
    }

    /**
     * Iterator whose hasNext() throws IllegalStateException.
     */
    @Test
    void findOrAddIteratorHasNextThrows() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> iterable = () -> new Iterator<>() {

            @Override
            public boolean hasNext() {
                throw new IllegalStateException("hasNext failed");
            }

            @Override
            public String next() {
                return "unused";
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.findOrAdd(iterable));
        assertEquals("hasNext failed", ex.getMessage());
        assertTrue(map.isEmpty());
    }

    /**
     * Iterator whose next() throws IllegalArgumentException after first element.
     */
    @Test
    void findOrAddIteratorNextThrows() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> iterable = () -> new Iterator<>() {

            private int count = 0;

            @Override
            public boolean hasNext() {
                return count < 2;
            }

            @Override
            public String next() {
                if (count++ == 0) {
                    return "first";
                }
                throw new IllegalArgumentException("boom");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iterable));
        assertEquals("boom", ex.getMessage());
        assertTrue(map.isEmpty());
    }

    /**
     * Idempotence with a singleton iterable – second call returns same node.
     */
    @Test
    void findOrAddSingletonIdempotent() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> singleton = Collections.singleton("single");
        KeyMap<String> first = map.findOrAdd(singleton);
        KeyMap<String> second = map.findOrAdd(singleton);
        assertSame(first, second);
        assertTrue(map.containsKey("single"));
    }

    /**
     * Iterator that throws ConcurrentModificationException.
     */
    @Test
    void findOrAddIteratorThrowsConcurrentModificationException() {
        KeyMap<String> map = new KeyMap<>();
        Iterable<String> iterable = () -> new Iterator<>() {

            private int state = 0;

            @Override
            public boolean hasNext() {
                if (state == 0) {
                    state = 1;
                    return true;
                }
                throw new ConcurrentModificationException();
            }

            @Override
            public String next() {
                return "x";
            }
        };
        assertThrows(ConcurrentModificationException.class, () -> map.findOrAdd(iterable));
        assertTrue(map.isEmpty());
    }
}
