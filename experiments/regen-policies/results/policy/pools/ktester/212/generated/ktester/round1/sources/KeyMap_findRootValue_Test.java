package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_findRootValue_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clear.
        map = null;
    }

    private static Stream<Arguments> basicFindRootValueProvider() {
        return Stream.of(Arguments.of("key1", "value1"), Arguments.of("a.b.c", "deep"), Arguments.of("a.b", null), Arguments.of("nonexistent", null));
    }

    @Test
    void findSimplePath() {
        // given
        map.findOrAdd("root").findOrAdd("foo").putRootValue("foo");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("bar");
        // when / then
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("bar", map.findRootValue("root.bar"));
    }

    @Test
    void findOrAddPath() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        // when / then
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
    void findOrAddVarArgs() {
        // given
        map.findOrAdd("root", "foo").putRootValue("bar");
        map.findOrAdd("root", "foo", "bar").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*").putRootValue("baz");
        map.findOrAdd("root", "foo", "bar", "*", "baz").putRootValue("anything");
        // when / then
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
    void findOrAddIterator() {
        // given
        map.findOrAdd(Stream.of("root", "foo").toList()).putRootValue("bar");
        map.findOrAdd(Stream.of("root", "foo", "bar").toList()).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*").toList()).putRootValue("baz");
        map.findOrAdd(Stream.of("root", "foo", "bar", "*", "baz").toList()).putRootValue("anything");
        // when / then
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
    void starWildcard() {
        // given
        KeyMap<String> orAdd = map.findOrAdd("map.key.*");
        orAdd.putRootValue("value");
        // also test the any‑node propagation
        orAdd.putAny(map.findOrAdd("map.key.*"));
        // when / then
        assertEquals("value", map.findRootValue("map.key.one"));
        assertEquals("value", map.findRootValue("map.key.one[1]"));
        assertEquals("value", map.findRootValue("map.key.one.two"));
        assertEquals("value", map.findRootValue("map.key.one.two.three"));
    }

    @Test
    void emptySegmentIsIgnored() {
        // given
        map.findOrAdd("root.foo.*").putRootValue("bar");
        // when / then
        assertEquals("bar", map.findRootValue("root.foo.bar"));
        assertNull(map.findRootValue("root.foo."));
    }

    @Test
    void keySetReflectsAllRootPaths() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*").putRootValue("baz");
        map.findOrAdd("root.foo.bar.*.baz").putRootValue("anything");
        map.findOrAdd("list[0]").putRootValue("bar");
        map.findOrAdd("list[0].foo").putRootValue("bar");
        // when
        Set<String> keys = map.keySet();
        // then
        assertEquals(4, keys.size());
        assertTrue(keys.contains("root.foo"));
        assertTrue(keys.contains("root.foo.bar"));
        assertTrue(keys.contains("list[0].foo"));
        assertTrue(keys.contains("list[0]"));
    }

    @Test
    void mergeFromFlatMap() {
        // given
        map.findOrAdd("root.foo").putRootValue("bar");
        map.findOrAdd("root.foo.bar").putRootValue("baz");
        Map<String, String> flat = new HashMap<>();
        flat.put("root.foo", "foo");
        flat.put("root.foo.bar.*", "baz");
        flat.put("root.foo.bar.*.baz", "anything");
        flat.forEach((k, v) -> map.findOrAdd(k).putRootValue(v));
        // when / then
        assertEquals("foo", map.findRootValue("root.foo"));
        assertEquals("baz", map.findRootValue("root.foo.bar"));
        assertEquals("baz", map.findRootValue("root.foo.bar.x"));
        assertEquals("baz", map.findRootValue("root.foo.bar.y"));
        assertEquals("anything", map.findRootValue("root.foo.bar.x.baz"));
        assertEquals("anything", map.findRootValue("root.foo.bar.y.baz"));
        assertNull(map.findRootValue("root.bar"));
        assertNull(map.findRootValue("root.foo.bar.y.baz.z"));
    }

    /**
     * Basic scenarios – single level, deep nesting, missing value, non‑existent path.
     */
    @ParameterizedTest(name = "{index}: findRootValue(''{0}'') => {1}")
    @MethodSource("basicFindRootValueProvider")
    void testFindRootValueBasic(String path, String expected) {
        // arrange – set up the map according to the description of each case
        switch(path) {
            case "key1":
                map.findOrAdd("key1").putRootValue("value1");
                break;
            case "a.b.c":
                map.findOrAdd("a.b.c").putRootValue("deep");
                break;
            case "a.b":
                // node exists but no root value
                map.findOrAdd("a.b");
                break;
            default:
                // nothing to pre‑populate for non‑existent paths
                break;
        }
        // act
        String actual = map.findRootValue(path);
        // assert
        assertEquals(expected, actual);
    }

    /**
     * Edge‑case handling for empty strings, nulls and malformed paths.
     */
    @Test
    void testFindRootValueEmptyPathWithRootValue() {
        // root map gets a root value
        map.putRootValue("rootVal");
        assertEquals("rootVal", map.findRootValue(""));
    }

    @Test
    void testFindRootValueEmptyPathWithoutRootValue() {
        // no root value set on the map
        assertNull(map.findRootValue(""));
    }

    @Test
    void testFindRootValueNullArgument() {
        assertThrows(NullPointerException.class, () -> map.findRootValue((String) null));
    }

    @Test
    void testFindRootValueLeadingDot() {
        // ".a" – first segment is empty, should not match anything
        assertNull(map.findRootValue(".a"));
    }

    @Test
    void testFindRootValueTrailingDot() {
        // "a." – last segment is empty, should not match anything
        assertNull(map.findRootValue("a."));
    }

    /**
     * Overwrite – later putRootValue overwrites earlier value.
     */
    @Test
    void testFindRootValueOverwrite() {
        map.findOrAdd("key").putRootValue("first");
        // overwrite
        map.findOrAdd("key").putRootValue("second");
        assertEquals("second", map.findRootValue("key"));
    }

    /**
     * Exception cases – malformed paths should throw IllegalArgumentException.
     */
    @ParameterizedTest(name = "{index}: findRootValue(''{0}'') throws IllegalArgumentException")
    @ValueSource(strings = { "a..b", "a.\u0000b" })
    void testFindRootValueExceptions(String malformedPath) {
        assertThrows(IllegalArgumentException.class, () -> map.findRootValue(malformedPath));
    }
}
