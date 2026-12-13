package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_4_Test {

    /**
     * The map used in each test.
     */
    private KeyMap<String> map;

    /**
     * Simple holder for a test scenario.
     */
    private static final class Scenario {

        // argument for hasRootValue()
        final String path;

        // null when an exception is expected
        final Boolean expectedResult;

        // prepares the map before the call
        final Consumer<KeyMap<String>> setup;

        // expected exception type, if any
        final Class<? extends Throwable> exception;

        // human‑readable description
        final String description;

        Scenario(String path, Boolean expectedResult, Consumer<KeyMap<String>> setup, Class<? extends Throwable> exception, String description) {
            this.path = path;
            this.expectedResult = expectedResult;
            this.setup = setup;
            this.exception = exception;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for every test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        map = null;
    }

    static Stream<Scenario> validPathsRootValuePresentProvider() {
        return Stream.of(// Empty path – the library treats an empty name as “no root value”
        new Scenario("", false, m -> m.putRootValue("root"), null, "Empty string – root value set on the map itself (treated as absent)"), new Scenario("database", true, m -> m.findOrAdd("database").putRootValue("dbRoot"), null, "Single‑level key with a root value"), new Scenario("server.http.port", true, m -> m.findOrAdd("server", "http", "port").putRootValue("8080"), null, "Multi‑level path with a leaf root value"));
    }

    static Stream<Scenario> validPathsRootValueAbsentProvider() {
        return Stream.of(new Scenario("missing", false, m -> {
            /* map stays empty */
        }, null, "Key does not exist in the map"), new Scenario("server.https", false, // only the intermediate node exists
        m -> m.findOrAdd("server"), null, "Intermediate node exists but leaf does not"), new Scenario("server.http.port.extra", false, m -> m.findOrAdd("server", "http", "port").putRootValue("value"), null, "Path longer than existing hierarchy"));
    }

    static Stream<Scenario> edgeCasesPathSyntaxProvider() {
        return Stream.of(new Scenario(".leadingDot", false, m -> {
            /* no special setup */
        }, null, "Leading dot creates an empty first segment"), new Scenario("trailingDot.", false, m -> {
            /* no special setup */
        }, null, "Trailing dot yields an empty last segment"), new Scenario("double..dot", false, m -> {
            /* no special setup */
        }, null, "Consecutive dots produce an empty segment"));
    }

    static Stream<Scenario> errorHandlingProvider() {
        return Stream.of(// The library throws IllegalArgumentException for a null name
        new Scenario(null, null, m -> {
            /* no setup */
        }, IllegalArgumentException.class, "Null path should trigger IllegalArgumentException"), new Scenario("   ", false, m -> {
            /* no setup */
        }, null, "Whitespace‑only path should safely return false"));
    }

    static Stream<Scenario> emptyMapProvider() {
        return Stream.of(new Scenario("", false, m -> {
            /* map stays empty */
        }, null, "Empty map, empty path – no root value"), new Scenario("someKey", false, m -> {
            /* map stays empty */
        }, null, "Empty map, non‑empty path – no root value"));
    }

    static Stream<Scenario> nullRootValueHandlingProvider() {
        return Stream.of(new Scenario("", false, // explicit null root
        m -> m.putRootValue(null), null, "Root value explicitly set to null should be considered absent"), new Scenario("temp", false, m -> {
            KeyMap<String> node = m.findOrAdd("temp");
            node.putRootValue("tempVal");
            // remove the value again
            node.removeRootValue();
        }, null, "Root value added then removed – leaf should report false"));
    }

    static Stream<Scenario> singleSegmentSpecialCharsProvider() {
        return Stream.of(new Scenario("a/b", true, m -> m.findOrAdd("a/b").putRootValue("val"), null, "Key contains a slash but no dot – treated as a single segment"), new Scenario("my-key", true, m -> m.findOrAdd("my-key").putRootValue("val"), null, "Hyphenated key"), new Scenario("ключ", true, m -> m.findOrAdd("ключ").putRootValue("val"), null, "Unicode characters in key"));
    }

    static Stream<Scenario> whitespaceKeysProvider() {
        return Stream.of(new Scenario("space key", true, m -> m.findOrAdd("space key").putRootValue("val"), null, "Key with an internal space"), new Scenario("space .key", false, m -> {
            /* no matching node */
        }, null, "Space before dot creates a segment that does not exist"));
    }

    static Stream<Scenario> deepHierarchyProvider() {
        return Stream.of(new Scenario("a.b.c", true, m -> m.findOrAdd("a", "b", "c").putRootValue("val"), null, "Three‑level hierarchy where leaf has a root value"), new Scenario("a.b", false, m -> m.findOrAdd("a", "b", "c").putRootValue("val"), null, "Intermediate node does not have a root value"));
    }

    static Stream<Scenario> leadingTrailingWhitespaceProvider() {
        return Stream.of(new Scenario(" server", true, m -> m.findOrAdd(" server").putRootValue("val"), null, "Key with a leading space"), new Scenario("server ", true, m -> m.findOrAdd("server ").putRootValue("val"), null, "Key with a trailing space"));
    }

    @Test
    void hasRootValue_positive() {
        // given
        map.findOrAdd("root", "foo", "bar").putRootValue("value");
        // when
        boolean result = map.hasRootValue("root.foo.bar");
        // then
        assertTrue(result, "Path with an explicit root value should return true");
    }

    @Test
    void hasRootValue_negative() {
        // given
        map.findOrAdd("root", "foo").putRootValue("value");
        // when
        boolean result = map.hasRootValue("root.bar");
        // then
        assertFalse(result, "Path without a root value should return false");
    }

    @Test
    void hasRootValue_wildcardSegment() {
        // given
        // The “*” segment works as a placeholder for any key at that level.
        map.findOrAdd("root", "*").putRootValue("wildcardValue");
        // when – check a concrete key that matches the wildcard
        boolean result = map.hasRootValue("root.anyKey");
        // then
        assertTrue(result, "A concrete key that matches a wildcard segment should be reported as having a root value");
    }

    @Test
    void hasRootValue_emptySegment() {
        // given
        map.findOrAdd("root", "foo", "*").putRootValue("value");
        // when – path ends with a dot, producing an empty segment after the last dot
        boolean result = map.hasRootValue("root.foo.");
        // then
        assertFalse(result, "A path that contains an empty segment (trailing dot) must not be considered to have a root value");
    }

    @Test
    void hasRootValue_rootNode() {
        // given
        // The map itself can hold a root value (i.e. a value associated with the empty path).
        map.putRootValue("globalRoot");
        // when
        boolean result = map.hasRootValue("");
        // then
        // According to the current implementation an empty name is treated as “no root value”.
        assertFalse(result, "The empty path (root node) is considered to have no root value by the implementation");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validPathsRootValuePresentProvider")
    void testValidPathsRootValuePresent(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validPathsRootValueAbsentProvider")
    void testValidPathsRootValueAbsent(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCasesPathSyntaxProvider")
    void testEdgeCasesPathSyntax(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void testErrorHandling(Scenario s) {
        s.setup.accept(map);
        if (s.exception != null) {
            assertThrows(s.exception, () -> map.hasRootValue(s.path), s.description);
        } else {
            boolean result = map.hasRootValue(s.path);
            assertEquals(s.expectedResult, result, s.description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emptyMapProvider")
    void testEmptyMap(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullRootValueHandlingProvider")
    void testNullRootValueHandling(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleSegmentSpecialCharsProvider")
    void testSingleSegmentSpecialChars(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("whitespaceKeysProvider")
    void testWhitespaceKeys(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("deepHierarchyProvider")
    void testDeepHierarchy(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("leadingTrailingWhitespaceProvider")
    void testLeadingTrailingWhitespace(Scenario s) {
        s.setup.accept(map);
        boolean result = map.hasRootValue(s.path);
        assertEquals(s.expectedResult, result, s.description);
    }
}
