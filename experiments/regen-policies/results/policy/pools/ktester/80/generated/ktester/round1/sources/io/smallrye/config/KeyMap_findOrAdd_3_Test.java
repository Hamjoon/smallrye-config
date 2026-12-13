package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_3_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test interference
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern consistent
        map = null;
    }

    // Not required for the current test suite but kept for extensibility.
    static Stream<Arguments> emptyIteratorProvider() {
        return Stream.of(Arguments.of(Collections.emptyIterator()));
    }

    @Test
    void findOrAdd_WithSimpleIterator_ShouldCreatePathAndStoreValue() {
        // given
        List<String> path = Arrays.asList("root", "foo");
        Iterator<String> iterator = path.iterator();
        // when
        KeyMap<String> leaf = map.findOrAdd(iterator);
        leaf.putRootValue("bar");
        // then
        assertEquals("bar", map.findRootValue("root.foo"));
    }

    @Test
    void findOrAdd_WithNestedIteratorAndWildcard_ShouldResolveWildcard() {
        // given
        map.findOrAdd(Arrays.asList("root", "foo", "bar", "*")).putRootValue("baz");
        // when & then
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.anything"));
    }

    @Test
    void findOrAdd_WithFullPathIncludingWildcardAndExtraSegment_ShouldReturnDeepValue() {
        // given
        map.findOrAdd(Arrays.asList("root", "foo", "bar", "*", "baz")).putRootValue("anything");
        // when & then
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.foo.bar.x.baz.extra"));
    }

    @Test
    void findOrAdd_WithEmptyIterator_ShouldReturnOriginalMap() {
        // given
        Iterator<String> emptyIter = Collections.emptyIterator();
        // when
        KeyMap<String> result = map.findOrAdd(emptyIter);
        // then
        assertSame(map, result, "Empty iterator should return the same map instance");
    }

    @Test
    void findOrAdd_WithSingleSegmentIterator_ShouldCreateSingleLevelNode() {
        // given
        Iterator<String> iter = Collections.singletonList("single").iterator();
        // when
        map.findOrAdd(iter).putRootValue("value");
        // then
        assertEquals("value", map.findRootValue("single"));
    }

    @Test
    @DisplayName("findOrAdd with empty iterator returns the original instance")
    void findOrAdd_EmptyIterator_ReturnsSelf() {
        Iterator<String> iter = Collections.emptyIterator();
        KeyMap<String> result = map.findOrAdd(iter);
        assertSame(map, result, "Method should return the same map when iterator is empty");
        assertTrue(map.isEmpty(), "Map should remain empty");
    }

    @Test
    @DisplayName("findOrAdd with a single new key creates a child node")
    void findOrAdd_SingleNewKey_CreatesChild() {
        Iterator<String> iter = Collections.singletonList("alpha").iterator();
        KeyMap<String> child = map.findOrAdd(iter);
        child.putRootValue("valueAlpha");
        // The child should be stored under the key "alpha"
        assertTrue(map.containsKey("alpha"), "Parent map must contain the new key");
        assertSame(child, map.get("alpha"), "Returned child must be the same instance stored in the map");
        // Retrieval via public API should yield the same node
        assertSame(child, map.find("alpha"));
        // Verify the stored value is reachable through the public findRootValue API
        assertEquals("valueAlpha", map.findRootValue("alpha"));
    }

    @Test
    @DisplayName("findOrAdd with an existing key returns the previously created node")
    void findOrAdd_ExistingKey_ReturnsExistingNode() {
        // Pre‑populate the map with a child under "beta"
        KeyMap<String> preExisting = map.findOrAdd(Collections.singletonList("beta").iterator());
        preExisting.putRootValue("preValue");
        // New iterator pointing to the same key
        Iterator<String> iter = Collections.singletonList("beta").iterator();
        KeyMap<String> result = map.findOrAdd(iter);
        assertSame(preExisting, result, "Method should return the existing child node");
        assertEquals("preValue", map.findRootValue("beta"));
        // Ensure no additional entries were added
        assertEquals(1, map.size(), "Map size should remain unchanged");
    }

    @Test
    @DisplayName("findOrAdd with a multi‑level path creates the full hierarchy")
    void findOrAdd_MultiLevelNewKeys_CreatesHierarchy() {
        Iterator<String> iter = Arrays.asList("x", "y", "z").iterator();
        KeyMap<String> leaf = map.findOrAdd(iter);
        leaf.putRootValue("deep");
        // Verify each intermediate node exists
        assertNotNull(map.find("x"), "Node 'x' should exist");
        assertNotNull(map.find("x.y"), "Node 'x.y' should exist");
        assertSame(leaf, map.find("x.y.z"), "Leaf node should be reachable via full path");
        assertEquals("deep", map.findRootValue("x.y.z"));
    }

    @Test
    @DisplayName("findOrAdd re‑uses existing nodes and creates only missing leaf")
    void findOrAdd_MixedExistingAndNewKeys_ReuseAndCreate() {
        // Create existing branch p → q
        map.findOrAdd(Arrays.asList("p", "q").iterator()).putRootValue("pqValue");
        // Now request p → q → r (r does not exist yet)
        Iterator<String> iter = Arrays.asList("p", "q", "r").iterator();
        KeyMap<String> leafR = map.findOrAdd(iter);
        leafR.putRootValue("prValue");
        // Verify reuse
        assertSame(map.find("p"), map.find("p.q"), "Node 'p' should be the same instance used for 'p.q'");
        // Verify new leaf
        assertEquals("prValue", map.findRootValue("p.q.r"));
        // Ensure the original value under p.q is still present
        assertEquals("pqValue", map.findRootValue("p.q"));
    }

    @Test
    @DisplayName("findOrAdd fully consumes the supplied iterator")
    void findOrAdd_ConsumesIteratorFully() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Iterator<String> iter = list.iterator();
        map.findOrAdd(iter);
        assertFalse(iter.hasNext(), "Iterator must be exhausted after findOrAdd");
    }

    @Test
    @DisplayName("findOrAdd with a null key segment throws NullPointerException")
    void findOrAdd_NullKeySegment_ThrowsNPE() {
        // Explicitly specify the generic type to avoid raw type inference issues
        Iterator<String> iter = Collections.<String>singletonList(null).iterator();
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iter), "Passing a null segment should result in NullPointerException");
    }

    @Test
    @DisplayName("findOrAdd with a null iterator throws NullPointerException")
    void findOrAdd_NullIterator_ThrowsNPE() {
        Iterator<String> iter = null;
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iter), "Passing a null iterator should result in NullPointerException");
    }
}
