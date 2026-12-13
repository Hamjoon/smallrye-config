package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_3_Test {

    /**
     * Helper to obtain an iterator from a var‑args list of segments.
     */
    private static Iterator<String> iter(String... segs) {
        return Arrays.asList(segs).iterator();
    }

    @Test
    void findReturnsSelfWhenIteratorIsEmpty() {
        KeyMap<String> root = new KeyMap<>();
        Iterator<String> empty = Collections.emptyIterator();
        KeyMap<String> result = root.find(empty);
        assertSame(root, result, "When the iterator has no elements the method should return the map itself");
    }

    @Test
    void findReturnsNullWhenSegmentIsEmptyString() {
        KeyMap<String> root = new KeyMap<>();
        // The iterator contains a single empty segment
        Iterator<String> it = iter("");
        KeyMap<String> result = root.find(it);
        assertNull(result, "A zero‑length segment must cause the method to return null");
    }

    @Test
    void findTraversesNormalPath() {
        KeyMap<String> root = new KeyMap<>();
        // Build a simple hierarchy: root → a → b (with a root value on b)
        root.findOrAdd("a", "b").putRootValue("found");
        // Look up the path a.b
        KeyMap<String> result = root.find(iter("a", "b"));
        assertNotNull(result, "Result should not be null for an existing path");
        assertEquals("found", result.getRootValue(), "The leaf node must contain the stored root value");
    }

    @Test
    void findReturnsNullWhenPathDoesNotExist() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("existing").putRootValue("value");
        // Attempt to resolve a non‑existent segment
        KeyMap<String> result = root.find(iter("nonexistent"));
        assertNull(result, "A missing segment should cause the method to return null");
    }

    @Test
    void findHandlesWildcardUsingAnyNode() {
        KeyMap<String> map = new KeyMap<>();
        // Create a wildcard node under "map.key.*"
        KeyMap<String> wildcardNode = map.findOrAdd("map", "key", "*");
        wildcardNode.putRootValue("wildcardValue");
        // The wildcard node must also have an 'any' child so that any further segment
        // after the wildcard resolves to the same node.
        // The public API for this is putAny (or putAnyIfAbsent). We add the node to itself.
        wildcardNode.putAny(wildcardNode);
        // Resolve a path that matches the wildcard: map.key.someRandomSegment
        KeyMap<String> result = map.find(iter("map", "key", "anySegment"));
        assertNotNull(result, "Wildcard resolution should return a non‑null node");
        assertEquals("wildcardValue", result.getRootValue(), "The node reached through the wildcard must contain the stored root value");
    }

    @Test
    void findStopsAtWildcardWhenAnyIsNotSet() {
        KeyMap<String> map = new KeyMap<>();
        // Create a wildcard node but do NOT set an 'any' child.
        map.findOrAdd("map", "key", "*").putRootValue("wildcardValue");
        // Resolve a path that goes beyond the wildcard – because 'any' is not set,
        // the traversal should stop and return null.
        KeyMap<String> result = map.find(iter("map", "key", "extra", "segment"));
        assertNull(result, "Without an any‑node, traversal beyond a wildcard must yield null");
    }

    @Test
    void findReturnsAnyWhenMissingKeyAndAnyIsSetAtRoot() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> anyNode = new KeyMap<>();
        anyNode.putRootValue("fallback");
        // set root.any
        root.putAny(anyNode);
        // 'missing' is not present, should fall back to root.any
        KeyMap<String> result = root.find(iter("missing"));
        assertSame(anyNode, result, "When a key is missing and root.any is set, find should return the any node");
        assertEquals("fallback", result.getRootValue());
    }

    @Test
    void findReturnsAnyWhenWildcardSegmentAndAnyIsSet() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> anyNode = new KeyMap<>();
        anyNode.putRootValue("wildcardFallback");
        root.putAny(anyNode);
        // The segment "*" should resolve to root.any
        KeyMap<String> result = root.find(iter("*"));
        assertSame(anyNode, result, "Wildcard segment should return the any node when it is set");
        assertEquals("wildcardFallback", result.getRootValue());
    }

    @Test
    void findReturnsNullWhenWildcardSegmentAndAnyIsNull() {
        KeyMap<String> root = new KeyMap<>();
        // No any node set
        KeyMap<String> result = root.find(iter("*"));
        assertNull(result, "Wildcard segment with no any node must yield null");
    }

    @Test
    void findUsesAnyFallbackOnSecondLevel() {
        KeyMap<String> root = new KeyMap<>();
        // parent node
        KeyMap<String> parent = root.findOrAdd("parent");
        // any node under parent
        KeyMap<String> anyChild = new KeyMap<>();
        anyChild.putRootValue("secondLevelFallback");
        parent.putAny(anyChild);
        // second segment 'unknown' does not exist under parent, should resolve to parent's any
        KeyMap<String> result = root.find(iter("parent", "unknown"));
        assertSame(anyChild, result, "Missing second‑level key should fall back to the parent's any node");
        assertEquals("secondLevelFallback", result.getRootValue());
    }

    @Test
    void findUsesRootAnyFallbackOnThirdLevel() {
        KeyMap<String> root = new KeyMap<>();
        // Build two existing levels
        root.findOrAdd("level1", "level2");
        // Set root.any
        KeyMap<String> rootAny = new KeyMap<>();
        rootAny.putRootValue("rootFallback");
        root.putAny(rootAny);
        // Third segment missing, should resolve to root.any
        KeyMap<String> result = root.find(iter("level1", "level2", "missing"));
        assertSame(rootAny, result, "Missing third‑level key should fall back to root.any");
        assertEquals("rootFallback", result.getRootValue());
    }

    @Test
    void findReturnsNullWhenExtraSegmentAfterLeafWithoutAny() {
        KeyMap<String> root = new KeyMap<>();
        // leaf node a -> b
        root.findOrAdd("a", "b").putRootValue("leaf");
        // extra segment 'c' after leaf, leaf.any is null
        KeyMap<String> result = root.find(iter("a", "b", "c"));
        assertNull(result, "Extra segment after a leaf without any fallback must yield null");
    }

    @Test
    void findReturnsNullWhenSecondSegmentIsEmptyString() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("valid").putRootValue("validRoot");
        // second segment is empty
        KeyMap<String> result = root.find(iter("valid", ""));
        assertNull(result, "Encountering an empty segment after a valid one must return null");
    }

    @Test
    void findThrowsNullPointerExceptionWhenIteratorIsNull() {
        KeyMap<String> root = new KeyMap<>();
        // Cast null to the specific overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> root.find((Iterator<String>) null), "Passing a null iterator should result in NPE");
    }

    @Test
    void findThrowsNullPointerExceptionWhenIteratorReturnsNullSegment() {
        KeyMap<String> root = new KeyMap<>();
        // Create an iterator that returns a single null element
        Iterator<String> it = Collections.singletonList((String) null).iterator();
        assertThrows(NullPointerException.class, () -> root.find(it), "Iterator yielding a null segment should cause NPE when seg.isEmpty() is invoked");
    }

    @Test
    void findPropagatesRuntimeExceptionFromIteratorNext() {
        KeyMap<String> root = new KeyMap<>();
        // Mock an iterator that throws from next()
        @SuppressWarnings("unchecked")
        Iterator<String> mockIter = Mockito.mock(Iterator.class);
        Mockito.when(mockIter.hasNext()).thenReturn(true);
        Mockito.when(mockIter.next()).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> root.find(mockIter));
        assertEquals("boom", ex.getMessage(), "Exception thrown by iterator.next() must propagate unchanged");
    }

    @Test
    void findReturnsChildForSingleExistingKey() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> child = root.findOrAdd("foo");
        child.putRootValue("valueFoo");
        KeyMap<String> result = root.find(iter("foo"));
        assertSame(child, result, "Existing single key should return its child node");
        assertEquals("valueFoo", result.getRootValue());
    }
}
