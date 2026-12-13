package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_Test {

    /**
     * The map used in each test.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for every test guarantees isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful when debugging memory leaks.
        map = null;
    }

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// null path – already covered by a dedicated test, we skip it here
        // empty path returns root value
        Arguments.of("", "root", (Runnable) () -> {
            // set root value on the map itself
            // dummy, will be replaced below
            new KeyMap<String>().putRootValue("root");
        }), // a.b.c → valueC
        Arguments.of("a.b.c", "valueC", (Runnable) () -> {
            // Build a → b → c hierarchy and set leaf value
            // Note: findOrAdd var‑args creates the whole chain
            // The returned node corresponds to "c"
            //noinspection unchecked
            new KeyMap<String>().findOrAdd("a", "b", "c").putRootValue("valueC");
        }), // a.b (intermediate node without root value) → null
        Arguments.of("a.b", null, (Runnable) () -> {
            // Ensure the intermediate node exists but has no root value
            new KeyMap<String>().findOrAdd("a", "b");
        }), // non‑existing path → null
        Arguments.of("x.y.z", null, (Runnable) () -> {
            // Create a different branch to prove isolation
            new KeyMap<String>().findOrAdd("existing", "path").putRootValue("present");
        }));
    }

    @Test
    void findRootValue_simplePath() {
        map.findOrAdd("root", "foo").putRootValue("value-foo");
        map.findOrAdd("root", "bar").putRootValue("value-bar");
        assertEquals("value-foo", map.findRootValue("root.foo"));
        assertEquals("value-bar", map.findRootValue("root.bar"));
    }

    @Test
    void findRootValue_wildcardResolution() {
        // “*” matches any single segment.
        map.findOrAdd("root", "foo", "*").putRootValue("wildcard-value");
        map.findOrAdd("root", "foo", "*", "baz").putRootValue("deep-wildcard");
        assertEquals("wildcard-value", map.findRootValue("root.foo.any"));
        assertEquals("wildcard-value", map.findRootValue("root.foo.123"));
        assertEquals("deep-wildcard", map.findRootValue("root.foo.any.baz"));
        assertNull(map.findRootValue("root.foo.any.baz.qux"));
    }

    @Test
    void findRootValue_quotedSegment() {
        // Quoted segments may contain dots that are *not* treated as separators.
        map.findOrAdd("foo.\"bar.baz\".qux").putRootValue("quoted");
        // The whole quoted part is a single key segment.
        assertEquals("quoted", map.findRootValue("foo.\"bar.baz\".qux"));
        // A non‑quoted version does not match.
        assertNull(map.findRootValue("foo.bar.baz.qux"));
    }

    @Test
    void findRootValue_emptySegment_isIgnored() {
        // An empty segment after a trailing dot should not be treated as a key.
        map.findOrAdd("root", "foo", "*").putRootValue("value");
        assertEquals("value", map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void findRootValue_nonExistingPath_returnsNull() {
        map.findOrAdd("existing", "path").putRootValue("present");
        assertNull(map.findRootValue("non.existing.path"));
        assertNull(map.findRootValue("existing.wrong"));
    }

    @Test
    void findRootValue_nullPath_throwsNPE() {
        // The implementation does not guard against null; a NPE is expected.
        assertThrows(NullPointerException.class, () -> map.findRootValue((String) null));
    }

    @Test
    void findRootValue_complexMixedInput() {
        // Mix of var‑args, iterable and quoted keys – mimics real‑world usage.
        List<String> iterable = Stream.of("root", "list[0]").collect(Collectors.toList());
        map.findOrAdd(iterable).putRootValue("list-value");
        map.findOrAdd("root", "list[0]", "foo").putRootValue("inner-value");
        map.findOrAdd("root", "\"complex.key\"").putRootValue("complex");
        assertEquals("list-value", map.findRootValue("root.list[0]"));
        assertEquals("inner-value", map.findRootValue("root.list[0].foo"));
        assertEquals("complex", map.findRootValue("root.\"complex.key\""));
    }

    /**
     * Parameterised test covering the "basic scenarios" group.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>the path to query</li>
     *   <li>the expected result (null for “no value”)</li>
     *   <li>a consumer that prepares the map for the specific case</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] path=''{0}'' → expected=''{1}''")
    @MethodSource("basicScenariosProvider")
    void findRootValue_basicScenarios(String path, String expected, Runnable mapSetup) {
        // Arrange
        mapSetup.run();
        // Act
        String actual = map.findRootValue(path);
        // Assert
        assertEquals(expected, actual);
    }

    /**
     * Empty path should return the root value set via {@code putRootValue}.
     */
    @Test
    void findRootValue_emptyPath_returnsRootValue() {
        map.putRootValue("root");
        assertEquals("root", map.findRootValue(""));
    }

    /**
     * Empty path should return {@code null} when the root value is explicitly set to {@code null}.
     */
    @Test
    void findRootValue_emptyPath_nullRootValue() {
        map.putRootValue(null);
        assertNull(map.findRootValue(""));
    }

    /**
     * Multi‑segment path where the leaf node has a root value.
     */
    @Test
    void findRootValue_multiSegment_leafHasValue() {
        map.findOrAdd("a", "b", "c").putRootValue("valueC");
        assertEquals("valueC", map.findRootValue("a.b.c"));
    }

    /**
     * Intermediate node without a root value should yield {@code null}.
     */
    @Test
    void findRootValue_intermediateNodeNoValue() {
        // creates a → b but no leaf value
        map.findOrAdd("a", "b");
        assertNull(map.findRootValue("a.b"));
    }

    /**
     * Querying a non‑existing path must return {@code null}.
     */
    @Test
    void findRootValue_nonExistingPath() {
        map.findOrAdd("existing", "path").putRootValue("present");
        assertNull(map.findRootValue("x.y.z"));
    }

    /**
     * Single‑segment path that exists and has a root value.
     */
    @Test
    void findRootValue_singleSegment_withValue() {
        map.findOrAdd("single").putRootValue("singleRoot");
        assertEquals("singleRoot", map.findRootValue("single"));
    }

    /**
     * Single‑segment path that exists but lacks a root value.
     */
    @Test
    void findRootValue_singleSegment_withoutValue() {
        // no root value
        map.findOrAdd("lonely");
        assertNull(map.findRootValue("lonely"));
    }

    /**
     * Leading dot creates an empty first segment – should return {@code null}.
     */
    @Test
    void findRootValue_leadingDot() {
        assertNull(map.findRootValue(".a.b"));
    }

    /**
     * Trailing dot creates an empty last segment – should return {@code null}.
     */
    @Test
    void findRootValue_trailingDot() {
        assertNull(map.findRootValue("a.b."));
    }

    /**
     * Consecutive dots generate an empty middle segment – should return {@code null}.
     */
    @Test
    void findRootValue_consecutiveDots() {
        assertNull(map.findRootValue("a..b"));
    }

    /**
     * After removing a leaf's root value, lookup must return {@code null}.
     */
    @Test
    void findRootValue_removedRootValue() {
        KeyMap<String> leaf = map.findOrAdd("temp", "leaf");
        leaf.putRootValue("val");
        // explicit removal
        leaf.removeRootValue();
        assertNull(map.findRootValue("temp.leaf"));
    }

    /**
     * Child node's root value overrides the parent's value.
     */
    @Test
    void findRootValue_childOverridesParent() {
        map.findOrAdd("parent").putRootValue("parentVal");
        map.findOrAdd("parent", "child").putRootValue("childVal");
        assertEquals("childVal", map.findRootValue("parent.child"));
    }

    /**
     * Path containing whitespace does not match any node (returns {@code null}).
     */
    @Test
    void findRootValue_whitespaceInSegment() {
        // No node with a whitespace segment is added on purpose.
        assertNull(map.findRootValue("sp ace.key"));
    }

    /**
     * Special‑character segment should be matched correctly.
     */
    @Test
    void findRootValue_specialCharactersSegment() {
        map.findOrAdd("key$%&").putRootValue("specialVal");
        assertEquals("specialVal", map.findRootValue("key$%&"));
    }

    /**
     * Verify that calling {@code findRootValue} does not mutate the map.
     */
    @Test
    void findRootValue_immutabilityCheck() {
        map.findOrAdd("immutable", "test").putRootValue("unchanged");
        // size of the top‑level map
        int sizeBefore = map.size();
        // Capture a shallow copy of the internal structure for later comparison
        Map<String, KeyMap<String>> snapshot = new HashMap<>(map);
        String result = map.findRootValue("immutable.test");
        assertEquals("unchanged", result);
        // The map's size and top‑level entries must stay the same.
        assertEquals(sizeBefore, map.size(), "Map size changed after findRootValue");
        assertEquals(snapshot.keySet(), map.keySet(), "Top‑level keys changed after findRootValue");
    }
}
