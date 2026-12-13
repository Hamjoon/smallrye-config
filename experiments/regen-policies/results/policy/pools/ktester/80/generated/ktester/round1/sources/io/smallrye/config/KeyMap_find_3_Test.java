package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_3_Test {

    /**
     * The map used in each test.
     */
    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        root = null;
    }

    @Test
    void find_WithEmptyIterator_ReturnsThis() {
        // given
        Iterator<String> emptyIter = List.<String>of().iterator();
        // when
        KeyMap<String> result = root.find(emptyIter);
        // then
        assertSame(root, result, "When the iterator is empty the method must return the current map instance");
    }

    @Test
    void find_WithEmptySegment_ReturnsNull() {
        // given – a path that contains an empty segment (e.g. "root.", the second segment is "")
        Iterator<String> iter = List.of("root", "").iterator();
        // when
        KeyMap<String> result = root.find(iter);
        // then
        assertNull(result, "An empty segment should cause the method to return null");
    }

    @Test
    void find_WithNonExistingSegment_ReturnsNull() {
        // given – a map that only contains "root.foo"
        root.findOrAdd("root", "foo").putRootValue("value");
        // "bar" does not exist under "root"
        Iterator<String> iter = List.of("root", "bar").iterator();
        // when
        KeyMap<String> result = root.find(iter);
        // then
        assertNull(result, "When a segment cannot be resolved the method must return null");
    }

    @Test
    void find_WithWildcardSegment_UsesAnyChild() {
        // given – create a wildcard child under "root"
        KeyMap<String> anyNode = root.findOrAdd("root", "*");
        anyNode.putRootValue("wildcard");
        // when – look up a concrete key that should match the wildcard
        Iterator<String> iter = List.of("root", "someKey").iterator();
        KeyMap<String> result = root.find(iter);
        // then
        assertNotNull(result, "Wildcard should produce a non‑null node");
        assertEquals("wildcard", result.getRootValue(), "The node returned via wildcard must contain the stored root value");
    }

    @Test
    void find_WithExplicitSegment_FollowsExactPath() {
        // given – a concrete hierarchy root -> level1 -> level2
        root.findOrAdd("root", "level1", "level2").putRootValue("final");
        // when – resolve the exact path
        Iterator<String> iter = List.of("root", "level1", "level2").iterator();
        KeyMap<String> result = root.find(iter);
        // then
        assertNotNull(result, "Exact path should resolve to a node");
        assertEquals("final", result.getRootValue(), "The resolved node must contain the stored root value");
    }

    @Test
    void find_WithMixedWildcardAndExactSegments() {
        // given – root -> a -> * (wildcard) and also a -> b (concrete)
        root.findOrAdd("root", "a", "*").putRootValue("wild");
        root.findOrAdd("root", "a", "b").putRootValue("concrete");
        // when – resolve a concrete segment that exists
        Iterator<String> exactIter = List.of("root", "a", "b").iterator();
        KeyMap<String> exactResult = root.find(exactIter);
        // and – resolve a non‑existent concrete segment that should fall back to the wildcard
        Iterator<String> wildcardIter = List.of("root", "a", "c").iterator();
        KeyMap<String> wildcardResult = root.find(wildcardIter);
        // then
        assertNotNull(exactResult);
        assertEquals("concrete", exactResult.getRootValue());
        assertNotNull(wildcardResult);
        assertEquals("wild", wildcardResult.getRootValue(), "When the exact segment is missing the lookup must continue via the '*' child");
    }

    @Test
    void find_WildcardWithoutAnyNode_ReturnsNull() {
        // No any‑node is set under root.
        Iterator<String> iter = List.of("*").iterator();
        KeyMap<String> result = root.find(iter);
        assertNull(result, "Wildcard with no any‑node should resolve to null");
    }

    @Test
    void find_WildcardWithAnyNode_ReturnsAnyNode() {
        // Create the any‑node under root.
        KeyMap<String> anyNode = root.findOrAdd("*");
        anyNode.putRootValue("anyRoot");
        Iterator<String> iter = List.of("*").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(anyNode, result, "Wildcard should return the any‑node when it exists");
        assertEquals("anyRoot", result.getRootValue());
    }

    @Test
    void find_ExistingChild_ReturnsChildNode() {
        // Create a concrete child "key1".
        KeyMap<String> child = root.findOrAdd("key1");
        child.putRootValue("value1");
        Iterator<String> iter = List.of("key1").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(child, result);
        assertEquals("value1", result.getRootValue());
    }

    @Test
    void find_MissingChildWithAnyNode_ReturnsAnyNode() {
        // Root has an any‑node.
        KeyMap<String> anyNode = root.findOrAdd("*");
        anyNode.putRootValue("fallback");
        Iterator<String> iter = List.of("missingKey").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(anyNode, result);
        assertEquals("fallback", result.getRootValue());
    }

    @Test
    void find_TwoSegmentPath_ExistingBoth() {
        // Build root -> key1 -> sub hierarchy.
        KeyMap<String> sub = root.findOrAdd("key1", "sub");
        sub.putRootValue("subValue");
        Iterator<String> iter = List.of("key1", "sub").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(sub, result);
        assertEquals("subValue", result.getRootValue());
    }

    @Test
    void find_WildcardFirstSegment_ThenConcrete() {
        // root -> * -> sub hierarchy.
        KeyMap<String> sub = root.findOrAdd("*", "sub");
        sub.putRootValue("viaAny");
        Iterator<String> iter = List.of("*", "sub").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(sub, result);
        assertEquals("viaAny", result.getRootValue());
    }

    @Test
    void find_ExistingChildThenWildcardAnyNode() {
        // root -> key1 -> * hierarchy.
        KeyMap<String> anyUnderKey1 = root.findOrAdd("key1", "*");
        anyUnderKey1.putRootValue("anyUnderKey1");
        Iterator<String> iter = List.of("key1", "*").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(anyUnderKey1, result);
        assertEquals("anyUnderKey1", result.getRootValue());
    }

    @Test
    void find_TwoConsecutiveWildcards() {
        // root -> * -> * hierarchy.
        KeyMap<String> deepAny = root.findOrAdd("*", "*");
        deepAny.putRootValue("deepAny");
        Iterator<String> iter = List.of("*", "*").iterator();
        KeyMap<String> result = root.find(iter);
        assertSame(deepAny, result);
        assertEquals("deepAny", result.getRootValue());
    }

    @Test
    void find_WildcardThenMissingSub_ReturnsNull() {
        // root has an any‑node but no child "missingSub".
        // any‑node present
        root.findOrAdd("*");
        Iterator<String> iter = List.of("*", "missingSub").iterator();
        KeyMap<String> result = root.find(iter);
        assertNull(result, "Missing child under any‑node should result in null");
    }

    @Test
    void find_NullSegment_ThrowsNullPointerException() {
        // Iterator contains a null element.
        Iterator<String> iter = List.of("key1", null).iterator();
        assertThrows(NullPointerException.class, () -> root.find(iter), "A null segment must cause a NullPointerException");
    }

    @Test
    void find_WhitespaceSegment_ReturnsNull() {
        // Single whitespace segment – not empty, but no matching child.
        Iterator<String> iter = List.of(" ").iterator();
        KeyMap<String> result = root.find(iter);
        assertNull(result, "Whitespace segment without a matching child should return null");
    }

    @Test
    void find_NullIterator_ThrowsNullPointerException() {
        Iterator<String> nullIter = null;
        assertThrows(NullPointerException.class, () -> root.find(nullIter), "Passing a null iterator must throw NullPointerException");
    }

    @Test
    void find_IteratorThrowsNoSuchElementException() {
        // Custom iterator that reports hasNext() true but next() throws.
        Iterator<String> badIter = new Iterator<>() {

            private boolean first = true;

            @Override
            public boolean hasNext() {
                return first;
            }

            @Override
            public String next() {
                if (first) {
                    first = false;
                    throw new NoSuchElementException("Simulated failure");
                }
                return null;
            }
        };
        assertThrows(NoSuchElementException.class, () -> root.find(badIter), "Iterator that throws NoSuchElementException should propagate the exception");
    }
}
