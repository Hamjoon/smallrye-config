package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_Test {

    private KeyMap<String> map;

    /**
     * Simple holder for a single test case.
     */
    private static final class TestCase {

        // argument passed to findRootValue
        final String path;

        // either a String, null, or an exception class
        final Object expected;

        // how to configure the map before the call
        final Consumer<KeyMap<String>> setup;

        // human‑readable description for the test name
        final String description;

        TestCase(String path, Object expected, Consumer<KeyMap<String>> setup, String description) {
            this.path = path;
            this.expected = expected;
            this.setup = setup;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> basicCases() {
        return Stream.of(
                // empty string -> root value
                Arguments.of(new TestCase("", "rootValue",
                        m -> m.putRootValue("rootValue"),
                        "Empty path returns the map's root value")),
                // null path -> NPE
                Arguments.of(new TestCase(null, NullPointerException.class,
                        m -> {
                        },
                        "Null path throws NullPointerException")),
                // nonexistent key -> null
                Arguments.of(new TestCase("nonexistent", null,
                        m -> {
                        },
                        "Non‑existent path returns null")),
                // single level key
                Arguments.of(new TestCase("a", "valueA",
                        m -> m.findOrAdd("a").putRootValue("valueA"),
                        "Single‑level path returns its root value")),
                // multi‑level key
                Arguments.of(new TestCase("a.b.c", "deepValue",
                        m -> m.findOrAdd("a", "b", "c").putRootValue("deepValue"),
                        "Multi‑level path returns deepest root value")),
                // leading dot (empty first segment)
                Arguments.of(new TestCase(".a", "valueA",
                        m -> m.findOrAdd("a").putRootValue("valueA"),
                        "Leading dot is ignored")),
                // trailing dot (empty last segment)
                Arguments.of(new TestCase("a.", "valueA",
                        m -> m.findOrAdd("a").putRootValue("valueA"),
                        "Trailing dot is ignored")),
                // consecutive dots produce empty intermediate segment -> null
                Arguments.of(new TestCase("a..b", null,
                        m -> m.findOrAdd("a", "b").putRootValue("some"),
                        "Consecutive dots cause lookup failure")),
                // key containing a space
                Arguments.of(new TestCase("a b", "spacedKey",
                        m -> m.findOrAdd("a b").putRootValue("spacedKey"),
                        "Space inside key is significant")),
                // Unicode null character inside key
                Arguments.of(new TestCase("a\u0000b", "nullCharKey",
                        m -> m.findOrAdd("a\u0000b").putRootValue("nullCharKey"),
                        "Unicode null character inside key"))
        );
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(
                // single dot -> empty segment -> root value
                Arguments.of(new TestCase(".", "rootValue",
                        m -> m.putRootValue("rootValue"),
                        "Single dot resolves to root")),
                // two dots -> root value
                Arguments.of(new TestCase("..", "rootValue",
                        m -> m.putRootValue("rootValue"),
                        "Two dots resolve to root")),
                // intermediate node without root, leaf with root
                Arguments.of(new TestCase("a.b", "valueB",
                        m -> {
                            m.findOrAdd("a");
                            m.findOrAdd("a", "b").putRootValue("valueB");
                        },
                        "Intermediate node lacks root, leaf has root")),
                // both intermediate and leaf lack root values
                Arguments.of(new TestCase("a.b", null,
                        m -> {
                            m.findOrAdd("a");
                            m.findOrAdd("a", "b");
                        },
                        "Neither intermediate nor leaf defines a root value")),
                // Unicode emoji key
                Arguments.of(new TestCase("😀key", "emojiValue",
                        m -> m.findOrAdd("😀key").putRootValue("emojiValue"),
                        "Emoji characters are valid keys")),
                // five‑level deep hierarchy
                Arguments.of(new TestCase("a.b.c.d.e", "deepestValue",
                        m -> m.findOrAdd("a", "b", "c", "d", "e").putRootValue("deepestValue"),
                        "Five‑level path returns deepest root value")),
                // empty path with null root value returns null
                Arguments.of(new TestCase("", null,
                        m -> m.putRootValue(null),
                        "Empty path with null root value returns null")),
                // spaces‑only key
                Arguments.of(new TestCase("   ", "spacesOnlyKey",
                        m -> m.findOrAdd("   ").putRootValue("spacesOnlyKey"),
                        "Spaces‑only key is handled correctly")),
                // space before dot is significant
                Arguments.of(new TestCase("a .b", "valueWithSpace",
                        m -> m.findOrAdd("a .b").putRootValue("valueWithSpace"),
                        "Space before dot is significant")),
                // zero‑width space inside key
                Arguments.of(new TestCase("a\u200Bb", "zeroWidthSpaceKey",
                        m -> m.findOrAdd("a\u200Bb").putRootValue("zeroWidthSpaceKey"),
                        "Zero‑width space inside key is valid"))
        );
    }

    @Test
    void findRootValueSimplePath() {
        map.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("bar");
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("bar", map.findRootValue("root.bar"));
    }

    @Test
    void findRootValueVarArgs() {
        map.findOrAdd("root", "foo").putRootValue("bar");
        map.findOrAdd("root", "foo", "bar").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("anything");
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void findRootValueIterator() {
        map.findOrAdd(Stream.of("root", "foo").collect(Collectors.toList())).putRootValue("bar");
        map.findOrAdd(Stream.of("root", "foo", "bar").collect(Collectors.toList())).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").collect(Collectors.toList())).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").collect(Collectors.toList())).putRootValue("anything");
        assertEquals("bar", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @Test
    void findRootValueStarWildcard() {
        KeyMap<String> any = map.findOrAdd("map.key.*");
        any.putRootValue("value");
        any.putAny(map.findOrAdd("map.key.*"));
        assertEquals("value", map.findRootValue("map.key.one"));
        assertEquals("value", map.findRootValue("map.key.one[1]"));
        assertEquals("value", map.findRootValue("map.key.one.two"));
        assertEquals("value", map.findRootValue("map.key.one.two.three"));
    }

    @Test
    void findRootValueEmptySegment() {
        map.findOrAdd("root.foo.*").putRootValue("bar");
        assertEquals("bar", map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void findRootValueFromFlatMapMerge() {
        // Populate via a flat map, mimicking the merge test in the original suite.
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        Map<String, String> flatMap = new HashMap<>();
        flatMap.put("root.foo", "foo");
        flatMap.put("root.foo.bar.*", "baz");
        flatMap.put("root.foo.bar.*.baz", "anything");
        flatMap.forEach((k, v) -> map.findOrAdd(k).putRootValue(v));
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicCases")
    void findRootValueBasicCases(TestCase tc) {
        // Arrange
        tc.setup.accept(map);
        // Act & Assert
        if (tc.expected instanceof Class && ((Class<?>) tc.expected).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> map.findRootValue(tc.path));
        } else if (tc.expected == null) {
            assertNull(map.findRootValue(tc.path));
        } else {
            assertEquals(tc.expected, map.findRootValue(tc.path));
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalCases")
    void findRootValueAdditionalCases(TestCase tc) {
        // Arrange
        tc.setup.accept(map);
        // Act & Assert
        if (tc.expected instanceof Class && ((Class<?>) tc.expected).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> map.findRootValue(tc.path));
        } else if (tc.expected == null) {
            assertNull(map.findRootValue(tc.path));
        } else {
            assertEquals(tc.expected, map.findRootValue(tc.path));
        }
    }
}