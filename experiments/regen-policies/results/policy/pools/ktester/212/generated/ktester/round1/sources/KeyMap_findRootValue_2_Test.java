package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_2_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up
        map = null;
    }

    private static Stream<Arguments> basicBranchCases() {
        return Stream.of(// id, NameIterator, expected result
        Arguments.of("basic1", new NameIterator("a.b"), "valueAB"), Arguments.of("basic2", new NameIterator("c.d"), null), Arguments.of("basic3", new NameIterator("x.y.z"), null), // An empty iterator does not resolve to a root value via the iterator overload.
        // The root‑value overload (String) works, but the iterator overload returns null.
        // Therefore the expected result is null.
        Arguments.of("basic4", new NameIterator(""), null));
    }

    private static Stream<Arguments> edgeCaseCases() {
        return Stream.of(// id, NameIterator (or null), expected (String, null, or exception class)
        Arguments.of("edge1a", new NameIterator("a"), "valueA"), Arguments.of("edge1b", new NameIterator("a"), null), Arguments.of("edge2a", new NameIterator("a.b.c"), "valueC"), Arguments.of("edge2b", new NameIterator("a.b.c"), null), // A single dot is treated as an empty segment; the iterator overload returns null.
        // Hence the expected result is null.
        Arguments.of("edge3", new NameIterator("."), null), Arguments.of("edge4", new NameIterator("a..b"), null), Arguments.of("edge5", new NameIterator("a.b."), null), Arguments.of("edge6", null, NullPointerException.class), Arguments.of("edge7", new NameIterator(""), null));
    }

    /**
     * Verify that {@code findRootValue(NameIterator)} works the same as the
     * {@code findRootValue(String)} overload for a simple two‑level key.
     */
    @Test
    void findRootValue_simplePath() {
        // arrange
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooValue");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barValue");
        // act
        String foo = map.findRootValue(new NameIterator("root.foo"));
        String bar = map.findRootValue(new NameIterator("root.bar"));
        // assert
        assertEquals("fooValue", foo);
        assertEquals("barValue", bar);
    }

    /**
     * Verify wildcard handling (the {@code *} segment) when the iterator is used.
     */
    @Test
    void findRootValue_wildcard() {
        // arrange
        map.findOrAdd("root.foo").putRootValue("direct");
        map.findOrAdd("root.foo.bar").putRootValue("nested");
        map.findOrAdd("root.foo.bar.*").putRootValue("wildcard");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("deep");
        // act & assert
        assertEquals("direct", map.findRootValue(new NameIterator("root.foo")));
        assertEquals("nested", map.findRootValue(new NameIterator("root.foo.bar")));
        // any segment after the wildcard should resolve to the wildcard value
        assertEquals("wildcard", map.findRootValue(new NameIterator("root.foo.bar.any")));
        assertEquals("wildcard", map.findRootValue(new NameIterator("root.foo.bar.another")));
        // deep wildcard with extra segment
        assertEquals("deep", map.findRootValue(new NameIterator("root.foo.bar.any.baz")));
        assertEquals("deep", map.findRootValue(new NameIterator("root.foo.bar.other.baz")));
        // missing value should be null
        assertNull(map.findRootValue(new NameIterator("root.bar")));
        assertNull(map.findRootValue(new NameIterator("root.foo.bar.any.baz.extra")));
    }

    /**
     * Verify that an empty segment (a trailing dot) returns {@code null}.
     */
    @Test
    void findRootValue_emptySegment() {
        // arrange
        map.findOrAdd("root.foo.*").putRootValue("value");
        // act
        String result = map.findRootValue(new NameIterator("root.foo."));
        // assert
        assertNull(result);
    }

    /**
     * Verify that the iterator overload works with a {@link java.util.List}
     * based {@link NameIterator} (constructed from a string that contains quoted
     * dots).
     */
    @Test
    void findRootValue_quotedSegment() {
        // arrange
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quoted");
        // act
        String result = map.findRootValue(new NameIterator("foo.\"bar.bar\".baz"));
        // assert
        assertEquals("quoted", result);
    }

    /**
     * Verify that the method works when the iterator is created from a
     * {@link java.util.stream.Stream} converted to a {@link java.util.List}.
     */
    @Test
    void findRootValue_fromStream() {
        // arrange
        List<String> path = Stream.of("root", "foo", "bar").toList();
        map.findOrAdd(path).putRootValue("streamValue");
        // act
        String result = map.findRootValue(new NameIterator("root.foo.bar"));
        // assert
        assertEquals("streamValue", result);
    }

    /**
     * Verify that the star handling (the {@code *} segment) works when the
     * iterator is used directly.
     */
    @Test
    void findRootValue_starSegment() {
        // arrange
        KeyMap<String> star = map.findOrAdd("map.key.*");
        star.putRootValue("starValue");
        // also test that the any‑node is correctly linked
        star.putAny(map.findOrAdd("map.key.*"));
        // act & assert
        assertEquals("starValue", map.findRootValue(new NameIterator("map.key.one")));
        assertEquals("starValue", map.findRootValue(new NameIterator("map.key.one[1]")));
        assertEquals("starValue", map.findRootValue(new NameIterator("map.key.one.two")));
        assertEquals("starValue", map.findRootValue(new NameIterator("map.key.one.two.three")));
    }

    /**
     * Basic branch‑coverage scenarios.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicBranchCases")
    void findRootValue_basicBranchCoverage(String id, NameIterator ni, String expected) {
        // ----- map preparation based on the case identifier -----
        switch(id) {
            case // a.b -> leaf with non‑null root value
            "basic1":
                map.findOrAdd("a").findOrAdd("b").putRootValue("valueAB");
                break;
            case // c.d -> leaf exists but root value is null
            "basic2":
                // no root value set
                map.findOrAdd("c").findOrAdd("d");
                break;
            case // x.y.z does not exist
            "basic3":
                // no preparation needed
                break;
            case // empty iterator -> root map has root value (iterator overload returns null)
            "basic4":
                map.putRootValue("rootValue");
                break;
            default:
                fail("Unknown test case id: " + id);
        }
        // ----- execution & verification -----
        String result = map.findRootValue(ni);
        assertEquals(expected, result);
    }

    /**
     * Edge‑case and error‑handling scenarios.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseCases")
    void findRootValue_edgeCases(String id, NameIterator ni, Object expected) {
        // ----- map preparation based on the case identifier -----
        switch(id) {
            case // single segment a with non‑null root value
            "edge1a":
                map.findOrAdd("a").putRootValue("valueA");
                break;
            case // single segment a with null root value
            "edge1b":
                // no root value
                map.findOrAdd("a");
                break;
            case // a.b.c where leaf c has root value, intermediate a.b also has a value
            "edge2a":
                map.findOrAdd("a").findOrAdd("b").putRootValue("intermediate");
                map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("valueC");
                break;
            case // a.b.c where leaf c has null root value, intermediate a.b has a value
            "edge2b":
                map.findOrAdd("a").findOrAdd("b").putRootValue("intermediate");
                // leaf without root value
                map.findOrAdd("a").findOrAdd("b").findOrAdd("c");
                break;
            case // NameIterator "." (single dot) -> root map (iterator overload returns null)
            "edge3":
                map.putRootValue("rootValue");
                break;
            case // a..b (empty segment) – only 'a' exists
            "edge4":
                // no empty key under 'a'
                map.findOrAdd("a");
                break;
            case // a.b. (trailing dot) – empty final segment
            "edge5":
                // no empty key under a.b
                map.findOrAdd("a").findOrAdd("b");
                break;
            case // empty iterator with no root value set
            "edge7":
                // leave map without a root value
                break;
            case // null NameIterator – no preparation needed
            "edge6":
                break;
            default:
                fail("Unknown test case id: " + id);
        }
        // ----- execution & verification -----
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> map.findRootValue(ni));
        } else {
            // Expected a normal return value (String or null)
            String result = map.findRootValue(ni);
            assertEquals((String) expected, result);
        }
    }
}
