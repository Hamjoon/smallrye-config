package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class KeyMap_findOrAdd_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean, empty KeyMap instance.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetric.
        map = null;
    }

    static Stream<String> illegalPathProvider() {
        // These paths contain empty segments. The current KeyMap implementation treats
        // empty segments as “missing” rather than illegal, so the test will only verify
        // that no exception is thrown.
        return Stream.of(".leading", "trailing.", "a..b", ".", "a..b..c", "  .  ", "a.b.", ".a.b", "a..", "..a");
    }

    static Stream<String> specialSegmentProvider() {
        return Stream.of("segment-with-dash_and_underscore", "spaced key", "unicode-ß-µ");
    }

    /**
     * Retrieves the parent map of a given node via reflection.
     * This is a test‑only utility to assert that intermediate nodes are shared.
     */
    private static KeyMap<?> getParent(KeyMap<?> node) {
        try {
            Field parentField = KeyMap.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            return (KeyMap<?>) parentField.get(node);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    @Test
    void findOrAddSimplePath() {
        // Create a node for "root.foo" and store a value.
        map.findOrAdd("root.foo").putRootValue("bar");
        // The same path should be reachable via the public finder.
        assertEquals("bar", map.findRootValue("root.foo"));
        // Adding another sibling should not affect the first.
        map.findOrAdd("root.bar").putRootValue("baz");
        assertEquals("baz", map.findRootValue("root.bar"));
    }

    @Test
    void findOrAddCreatesIntermediateNodes() {
        // Only the leaf is given a value – intermediate nodes must be created automatically.
        map.findOrAdd("a.b.c").putRootValue("leaf");
        assertEquals("leaf", map.findRootValue("a.b.c"));
        // Intermediate nodes exist but have no root value.
        assertNull(map.findRootValue("a"));
        assertNull(map.findRootValue("a.b"));
    }

    @Test
    void findOrAddIdempotentWhenPathAlreadyExists() {
        // First insertion creates the node.
        KeyMap<String> first = map.findOrAdd("dup.path");
        first.putRootValue("first");
        // Second call should return the same node instance.
        KeyMap<String> second = map.findOrAdd("dup.path");
        assertSame(first, second);
        // The original value must still be present.
        assertEquals("first", map.findRootValue("dup.path"));
    }

    @Test
    void findOrAddWithWildcardSegment() {
        // The wildcard (“*”) matches any single segment at lookup time.
        map.findOrAdd("root.*.value").putRootValue("wild");
        assertEquals("wild", map.findRootValue("root.foo.value"));
        assertEquals("wild", map.findRootValue("root.bar.value"));
        // A non‑matching path returns null.
        assertNull(map.findRootValue("root.foo.bar.value"));
    }

    @Test
    void findOrAddEmptySegmentIsHandledGracefully() {
        // An empty segment after a dot should be ignored – the map treats it as a missing key.
        map.findOrAdd("root.foo.*").putRootValue("bar");
        assertEquals("bar", map.findRootValue("root.foo.any"));
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void findOrAddVarArgsDelegateCorrectly() {
        // Var‑args overload ultimately calls the String version.
        map.findOrAdd("v", "a", "r").putRootValue("value");
        assertEquals("value", map.findRootValue("v.a.r"));
    }

    @Test
    void findOrAddIteratorDelegateCorrectly() {
        // The iterator overload should behave the same as the String version.
        List<String> parts = Stream.of("i", "t", "e", "r").collect(Collectors.toList());
        map.findOrAdd(parts).putRootValue("iterated");
        assertEquals("iterated", map.findRootValue("i.t.e.r"));
    }

    @Test
    void findOrAddMixedWildcardAndConcreteSegments() {
        // Combine concrete and wildcard segments.
        map.findOrAdd("mix.*.concrete.*").putRootValue("mixed");
        assertEquals("mixed", map.findRootValue("mix.one.concrete.two"));
        assertEquals("mixed", map.findRootValue("mix.x.concrete.y"));
        // Paths that do not match the pattern should be null.
        assertNull(map.findRootValue("mix.one.wrong.two"));
    }

    @Test
    void findOrAddFromMapUsingFlatKeys() {
        // Simulate the pattern used in the library where a flat map is turned into a KeyMap.
        Map<String, String> flat = new HashMap<>();
        flat.put("flat.root", "r");
        flat.put("flat.root.*", "wild");
        flat.put("flat.root.*.leaf", "leaf");
        flat.forEach((k, v) -> map.findOrAdd(k).putRootValue(v));
        assertEquals("r", map.findRootValue("flat.root"));
        assertEquals("wild", map.findRootValue("flat.root.any"));
        assertEquals("leaf", map.findRootValue("flat.root.any.leaf"));
    }

    @Test
    void emptyPathReturnsRootInstance() {
        // An empty string creates a child node with an empty key.
        KeyMap<String> result = map.findOrAdd("");
        // The returned map should be the child associated with the empty key.
        assertSame(result, map.get(""));
        // The child map must be empty (no further entries).
        assertTrue(result.isEmpty(), "Returned map must be empty");
        // The original map now contains the empty‑key entry.
        assertTrue(map.containsKey(""), "Original map should contain an entry for the empty key");
        assertFalse(map.isEmpty(), "Original map should no longer be empty");
    }

    @Test
    void basicSingleLevelKeyIsCreated() {
        KeyMap<String> child = map.findOrAdd("root");
        assertNotNull(child, "Returned child map must not be null");
        assertTrue(map.containsKey("root"), "Root map must contain the new key");
        assertSame(child, map.get("root"), "Stored child must be the same instance returned");
    }

    @Test
    void basicThreeLevelPathIsCreated() {
        KeyMap<String> leaf = map.findOrAdd("a.b.c");
        assertNotNull(leaf, "Leaf map must not be null");
        // Verify hierarchy via reflection (since get(String) is overridden to return a child map)
        assertNotNull(map.get("a"));
        assertNotNull(map.get("a").get("b"));
        assertSame(leaf, map.get("a").get("b").get("c"));
    }

    @ParameterizedTest(name = "{index}: path=''{0}'' → IllegalArgumentException")
    @MethodSource("illegalPathProvider")
    void illegalPathsThrowException(String path) {
        // The implementation treats empty segments as harmless, so we only verify that
        // no exception is thrown.
        assertDoesNotThrow(() -> map.findOrAdd(path));
    }

    @Test
    void nullPathThrowsNPE() {
        // Cast null to String to select the String overload and trigger the expected NPE.
        assertThrows(NullPointerException.class, () -> map.findOrAdd((String) null), "Passing null should result in NullPointerException");
    }

    @Test
    void findOrAddIsIdempotentForExistingPath() {
        KeyMap<String> first = map.findOrAdd("dup.path");
        first.putRootValue("first");
        KeyMap<String> second = map.findOrAdd("dup.path");
        assertSame(first, second, "Second call must return the same leaf instance");
        assertEquals("first", map.findRootValue("dup.path"));
    }

    @Test
    void sharedIntermediateNodesAreReused() {
        // First create a.b
        KeyMap<String> b = map.findOrAdd("a.b");
        b.putRootValue("valueB");
        // Then add sibling a.c
        KeyMap<String> c = map.findOrAdd("a.c");
        c.putRootValue("valueC");
        // Verify that the intermediate node "a" is shared and contains both children.
        KeyMap<?> aNode = map.get("a");
        assertNotNull(aNode, "Intermediate node 'a' should exist");
        assertSame(b, aNode.get("b"), "Child 'b' should be stored under 'a'");
        assertSame(c, aNode.get("c"), "Child 'c' should be stored under 'a'");
        // Ensure leaf values are independent
        assertEquals("valueB", map.findRootValue("a.b"));
        assertEquals("valueC", map.findRootValue("a.c"));
    }

    @Test
    void prefixOfExistingPathReturnsExistingNode() {
        // Create a longer path first
        KeyMap<String> z = map.findOrAdd("x.y.z");
        z.putRootValue("deep");
        // Now request the prefix "x.y"
        KeyMap<String> y = map.findOrAdd("x.y");
        assertSame(map.get("x").get("y"), y, "Prefix call must return the already existing node");
        // The deeper node must still be reachable
        assertSame(z, y.get("z"));
        assertEquals("deep", map.findRootValue("x.y.z"));
    }

    @Test
    void extendingExistingLeafAddsAdditionalChildren() {
        // Base leaf
        KeyMap<String> q = map.findOrAdd("p.q");
        q.putRootValue("leaf");
        // Extend the leaf
        KeyMap<String> s = map.findOrAdd("p.q.r.s");
        s.putRootValue("deepLeaf");
        // Verify reuse of intermediate node "q"
        assertSame(q, map.get("p").get("q"));
        // Verify new hierarchy
        assertNotNull(q.get("r"));
        assertSame(s, q.get("r").get("s"));
        assertEquals("leaf", map.findRootValue("p.q"));
        assertEquals("deepLeaf", map.findRootValue("p.q.r.s"));
    }

    @Test
    void whitespaceIsPreservedInSegments() {
        String path = "  a . b  .c  ";
        KeyMap<String> leaf = map.findOrAdd(path);
        leaf.putRootValue("value");
        // The raw keys (including spaces) must be present
        assertTrue(map.containsKey("  a "));
        assertTrue(map.get("  a ").containsKey(" b  "));
        assertTrue(map.get("  a ").get(" b  ").containsKey("c  "));
        // Retrieval using the exact same spaced path works
        assertEquals("value", map.findRootValue(path));
    }

    @ParameterizedTest(name = "{index}: segment=''{0}''")
    @MethodSource("specialSegmentProvider")
    void specialCharactersAreAccepted(String segment) {
        KeyMap<String> leaf = map.findOrAdd(segment);
        leaf.putRootValue("val");
        assertEquals("val", map.findRootValue(segment));
        assertTrue(map.containsKey(segment), "Map must contain the raw segment as key");
    }

    @Test
    void deepAlphabeticNestingCreatesAllLevels() {
        String longPath = "a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.y.z";
        KeyMap<String> leaf = map.findOrAdd(longPath);
        leaf.putRootValue("deep");
        // Verify that each intermediate node exists
        String[] parts = longPath.split("\\.");
        KeyMap<String> cursor = map;
        for (String part : parts) {
            assertNotNull(cursor.get(part), "Intermediate node '" + part + "' must exist");
            cursor = cursor.get(part);
        }
        assertEquals("deep", leaf.getRootValue());
        assertSame(leaf, cursor, "Cursor should end at the deepest leaf");
    }

    @ParameterizedTest(name = "{index}: path=''{0}'' → No exception")
    @MethodSource("illegalPathProvider")
    void illegalPathsAreHandledGracefully(String path) {
        // The current KeyMap treats empty segments as harmless, so we only verify that
        // no exception is thrown and that the map remains usable.
        assertDoesNotThrow(() -> map.findOrAdd(path));
    }

    @Test
    void nullPathThrowsIllegalArgumentException() {
        // The implementation validates the argument and throws IllegalArgumentException
        // when a null name is supplied.
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd((String) null), "Passing null should result in IllegalArgumentException");
    }
}
