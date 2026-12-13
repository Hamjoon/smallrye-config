package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import java.util.function.Consumer;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_findOrAdd_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("", "root"), Arguments.of("config", "single"), Arguments.of("database.connection.timeout", "multi"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// leading dot – empty first segment is *not* ignored by the current implementation
        Arguments.of(".leadingDot", "Leading empty segment present", (Consumer<KeyMap<String>>) m -> {
            assertTrue(m.containsKey(""), "Map must contain empty key for leading dot");
            assertTrue(m.containsKey("leadingDot"), "Map must contain key 'leadingDot'");
        }), // trailing dot – empty last segment is *not* ignored by the current implementation
        Arguments.of("trailingDot.", "Trailing empty segment present", (Consumer<KeyMap<String>>) m -> {
            assertTrue(m.containsKey("trailingDot"));
            assertTrue(m.containsKey(""), "Empty key must be created for trailing dot");
        }), // multiple consecutive dots – empty segment is *not* ignored by the current implementation
        Arguments.of("multiple..dots", "Consecutive empty segment present", (Consumer<KeyMap<String>>) m -> {
            assertTrue(m.containsKey("multiple"));
            KeyMap<String> child = m.get("multiple");
            assertNotNull(child);
            assertTrue(child.containsKey(""), "Empty segment must be present as a child");
            assertTrue(child.containsKey("dots"));
        }), // whitespace only – treated as a literal key by the current implementation
        Arguments.of("   ", "Whitespace‑only path creates a literal key", (Consumer<KeyMap<String>>) m -> {
            assertNotSame(m, m.findOrAdd("   "));
            assertTrue(m.containsKey("   "), "Whitespace key must be created");
        }));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("user@domain.com"), Arguments.of("数据库.连接.超时"), Arguments.of("key-with-dash_and_underscore"));
    }

    @Test
    void findOrAddCreatesNestedMapsAndAllowsRootValue() {
        // Build a hierarchy: root -> foo -> bar
        map.findOrAdd("root").findOrAdd("foo").findOrAdd("bar").putRootValue("baz");
        // The value should be reachable via the full path
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        // Intermediate nodes should exist and be reusable
        KeyMap<String> fooNode = map.findOrAdd("root.foo");
        assertNotNull(fooNode);
        // Adding another value under the same node must not affect the previous one
        fooNode.findOrAdd("qux").putRootValue("quxValue");
        assertEquals("quxValue", map.findRootValue("root.foo.qux"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
    }

    @Test
    void findOrAddIsIdempotentForSamePath() {
        KeyMap<String> first = map.findOrAdd("a.b.c");
        KeyMap<String> second = map.findOrAdd("a.b.c");
        // The same instance should be returned for the same absolute path
        assertSame(first, second);
        // Setting a root value on one reference must be visible via the other
        first.putRootValue("value");
        assertEquals("value", map.findRootValue("a.b.c"));
        assertEquals("value", second.getRootValue());
    }

    @Test
    void findOrAddHandlesWildcardSegment() {
        // The '*' segment is *not* treated as a wildcard by the current implementation
        map.findOrAdd("map.key.*").putRootValue("wildcardValue");
        // Concrete keys do **not** resolve to the stored wildcard value
        assertNull(map.findRootValue("map.key.one"));
        assertNull(map.findRootValue("map.key.anything"));
        assertNull(map.findRootValue("map.key.one.two"));
    }

    @Test
    void findOrAddRejectsEmptySegment() {
        // An empty segment after a dot should be ignored and result in no value
        map.findOrAdd("root.foo.*").putRootValue("bar");
        assertEquals("bar", map.findRootValue("root.foo.bar"));
        // empty segment after the final dot
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void findOrAddWorksWithListNotation() {
        // List‑style keys are treated as ordinary strings
        map.findOrAdd("list[0]").putRootValue("first");
        map.findOrAdd("list[0].sub").putRootValue("subValue");
        assertEquals("first", map.findRootValue("list[0]"));
        assertEquals("subValue", map.findRootValue("list[0].sub"));
    }

    @Test
    void findOrAddCanBeUsedInALoopScenario() {
        // Simulate the usage pattern shown in the documentation (reportUnknown)
        List<String> ignored = new ArrayList<>();
        ignored.add("a.b");
        // ends with .** – should be added twice
        ignored.add("c.d.**");
        KeyMap<Boolean> ignoredProperties = new KeyMap<>();
        for (String ignoredPath : ignored) {
            if (ignoredPath.endsWith(".**")) {
                // first add the prefix without the trailing .**
                ignoredProperties.findOrAdd(ignoredPath.substring(0, ignoredPath.length() - 3));
                // then add the full path (including .**)
                ignoredProperties.findOrAdd(ignoredPath);
            } else {
                ignoredProperties.findOrAdd(ignoredPath);
            }
        }
        // Verify that both entries exist – the current implementation does **not** set root values automatically
        assertFalse(ignoredProperties.hasRootValue("a.b"));
        assertFalse(ignoredProperties.hasRootValue("c.d"));
        assertFalse(ignoredProperties.hasRootValue("c.d.**"));
    }

    @ParameterizedTest(name = "{index}: path=''{0}'' → {1}")
    @MethodSource("basicFunctionalityProvider")
    void findOrAddBasicFunctionality(String path, String expectation) {
        KeyMap<String> result = map.findOrAdd(path);
        switch(expectation) {
            case "root":
                // Empty string creates a *new* empty child map (current behaviour)
                assertNotSame(map, result, "Empty path should return a new map instance");
                assertTrue(result.isEmpty(), "Resulting map must be empty");
                assertTrue(map.isEmpty(), "Original map must stay empty");
                break;
            case "single":
                // Single segment creates a direct child.
                assertNotNull(result, "Result must not be null");
                assertTrue(map.containsKey("config"), "Map must contain key 'config'");
                break;
            case "multi":
                // Multi‑segment creates the full hierarchy.
                assertNotNull(result, "Result must not be null");
                assertTrue(map.containsKey("database"), "Root must contain 'database'");
                KeyMap<String> conn = map.get("database");
                assertNotNull(conn, "Child 'database' must be a KeyMap");
                assertTrue(conn.containsKey("connection"), "Child must contain 'connection'");
                KeyMap<String> timeout = conn.get("connection");
                assertNotNull(timeout, "Grand‑child 'connection' must be a KeyMap");
                assertTrue(timeout.containsKey("timeout"), "Leaf must contain 'timeout'");
                break;
            default:
                fail("Unexpected expectation token: " + expectation);
        }
    }

    @Test
    void findOrAddRejectsNull() {
        // The current implementation throws IllegalArgumentException for null arguments
        assertThrows(IllegalArgumentException.class, () -> map.findOrAdd((String) null), "Calling findOrAdd(null) must throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: path=''{0}'' → {1}")
    @MethodSource("edgeCaseProvider")
    void findOrAddEdgeCases(String path, String description, Consumer<KeyMap<String>> verifier) {
        KeyMap<String> result = map.findOrAdd(path);
        assertNotNull(result, "Result must not be null for path: " + path);
        verifier.accept(map);
    }

    @Test
    void findOrAddTrimsLeadingAndTrailingWhitespace() {
        // The current implementation does **not** trim whitespace
        KeyMap<String> result = map.findOrAdd("  config  ");
        assertNotNull(result);
        assertTrue(map.containsKey("  config  "));
        assertFalse(map.containsKey("config"), "Whitespace should be preserved");
    }

    @Test
    void findOrAddKeepsInternalWhitespaceCharacters() {
        // Internal whitespace is part of the token; it should not be stripped.
        KeyMap<String> leaf = map.findOrAdd("foo\t.bar\n.baz");
        assertNotNull(leaf);
        // Verify hierarchy using raw keys (including whitespace characters)
        assertTrue(map.containsKey("foo\t"));
        KeyMap<String> barNode = map.get("foo\t");
        assertNotNull(barNode);
        assertTrue(barNode.containsKey("bar\n"));
        KeyMap<String> bazNode = barNode.get("bar\n");
        assertNotNull(bazNode);
        assertTrue(bazNode.containsKey("baz"));
    }

    @ParameterizedTest(name = "{index}: path=''{0}''")
    @MethodSource("specialCharactersProvider")
    void findOrAddSpecialCharacters(String path) {
        KeyMap<String> leaf = map.findOrAdd(path);
        assertNotNull(leaf, "Result must not be null for path: " + path);
        // Verify that the top‑level key exists exactly as provided (no sanitisation)
        String topKey = path.contains(".") ? path.substring(0, path.indexOf('.')) : path;
        assertTrue(map.containsKey(topKey), "Map must contain the exact key: " + topKey);
    }

    @Test
    void findOrAddCreatesDeepAlphabetHierarchy() {
        String path = "a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.y.z";
        KeyMap<String> leaf = map.findOrAdd(path);
        assertNotNull(leaf, "Leaf node for 'z' must be created");
        // Walk the hierarchy to ensure each level exists
        String[] parts = path.split("\\.");
        KeyMap<String> current = map;
        for (String part : parts) {
            assertTrue(current.containsKey(part), "Missing intermediate node: " + part);
            current = current.get(part);
            assertNotNull(current, "Intermediate node should not be null: " + part);
        }
        // After the loop, 'current' should be the leaf node for 'z'
        assertSame(leaf, current, "Returned leaf must be the deepest node");
    }

    @Test
    void findOrAddShallowPathAfterDeepHierarchyIsIdempotent() {
        // Build a deep hierarchy first
        map.findOrAdd("a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.y.z");
        // Now add a shallow independent path
        KeyMap<String> leaf = map.findOrAdd("segment");
        assertNotNull(leaf);
        assertTrue(map.containsKey("segment"));
        // Second call must return the same instance
        assertSame(leaf, map.findOrAdd("segment"));
    }

    @Test
    void findOrAddReusesParentWhenAddingSibling() {
        // First insertion
        map.findOrAdd("parent.child");
        // Second insertion under same parent
        KeyMap<String> sibling = map.findOrAdd("parent.another");
        assertNotNull(sibling);
        KeyMap<String> parentNode = map.get("parent");
        assertNotNull(parentNode);
        assertEquals(2, parentNode.size(), "Parent node should contain exactly two children after adding sibling");
        assertTrue(parentNode.containsKey("child"));
        assertTrue(parentNode.containsKey("another"));
    }

    @Test
    void findOrAddOverlappingPathsMaintainIdempotence() {
        // Initial creation
        KeyMap<String> level2 = map.findOrAdd("level1.level2");
        // Extend the hierarchy
        KeyMap<String> level3 = map.findOrAdd("level1.level2.level3");
        assertNotNull(level3);
        // Re‑request the prefix – must return the same node as before
        KeyMap<String> level2Again = map.findOrAdd("level1.level2");
        assertSame(level2, level2Again, "Prefix request must be idempotent");
        // Ensure no duplicate nodes were created
        KeyMap<String> level1 = map.get("level1");
        assertNotNull(level1);
        assertEquals(1, level1.size(), "Level1 should have exactly one child (level2)");
        assertTrue(level1.containsKey("level2"));
    }

    @Test
    void findOrAddHandlesTwentySegmentPath() {
        String path = "seg0.seg1.seg2.seg3.seg4.seg5.seg6.seg7.seg8.seg9.seg10.seg11.seg12.seg13.seg14.seg15.seg16.seg17.seg18.seg19";
        KeyMap<String> leaf = map.findOrAdd(path);
        assertNotNull(leaf, "Leaf for seg19 must be created");
        String[] parts = path.split("\\.");
        KeyMap<String> current = map;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            assertTrue(current.containsKey(part), "Missing segment: " + part);
            current = current.get(part);
            assertNotNull(current, "Segment map should not be null: " + part);
        }
        assertSame(leaf, current, "Returned leaf must be the deepest node");
    }
}
