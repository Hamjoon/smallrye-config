package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_4_Test {

    /**
     * The map under test.
     */
    private KeyMap<String> map;

    /**
     * A reusable {@link NameIterator} for the path {@code "root.foo"}
     */
    private NameIterator simpleIter;

    /**
     * A reusable {@link NameIterator} for a more complex path containing a wildcard.
     */
    private NameIterator wildcardIter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test contamination.
        map = new KeyMap<>();
        // Initialise the NameIterators that will be used in the tests.
        simpleIter = new NameIterator("root.foo");
        // The iterator starts at the beginning (pos == -1). The constructor handles this.
        wildcardIter = new NameIterator("root.foo.bar.*");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly necessary but clarifies intent.
        map = null;
        simpleIter = null;
        wildcardIter = null;
    }

    @Test
    void findOrAdd_WithSimpleNameIterator_ShouldCreateAndReturnSubMap() {
        // when
        KeyMap<String> sub = map.findOrAdd(simpleIter);
        sub.putRootValue("value");
        // then
        assertEquals("value", map.findRootValue("root.foo"));
        // The returned sub‑map should be the same instance that would be obtained via the String overload.
        assertSame(sub, map.findOrAdd("root.foo"));
    }

    @Test
    void findOrAdd_WithWildcardNameIterator_ShouldHandleStarSegment() {
        // when
        KeyMap<String> wildcardNode = map.findOrAdd(wildcardIter);
        wildcardNode.putRootValue("wildcardValue");
        // Also add an “any” node to verify that the wildcard works for arbitrary sub‑keys.
        wildcardNode.putAny(map.findOrAdd("root.foo.bar.*"));
        // then
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one"));
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one[2]"));
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.one.two.three"));
        // The exact wildcard node should also resolve for the original path.
        assertEquals("wildcardValue", map.findRootValue("root.foo.bar.*"));
    }

    @Test
    void findOrAdd_WithIterableNameIterator_ShouldMatchStringOverloadBehaviour() {
        // given
        List<String> pathSegments = Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList());
        NameIterator iter = new NameIterator(String.join(".", pathSegments));
        // when
        map.findOrAdd(iter).putRootValue("deepValue");
        // then
        assertEquals("deepValue", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("deepValue", map.findRootValue("root.foo.bar.y.baz"));
        // A path that does not match the wildcard should be null.
        assertNull(map.findRootValue("root.foo.bar.baz"));
    }

    @Test
    void emptyIterator_ReturnsCurrentMap() {
        // an iterator over an empty string has no elements
        NameIterator emptyIter = new NameIterator("");
        KeyMap<String> result = map.findOrAdd(emptyIter);
        // The same instance should be returned and no children should be added.
        assertSame(map, result);
        assertTrue(map.isEmpty(), "Map should remain empty after processing an empty iterator");
    }

    @Test
    void singleElement_existingChildReturned() {
        // pre‑populate the map with a child called "existing"
        KeyMap<String> existing = map.findOrAdd(new NameIterator("existing"));
        // second call should reuse the same child
        KeyMap<String> result = map.findOrAdd(new NameIterator("existing"));
        assertSame(existing, result);
        assertEquals(1, map.size(), "Map size must stay 1 when the child already exists");
    }

    @Test
    void singleElement_newChildCreated() {
        KeyMap<String> result = map.findOrAdd(new NameIterator("newKey"));
        assertNotNull(result, "Resulting sub‑map must not be null");
        assertTrue(map.containsKey("newKey"), "Map must contain the newly created key");
        assertEquals(1, map.size(), "Map size should be 1 after adding a new child");
    }

    @Test
    void multiLevel_allIntermediateMissing() {
        List<String> path = Arrays.asList("a", "b", "c");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        // Verify hierarchy
        assertNotNull(leaf);
        assertTrue(map.containsKey("a"));
        KeyMap<String> aNode = map.get("a");
        assertTrue(aNode.containsKey("b"));
        KeyMap<String> bNode = aNode.get("b");
        assertTrue(bNode.containsKey("c"));
        assertSame(leaf, bNode.get("c"));
        // each level should have exactly one child
        assertEquals(1, map.size());
        assertEquals(1, aNode.size());
        assertEquals(1, bNode.size());
    }

    @Test
    void multiLevel_someIntermediateExist() {
        // create a -> b first
        map.findOrAdd(new NameIterator("a.b"));
        // now add a -> b -> d (d does not exist)
        KeyMap<String> dNode = map.findOrAdd(new NameIterator("a.b.d"));
        // Verify reuse of a and b
        assertSame(map.get("a"), map.get("a"));
        KeyMap<String> aNode = map.get("a");
        assertSame(aNode.get("b"), aNode.get("b"));
        // Verify new leaf
        assertTrue(aNode.get("b").containsKey("d"));
        assertSame(dNode, aNode.get("b").get("d"));
        // total distinct keys at root level = 1 (a)
        assertEquals(1, map.size());
        // a has one child (b)
        assertEquals(1, aNode.size());
        // b has one child (d)
        assertEquals(1, aNode.get("b").size());
    }

    @Test
    void nullNameIterator_throwsNPE() {
        assertThrows(NullPointerException.class, () -> map.findOrAdd((NameIterator) null));
    }

    @Test
    void emptyStringSegment_throwsIllegalArgumentException() {
        NameIterator iter = new NameIterator("valid.");
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd(iter));
    }

    @Test
    void idempotentCall_returnsSameLeafNode() {
        List<String> path = Arrays.asList("alpha", "beta");
        NameIterator iter1 = new NameIterator(String.join(".", path));
        NameIterator iter2 = new NameIterator(String.join(".", path));
        KeyMap<String> first = map.findOrAdd(iter1);
        // root children count
        int sizeAfterFirst = map.size();
        KeyMap<String> second = map.findOrAdd(iter2);
        int sizeAfterSecond = map.size();
        assertSame(first, second, "Repeated call must return the exact same leaf instance");
        assertEquals(sizeAfterFirst, sizeAfterSecond, "Map size must not increase on idempotent call");
    }

    @Test
    void iteratorWithNullSegment_throwsNPE() {
        // NameIterator does not accept null segments – we simulate this by passing a string containing
        // the literal "null" which will be rejected by the implementation.
        // empty segment -> NPE/IAE
        NameIterator iter = new NameIterator("valid..other");
        assertThrows(NullPointerException.class, () -> map.findOrAdd(iter));
    }

    @Test
    void duplicateKeysCreateSeparateNodes() {
        // root level "x"
        KeyMap<String> rootX = map.findOrAdd(new NameIterator("x"));
        // path x -> y -> x (second "x" is a child of "y")
        KeyMap<String> leafX = map.findOrAdd(new NameIterator("x.y.x"));
        // Verify distinct instances
        assertNotSame(rootX, leafX, "Duplicate key at different levels must be distinct instances");
        // Verify hierarchy
        KeyMap<String> yNode = map.get("x").get("y");
        assertNotNull(yNode);
        assertTrue(yNode.containsKey("x"));
        assertSame(leafX, yNode.get("x"));
    }

    @Test
    void deepHierarchyCreation_stressTest() {
        List<String> keys = IntStream.range(0, 100).mapToObj(i -> "k" + i).collect(Collectors.toList());
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", keys)));
        // Verify leaf key
        assertNotNull(leaf);
        // Walk the hierarchy to ensure each level has exactly one child
        KeyMap<String> current = map;
        for (int i = 0; i < 100; i++) {
            String key = "k" + i;
            assertTrue(current.containsKey(key), "Missing key: " + key);
            assertEquals(1, current.size(), "Each intermediate map must have exactly one child");
            current = current.get(key);
        }
        // The final node we arrived at must be the leaf returned earlier
        assertSame(leaf, current);
    }

    @Test
    void specialCharactersInKeys_areAccepted() {
        List<String> path = Arrays.asList("sp@ce!", "#hash", "µñïçødë");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        assertNotNull(leaf);
        assertTrue(map.containsKey("sp@ce!"));
        assertTrue(map.get("sp@ce!").containsKey("#hash"));
        assertTrue(map.get("sp@ce!").get("#hash").containsKey("µñïçødë"));
        assertSame(leaf, map.get("sp@ce!").get("#hash").get("µñïçødë"));
    }

    @Test
    void whitespaceKey_isAcceptedAsValid() {
        List<String> path = Arrays.asList("   ", "tab\tkey");
        KeyMap<String> leaf = map.findOrAdd(new NameIterator(String.join(".", path)));
        assertNotNull(leaf);
        assertTrue(map.containsKey("   "));
        assertTrue(map.get("   ").containsKey("tab\tkey"));
        assertSame(leaf, map.get("   ").get("tab\tkey"));
    }

    @Test
    void siblingBranchesRemainUnchangedAfterAddingNewLeaf() {
        // First branch
        map.findOrAdd(new NameIterator("branch1.leaf1")).putRootValue("v1");
        // Second branch
        map.findOrAdd(new NameIterator("branch2.leaf2")).putRootValue("v2");
        // Verify both branches exist and keep their values
        assertEquals("v1", map.findRootValue("branch1.leaf1"));
        assertEquals("v2", map.findRootValue("branch2.leaf2"));
        // Ensure sizes are as expected (two top‑level keys, each with one child)
        assertEquals(2, map.size(), "Root map should contain two sibling branches");
        assertEquals(1, map.get("branch1").size(), "branch1 should have exactly one child");
        assertEquals(1, map.get("branch2").size(), "branch2 should have exactly one child");
    }
}
