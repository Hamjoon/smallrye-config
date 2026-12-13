package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_2_Test {

    /**
     * The map used in all tests.
     */
    private KeyMap<String> rootMap;

    private static class IterableReturningNullIterator implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            // deliberately broken
            return null;
        }
    }

    private static class IterableIteratorHasNextThrows implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                @Override
                public boolean hasNext() {
                    throw new IllegalStateException("hasNext broken");
                }

                @Override
                public String next() {
                    return null;
                }
            };
        }
    }

    private static class IterableIteratorNextThrows implements Iterable<String> {

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return first;
                }

                @Override
                public String next() {
                    first = false;
                    throw new NoSuchElementException("next broken");
                }
            };
        }
    }

    private static class ModifiableIterable implements Iterable<String> {

        private final List<String> backing;

        ModifiableIterable(List<String> backing) {
            this.backing = backing;
        }

        @Override
        public Iterator<String> iterator() {
            // Return iterator *then* modify the list to trigger CME on next()
            Iterator<String> it = backing.iterator();
            backing.add("addedAfterIterator");
            return it;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for every test and populate it with a few entries.
        rootMap = new KeyMap<>();
        // Simple hierarchy: root.foo -> "foo", root.bar -> "bar"
        rootMap.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        rootMap.findOrAdd("root").findOrAdd("bar").putRootValue("bar");
        // Add a wildcard under root: root.* -> "any"
        rootMap.findOrAdd("root").findOrAdd("*").putRootValue("any");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up for this class.
        rootMap = null;
    }

    @Test
    void findExistingPathUsingIterable() {
        List<String> path = List.of("root", "foo");
        KeyMap<String> node = rootMap.find(path);
        assertNotNull(node, "Node for existing path should not be null");
        assertEquals("foo", node.getRootValue(), "Root value should match the value stored via findOrAdd");
    }

    @Test
    void findAnotherExistingPathUsingIterable() {
        List<String> path = List.of("root", "bar");
        KeyMap<String> node = rootMap.find(path);
        assertNotNull(node, "Node for existing path should not be null");
        assertEquals("bar", node.getRootValue(), "Root value should match the value stored via findOrAdd");
    }

    @Test
    void findWildcardPathUsingIterable() {
        // The wildcard entry was added as root.* -> "any"
        List<String> path = List.of("root", "something-else");
        KeyMap<String> node = rootMap.find(path);
        assertNotNull(node, "Wildcard node should be returned for non‑explicit key");
        assertEquals("any", node.getRootValue(), "Wildcard node should contain the wildcard value");
    }

    @Test
    void findNonExistingPathReturnsNull() {
        List<String> path = List.of("root", "nonexistent");
        // Remove the wildcard to ensure the path truly does not exist.
        rootMap = new KeyMap<>();
        rootMap.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        KeyMap<String> node = rootMap.find(path);
        assertNull(node, "find should return null when the path does not exist");
    }

    @Test
    void findEmptyIterableReturnsRoot() {
        // An empty iterable should resolve to the map itself.
        List<String> empty = new ArrayList<>();
        KeyMap<String> node = rootMap.find(empty);
        assertSame(rootMap, node, "Empty iterable should return the map itself");
    }

    @Test
    void findNullIterableThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> rootMap.find((Iterable<String>) null), "Passing a null Iterable should throw NullPointerException");
    }

    @Test
    void findSingleExistingKey() {
        rootMap.findOrAdd("existingKey").putRootValue("value");
        KeyMap<String> node = rootMap.find(List.of("existingKey"));
        assertNotNull(node);
        assertEquals("value", node.getRootValue());
    }

    @Test
    void findSingleMissingKeyReturnsNull() {
        KeyMap<String> node = rootMap.find(List.of("missingKey"));
        assertNull(node);
    }

    @Test
    void findMultiLevelExistingPath() {
        rootMap.findOrAdd("parent").findOrAdd("child").putRootValue("deep");
        KeyMap<String> node = rootMap.find(List.of("parent", "child"));
        assertNotNull(node);
        assertEquals("deep", node.getRootValue());
    }

    @Test
    void findMultiLevelMissingIntermediateReturnsNull() {
        // only the first level exists
        rootMap.findOrAdd("parent");
        KeyMap<String> node = rootMap.find(List.of("parent", "missingChild"));
        assertNull(node);
    }

    @Test
    void findPathLongerThanExistingReturnsNull() {
        rootMap.findOrAdd("parent").findOrAdd("child");
        KeyMap<String> node = rootMap.find(List.of("parent", "child", "grandchild"));
        assertNull(node);
    }

    @Test
    void findIterableContainingNullElementThrowsNullPointerException() {
        Iterable<String> iterable = () -> Arrays.asList("parent", null, "child").iterator();
        assertThrows(NullPointerException.class, () -> rootMap.find(iterable), "A null element inside the iterable should cause NPE");
    }

    @Test
    void findIterableWithEmptyStringKeyReturnsNull() {
        // No entry for empty string is added in the fixture.
        KeyMap<String> node = rootMap.find(List.of(""));
        assertNull(node, "Empty string key should not be found (null expected)");
    }

    @Test
    void findDupDupPath() {
        rootMap.findOrAdd("dup").findOrAdd("dup").putRootValue("second");
        KeyMap<String> node = rootMap.find(List.of("dup", "dup"));
        assertNotNull(node);
        assertEquals("second", node.getRootValue());
    }

    @Test
    void findDupMissingSecondLevelReturnsNull() {
        // only first level
        rootMap.findOrAdd("dup");
        KeyMap<String> node = rootMap.find(List.of("dup", "missing"));
        assertNull(node);
    }

    @Test
    void findWhitespaceKey() {
        rootMap.findOrAdd(" ").putRootValue("space");
        KeyMap<String> node = rootMap.find(List.of(" "));
        assertNotNull(node);
        assertEquals("space", node.getRootValue());
    }

    @Test
    void findValueKeyWithRootValue() {
        rootMap.findOrAdd("valueKey").putRootValue("val");
        KeyMap<String> node = rootMap.find(List.of("valueKey"));
        assertNotNull(node);
        assertEquals("val", node.getRootValue());
    }

    @Test
    void findUnicodeKey() {
        rootMap.findOrAdd("ключ").putRootValue("unicode");
        KeyMap<String> node = rootMap.find(List.of("ключ"));
        assertNotNull(node);
        assertEquals("unicode", node.getRootValue());
    }

    @Test
    void findVeryLongKey() {
        String longKey = "veryLongKey_" + "a".repeat(300);
        rootMap.findOrAdd(longKey).putRootValue("long");
        KeyMap<String> node = rootMap.find(List.of(longKey));
        assertNotNull(node);
        assertEquals("long", node.getRootValue());
    }

    @Test
    void findFirstSecondThirdMissingThirdReturnsNull() {
        rootMap.findOrAdd("first").findOrAdd("second").putRootValue("secondVal");
        KeyMap<String> node = rootMap.find(List.of("first", "second", "third"));
        assertNull(node);
    }

    @Test
    void findIterableWithNullMiddleElementThrowsNPE() {
        Iterable<String> iterable = () -> Arrays.asList("first", null, "third").iterator();
        assertThrows(NullPointerException.class, () -> rootMap.find(iterable), "Null element in the middle of the iterable should cause NPE");
    }

    @Test
    void findIterableWithNullIteratorThrowsNullPointerException() {
        Iterable<String> iterable = new IterableReturningNullIterator();
        assertThrows(NullPointerException.class, () -> rootMap.find(iterable), "Iterable whose iterator() returns null should cause NPE");
    }

    @Test
    void findIterableIteratorHasNextThrowsRuntimeException() {
        Iterable<String> iterable = new IterableIteratorHasNextThrows();
        assertThrows(RuntimeException.class, () -> rootMap.find(iterable), "Exception from iterator.hasNext() should propagate");
    }

    @Test
    void findIterableIteratorNextThrowsRuntimeException() {
        Iterable<String> iterable = new IterableIteratorNextThrows();
        assertThrows(RuntimeException.class, () -> rootMap.find(iterable), "Exception from iterator.next() should propagate");
    }

    @Test
    void findConcurrentModificationIterableThrowsConcurrentModificationException() {
        List<String> list = new ArrayList<>(List.of("root", "foo"));
        Iterable<String> iterable = new ModifiableIterable(list);
        assertThrows(ConcurrentModificationException.class, () -> rootMap.find(iterable), "Concurrent modification after iterator creation should cause CME");
    }

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    void findRawIterableWithNonStringElementsThrowsClassCastException() {
        // Raw iterable containing Integers; the generic type is erased at compile time.
        Iterable raw = Arrays.asList(1, 2, 3);
        assertThrows(ClassCastException.class, () -> rootMap.find(raw), "Raw iterable with non‑String elements should cause ClassCastException");
    }
}
