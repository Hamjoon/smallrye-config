package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_3_Test {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private KeyMap<String> root;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean KeyMap instance.
        root = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the map will be garbage‑collected.
        root = null;
    }

    static Stream<Arguments> singleSegmentProvider() {
        return Stream.of(Arguments.of("existing", true), Arguments.of("newKey", false));
    }

    @Test
    void findOrAdd_emptyIterator_returnsSelf() {
        // Given an empty iterator
        Iterator<String> emptyIter = Collections.emptyIterator();
        // When findOrAdd is invoked
        KeyMap<String> result = root.findOrAdd(emptyIter);
        // Then the same instance is returned and no children are created
        assertSame(root, result, "Empty iterator should return the original map instance");
        assertTrue(root.isEmpty(), "Root map should remain empty");
    }

    @Test
    void findOrAdd_singleSegment_createsChild() {
        // Given an iterator with a single segment
        List<String> path = List.of("root");
        Iterator<String> iter = path.iterator();
        // When findOrAdd is invoked
        KeyMap<String> child = root.findOrAdd(iter);
        // Then a new child map is created and linked under the key "root"
        assertNotNull(child, "Child map must not be null");
        assertNotSame(root, child, "Child must be a different instance from root");
        assertEquals("root", child.keySet().iterator().next(), "The key of the child should be 'root'");
        // The child should be reachable via root.get("root")
        assertSame(child, root.get("root"), "Root should contain the newly created child under key 'root'");
    }

    @Test
    void findOrAdd_multipleSegments_createsNestedStructure() {
        // Given an iterator with three segments
        List<String> path = List.of("root", "foo", "bar");
        Iterator<String> iter = path.iterator();
        // When findOrAdd is invoked
        KeyMap<String> leaf = root.findOrAdd(iter);
        // Then a three‑level hierarchy is built
        assertNotNull(leaf, "Leaf node must not be null");
        assertSame(root, root, "Root remains unchanged");
        // Verify each level exists
        KeyMap<String> level1 = root.get("root");
        assertNotNull(level1, "Level 1 (root) should exist");
        KeyMap<String> level2 = level1.get("foo");
        assertNotNull(level2, "Level 2 (foo) should exist");
        KeyMap<String> level3 = level2.get("bar");
        assertNotNull(level3, "Level 3 (bar) should exist");
        // The leaf returned by findOrAdd should be the deepest map (level3)
        assertSame(level3, leaf, "Returned leaf should be the deepest map in the hierarchy");
    }

    @Test
    void findOrAdd_reuseExistingPath_returnsSameInstance() {
        // Given a path that has already been added
        List<String> firstPath = List.of("root", "foo");
        root.findOrAdd(firstPath.iterator()).putRootValue("value1");
        // When we call findOrAdd with the same path again
        KeyMap<String> secondCall = root.findOrAdd(firstPath.iterator());
        // Then the same map instance should be returned (no new nodes)
        KeyMap<String> existing = root.get("root").get("foo");
        assertSame(existing, secondCall, "Repeated findOrAdd on the same path must return the same map instance");
        assertEquals("value1", secondCall.getRootValue(), "Root value should be preserved across calls");
    }

    @Test
    void findOrAdd_iteratorWithStarWildcard_behavesLikeOtherPaths() {
        // Given a path containing the wildcard '*'
        List<String> path = List.of("root", "foo", "*", "baz");
        Iterator<String> iter = path.iterator();
        // When findOrAdd is invoked
        KeyMap<String> leaf = root.findOrAdd(iter);
        leaf.putRootValue("wildcardValue");
        // Then the value can be retrieved via a concrete key that matches the wildcard
        assertEquals("wildcardValue", root.findRootValue("root.foo.anything.baz"));
        // And also via the exact wildcard path
        assertEquals("wildcardValue", root.findRootValue("root.foo.*.baz"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_singleSegment_existingChild_returnsExisting() {
        // pre‑populate a child with key "existing"
        KeyMap<String> existing = root.findOrAdd(Collections.singletonList("existing").iterator());
        existing.putRootValue("value");
        // invoke findOrAdd with the same segment
        KeyMap<String> result = root.findOrAdd(Collections.singletonList("existing").iterator());
        assertSame(existing, result, "Should return the already‑existing child");
        assertEquals("value", result.getRootValue(), "Root value must be preserved");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_singleSegment_newChild_createsAndReturns() {
        Iterator<String> iter = Collections.singletonList("newKey").iterator();
        KeyMap<String> child = root.findOrAdd(iter);
        assertNotNull(child, "Child map must not be null");
        assertNotSame(root, child, "Child must be a different instance from root");
        assertEquals("newKey", child.keySet().iterator().next(), "The key of the child should be 'newKey'");
        assertSame(child, root.get("newKey"), "Root should contain the newly created child under key 'newKey'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_multipleSegments_createHierarchy() {
        List<String> path = List.of("level1", "level2", "level3");
        KeyMap<String> leaf = root.findOrAdd(path.iterator());
        // verify hierarchy
        KeyMap<String> l1 = root.get("level1");
        KeyMap<String> l2 = l1.get("level2");
        KeyMap<String> l3 = l2.get("level3");
        assertAll(() -> assertNotNull(l1, "Level 1 should exist"), () -> assertNotNull(l2, "Level 2 should exist"), () -> assertNotNull(l3, "Level 3 should exist"), () -> assertSame(l3, leaf, "Returned leaf must be the deepest node"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_multipleSegments_partiallyExisting_createsMissing() {
        // create the first segment beforehand
        root.findOrAdd(Collections.singletonList("existing").iterator());
        // now add a second segment under the existing one
        List<String> path = List.of("existing", "newChild");
        KeyMap<String> child = root.findOrAdd(path.iterator());
        KeyMap<String> existing = root.get("existing");
        assertNotNull(existing, "Existing node must be present");
        assertSame(child, existing.get("newChild"), "New child should be created under the existing node");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_iteratorWithNullElement_throwsNPE() {
        Iterator<String> iter = Collections.singletonList((String) null).iterator();
        assertThrows(NullPointerException.class, () -> root.findOrAdd(iter), "Passing a null segment should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_fullExistingHierarchy_returnsExistingLeaf() {
        // pre‑populate the full hierarchy
        List<String> path = List.of("level1", "level2", "level3");
        KeyMap<String> preLeaf = root.findOrAdd(path.iterator());
        int sizeBefore = root.size();
        // invoke again with the same iterator
        KeyMap<String> result = root.findOrAdd(path.iterator());
        assertSame(preLeaf, result, "Should return the already existing leaf");
        assertEquals(sizeBefore, root.size(), "No new nodes should be created for an existing path");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_onNonRootMap_createsChildUnderThatMap() {
        // obtain a non‑root map
        KeyMap<String> parent = root.findOrAdd(Collections.singletonList("parent").iterator());
        // now add a child under the non‑root map
        KeyMap<String> sub = parent.findOrAdd(Collections.singletonList("sub").iterator());
        assertNotNull(sub, "Sub child must be created");
        assertSame(sub, parent.get("sub"), "Sub child should be reachable from its parent");
        // ensure root does not directly contain "sub"
        assertNull(root.get("sub"), "Root should not contain the sub key directly");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_emptyStringSegment_createsChildWithEmptyKey() {
        Iterator<String> iter = Collections.singletonList("").iterator();
        KeyMap<String> child = root.findOrAdd(iter);
        assertNotNull(child, "Child for empty string must be created");
        assertTrue(root.containsKey(""), "Root must contain the empty string key");
        assertSame(child, root.get(""), "Returned child must be stored under empty key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_whitespaceSegment_createsChildWithExactKey() {
        String ws = "   ";
        Iterator<String> iter = Collections.singletonList(ws).iterator();
        KeyMap<String> child = root.findOrAdd(iter);
        assertNotNull(child, "Child for whitespace key must be created");
        assertTrue(root.containsKey(ws), "Root must contain the whitespace key");
        assertSame(child, root.get(ws), "Returned child must be stored under the whitespace key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_veryLongSegment_createsChild() {
        char[] chars = new char[1024];
        Arrays.fill(chars, 'x');
        String longKey = new String(chars);
        Iterator<String> iter = Collections.singletonList(longKey).iterator();
        KeyMap<String> child = root.findOrAdd(iter);
        assertNotNull(child, "Child for long key must be created");
        assertTrue(root.containsKey(longKey), "Root must contain the long key");
        assertSame(child, root.get(longKey), "Returned child must be stored under the long key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_deepHierarchy_createsChainOf100Nodes() {
        List<String> keys = IntStream.range(0, 100).mapToObj(i -> "k" + i).collect(Collectors.toList());
        KeyMap<String> leaf = root.findOrAdd(keys.iterator());
        // walk down the chain and verify each level exists
        KeyMap<String> current = root;
        for (int i = 0; i < 100; i++) {
            String key = "k" + i;
            current = current.get(key);
            assertNotNull(current, "Node for key '" + key + "' should exist");
        }
        assertSame(leaf, current, "Returned leaf must be the deepest node (k99)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_iteratorWithNullAfterValid_throwsNPE() {
        Iterator<String> iter = Arrays.asList("valid", null).iterator();
        // first segment should be processed, second should cause NPE
        assertThrows(NullPointerException.class, () -> root.findOrAdd(iter), "Null segment after a valid one should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_repeatedCallWithSameIterator_isIdempotent() {
        Iterator<String> iter1 = Collections.singletonList("repeat").iterator();
        KeyMap<String> first = root.findOrAdd(iter1);
        // need a fresh iterator for the second call because the first is exhausted
        Iterator<String> iter2 = Collections.singletonList("repeat").iterator();
        KeyMap<String> second = root.findOrAdd(iter2);
        assertSame(first, second, "Second call should return the same existing child");
        assertEquals(1, root.size(), "Root should contain only one entry after repeated calls");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_nullIterator_throwsNPE() {
        Iterator<String> nullIter = null;
        assertThrows(NullPointerException.class, () -> root.findOrAdd(nullIter), "Passing a null iterator should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void findOrAdd_iteratorThrowsOnHasNext_propagatesException() {
        Iterator<String> badIter = new Iterator<>() {

            @Override
            public boolean hasNext() {
                throw new IllegalStateException("forced");
            }

            @Override
            public String next() {
                return "unused";
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> root.findOrAdd(badIter), "Exception from iterator.hasNext() should propagate");
        assertEquals("forced", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => key=''{0}''")
    @MethodSource("singleSegmentProvider")
    void findOrAdd_singleSegment_parameterized(String key, boolean alreadyExists) {
        // arrange: optionally pre‑populate the key
        if (alreadyExists) {
            root.findOrAdd(Collections.singletonList(key).iterator()).putRootValue("pre");
        }
        // act
        KeyMap<String> result = root.findOrAdd(Collections.singletonList(key).iterator());
        // assert
        assertNotNull(result, "Result must not be null");
        assertTrue(root.containsKey(key), "Root must contain the key after operation");
        assertSame(result, root.get(key), "Returned map should be stored under the key");
        if (alreadyExists) {
            assertEquals("pre", result.getRootValue(), "Existing root value must be preserved");
        }
    }
}