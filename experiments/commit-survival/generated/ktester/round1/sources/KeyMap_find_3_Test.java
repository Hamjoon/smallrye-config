package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_3_Test {

    static Stream<Arguments> baseCaseProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), "same instance (root)"), Arguments.of(List.of(""), "null"), Arguments.of(List.of("*"), "any node"));
    }

    @Test
    void findReturnsSelfWhenIteratorIsEmpty() {
        KeyMap<String> root = new KeyMap<>();
        Iterator<String> empty = Collections.emptyIterator();
        // The contract: an empty iterator should return the map itself
        KeyMap<String> result = root.find(empty);
        assertSame(root, result, "find should return the original map when iterator is empty");
    }

    @Test
    void findReturnsNullWhenSegmentIsEmptyString() {
        KeyMap<String> root = new KeyMap<>();
        List<String> seg = new ArrayList<>();
        // empty segment
        seg.add("");
        // second element should never be consulted
        seg.add("anything");
        Iterator<String> it = seg.iterator();
        KeyMap<String> result = root.find(it);
        assertNull(result, "find should return null when a segment is an empty string");
    }

    @Test
    void findTraversesNormalPath() {
        KeyMap<String> root = new KeyMap<>();
        // Build a simple hierarchy: root -> a -> b (with a value)
        root.findOrAdd("a").findOrAdd("b").putRootValue("valueB");
        List<String> path = List.of("a", "b");
        KeyMap<String> result = root.find(path.iterator());
        assertNotNull(result, "Result should not be null for an existing path");
        assertEquals("valueB", result.getRootValue(), "The leaf node should contain the correct value");
    }

    @Test
    void findReturnsNullWhenSegmentNotPresentAndNoWildcard() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("existing").putRootValue("ok");
        // Query a non‑existent segment without any wildcard in the map
        List<String> path = List.of("missing");
        KeyMap<String> result = root.find(path.iterator());
        assertNull(result, "find should return null when the segment does not exist and there is no wildcard");
    }

    @Test
    void findUsesWildcardAnyWhenSegmentMissing() {
        KeyMap<String> root = new KeyMap<>();
        // Create a wildcard node under "parent"
        KeyMap<String> wildcardNode = root.findOrAdd("parent.*");
        wildcardNode.putRootValue("wildcardValue");
        // Register the wildcard node as the 'any' child of "parent"
        // (the star test in the original suite does this via putAny)
        KeyMap<String> parentNode = root.findOrAdd("parent");
        parentNode.putAny(wildcardNode);
        // Now look up "parent.something" – the missing segment should resolve to the wildcard
        List<String> path = List.of("parent", "something");
        KeyMap<String> result = root.find(path.iterator());
        assertNotNull(result, "Result should be the wildcard node");
        assertEquals("wildcardValue", result.getRootValue(), "Wildcard node should provide the expected root value");
    }

    @Test
    void findRecursivelyFollowsWildcardThroughMultipleLevels() {
        KeyMap<String> root = new KeyMap<>();
        // Build: root -> level1 -> * -> leaf (value)
        KeyMap<String> level1 = root.findOrAdd("level1");
        KeyMap<String> wildcard = level1.findOrAdd("*");
        wildcard.putRootValue("deepWildcard");
        // Register the wildcard as the 'any' child of level1
        level1.putAny(wildcard);
        // Path: level1 -> unknown -> unknown2
        List<String> path = List.of("level1", "foo", "bar");
        KeyMap<String> result = root.find(path.iterator());
        assertNotNull(result, "Result should resolve to the deepest wildcard node");
        assertEquals("deepWildcard", result.getRootValue(), "The deepest wildcard node should contain the configured value");
    }

    @Test
    void findReturnsChildForSingleExistingKey() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> child = root.findOrAdd("a");
        Iterator<String> it = List.of("a").iterator();
        KeyMap<String> result = root.find(it);
        assertSame(child, result, "find should return the child map associated with key \"a\"");
    }

    @Test
    void findWildcardResolvesToAnyNode() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> anyNode = new KeyMap<>();
        // registers the wildcard node
        root.putAny(anyNode);
        Iterator<String> it = List.of("*").iterator();
        KeyMap<String> result = root.find(it);
        assertSame(anyNode, result, "Wildcard \"*\" should resolve to the map stored via putAny()");
    }

    @Test
    void findWildcardDelegatesFurther() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> anyNode = new KeyMap<>();
        root.putAny(anyNode);
        // any node contains a child "c"
        anyNode.findOrAdd("c").putRootValue("cValue");
        Iterator<String> it = List.of("*", "c").iterator();
        KeyMap<String> result = root.find(it);
        assertNotNull(result, "Result should be the child of the any node");
        assertEquals("cValue", result.getRootValue(), "The child of the any node should contain the expected root value");
    }

    @Test
    void findFallsBackToAnyWhenKeyMissing() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> anyNode = new KeyMap<>();
        anyNode.putRootValue("fallback");
        root.putAny(anyNode);
        Iterator<String> it = List.of("missingKey").iterator();
        KeyMap<String> result = root.find(it);
        assertSame(anyNode, result, "Missing key should resolve to the any node");
    }

    @Test
    void findReturnsNullWhenNoAnyAndKeyMissing() {
        KeyMap<String> root = new KeyMap<>();
        Iterator<String> it = List.of("absent").iterator();
        KeyMap<String> result = root.find(it);
        assertNull(result, "Without an any node, a missing key should yield null");
    }

    @Test
    void findTraversesMultiLevelDirectPath() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> leaf = root.findOrAdd("a").findOrAdd("b");
        leaf.putRootValue("leafValue");
        Iterator<String> it = List.of("a", "b").iterator();
        KeyMap<String> result = root.find(it);
        assertSame(leaf, result, "Should return the leaf map for the path a→b");
        assertEquals("leafValue", result.getRootValue(), "Leaf should contain the expected value");
    }

    @Test
    void findUsesAnyFallbackAtSecondLevel() {
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> aNode = root.findOrAdd("a");
        KeyMap<String> anyUnderA = new KeyMap<>();
        anyUnderA.putRootValue("fallbackUnderA");
        aNode.putAny(anyUnderA);
        Iterator<String> it = List.of("a", "unknown").iterator();
        KeyMap<String> result = root.find(it);
        assertSame(anyUnderA, result, "Missing second‑level key should resolve to the any node under \"a\"");
    }

    @Test
    void findReturnsNullWhenEmptySegmentAfterFirst() {
        KeyMap<String> root = new KeyMap<>();
        // ensure first segment resolves
        root.findOrAdd("a");
        Iterator<String> it = List.of("a", "").iterator();
        KeyMap<String> result = root.find(it);
        assertNull(result, "An empty segment after the first should cause a null return");
    }

    @Test
    void findReturnsNullWhenLeafHasNoChildren() {
        KeyMap<String> root = new KeyMap<>();
        // leaf with no children and no any
        root.findOrAdd("a");
        Iterator<String> it = List.of("a", "c").iterator();
        KeyMap<String> result = root.find(it);
        assertNull(result, "Requesting a further segment after a leaf without any should return null");
    }

    @Test
    void findThrowsNPEWhenSegmentIsNull() {
        KeyMap<String> root = new KeyMap<>();
        root.findOrAdd("a");
        // List containing a null element
        List<String> list = new ArrayList<>();
        list.add("a");
        list.add(null);
        list.add("b");
        Iterator<String> it = list.iterator();
        assertThrows(NullPointerException.class, () -> root.find(it), "A null segment should cause a NullPointerException");
    }

    @Test
    void findThrowsNPEWhenIteratorArgumentIsNull() {
        KeyMap<String> root = new KeyMap<>();
        // Explicit cast resolves the overload ambiguity
        assertThrows(NullPointerException.class, () -> root.find((Iterator<String>) null), "Passing a null iterator should result in a NullPointerException");
    }

    @Test
    void findPropagatesNoSuchElementExceptionFromIteratorNext() {
        @SuppressWarnings("unchecked")
        Iterator<String> mockIter = mock(Iterator.class);
        when(mockIter.hasNext()).thenReturn(true);
        when(mockIter.next()).thenThrow(new NoSuchElementException("forced"));
        KeyMap<String> root = new KeyMap<>();
        assertThrows(NoSuchElementException.class, () -> root.find(mockIter), "Iterator.next() throwing NoSuchElementException should be propagated");
    }

    @Test
    void findInfiniteIteratorLeadsToStackOverflowError() {
        // An iterator that always reports hasNext() == true and returns a non‑wildcard segment.
        Iterator<String> infiniteIter = new Iterator<>() {

            @Override
            public boolean hasNext() {
                // never exhausted
                return true;
            }

            @Override
            public String next() {
                // any constant segment
                return "a";
            }
        };
        KeyMap<String> root = new KeyMap<>();
        // No children – the recursion will never hit a termination condition.
        assertThrows(StackOverflowError.class, () -> root.find(infiniteIter), "An infinite iterator should eventually cause a StackOverflowError due to unbounded recursion");
    }

    /**
     * Demonstrates a compact parameterised test for the base‑case scenarios.
     */
    @ParameterizedTest(name = "{index} => iterator={0}, expected={1}")
    @MethodSource("baseCaseProvider")
    void findBaseCasesParameterized(List<String> segments, String expectedDescription) {
        KeyMap<String> root = new KeyMap<>();
        // Prepare any node for the wildcard test
        if ("any node".equals(expectedDescription)) {
            root.putAny(new KeyMap<>());
        }
        Iterator<String> it = (segments == null) ? null : segments.iterator();
        // Cast to Iterator<String> to avoid overload ambiguity when it may be null
        Iterator<String> iterator = (Iterator<String>) it;
        switch(expectedDescription) {
            case "same instance (root)":
                assertSame(root, root.find(iterator), "Empty iterator must return the original map");
                break;
            case "null":
                assertNull(root.find(iterator), "Empty segment should yield null");
                break;
            case "any node":
                assertNotNull(root.find(iterator), "Wildcard should resolve to any node");
                break;
            default:
                fail("Unsupported expectation: " + expectedDescription);
        }
    }
}
