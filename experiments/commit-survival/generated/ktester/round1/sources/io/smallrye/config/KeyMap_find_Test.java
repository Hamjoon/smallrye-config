package io.smallrye.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_find_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> basicPathResolutionProvider() {
        return Stream.of(
                Arguments.of("", (Consumer<KeyMap<String>>) r -> {
                }, "Empty path resolves to the root map"),
                Arguments.of("a", (Consumer<KeyMap<String>>) r -> {
                    assertNotNull(r, "Result must not be null for existing key 'a'");
                    assertEquals("valA", r.getRootValue(),
                            "Root value of node 'a' should match the stored value");
                }, "Single‑segment path where the key exists"),
                Arguments.of("a.b.c", (Consumer<KeyMap<String>>) r -> {
                    assertNotNull(r, "Result must not be null for existing path 'a.b.c'");
                    assertEquals("valC", r.getRootValue(),
                            "Root value of leaf node 'a.b.c' should match the stored value");
                }, "Multi‑segment path with all intermediate keys present")
        );
    }

    private static Stream<String> dotPathProvider() {
        return Stream.of(
                ".a",
                "a.",
                "a..b",
                "."
        );
    }

    private static Stream<String> specialKeyProvider() {
        return Stream.of(
                "a-b",
                "ключ",
                "a b"
        );
    }

    @Test
    void findExistingPath() {
        map.findOrAdd("root").findOrAdd("foo").putRootValue("fooVal");
        map.findOrAdd("root").findOrAdd("bar").putRootValue("barVal");
        KeyMap<String> fooNode = map.find("root.foo");
        assertNotNull(fooNode);
        assertEquals("fooVal", fooNode.getRootValue());
        KeyMap<String> barNode = map.find("root.bar");
        assertNotNull(barNode);
        assertEquals("barVal", barNode.getRootValue());
    }

    @Test
    void findWildcardSegment() {
        map.findOrAdd("root.foo.*").putRootValue("wild");
        KeyMap<String> anyNode = map.find("root.foo.anything");
        assertNotNull(anyNode);
        assertEquals("wild", anyNode.getRootValue());
        assertNull(map.find("root.bar.anything"));
    }

    @Test
    void findArrayIndexNotation() {
        map.findOrAdd("list[0]").putRootValue("zero");
        map.findOrAdd("list[0].foo").putRootValue("zeroFoo");
        KeyMap<String> zeroNode = map.find("list[0]");
        assertNotNull(zeroNode);
        assertEquals("zero", zeroNode.getRootValue());
        KeyMap<String> zeroFooNode = map.find("list[0].foo");
        assertNotNull(zeroFooNode);
        assertEquals("zeroFoo", zeroFooNode.getRootValue());
    }

    @Test
    void findQuotedSegment() {
        map.findOrAdd("foo.\"bar.bar\".baz").putRootValue("quoted");
        KeyMap<String> quotedNode = map.find("foo.\"bar.bar\".baz");
        assertNotNull(quotedNode);
        assertEquals("quoted", quotedNode.getRootValue());
    }

    @Test
    void findNonExistingPathReturnsNull() {
        assertNull(map.find("nonexistent"));
    }

    @Test
    void findEmptySegmentIsIgnored() {
        map.findOrAdd("root.foo.*").putRootValue("value");
        assertNull(map.find("root.foo."));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicPathResolutionProvider")
    void findBasicPathResolution(String path, Consumer<KeyMap<String>> resultAssertions, String description) {
        map.findOrAdd("a").putRootValue("valA");
        map.findOrAdd("a").findOrAdd("b").findOrAdd("c").putRootValue("valC");
        KeyMap<String> result = map.find(path);
        if (path.isEmpty()) {
            assertSame(result, map);
        } else {
            resultAssertions.accept(result);
        }
    }

    @Test
    void findNullPathThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.find((String) null));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("dotPathProvider")
    void findDotEdgeCasesReturnsNull(String path) {
        assertNull(map.find(path));
    }

    @Test
    void findMixedExistingAndMissingSegmentsReturnsNull() {
        map.findOrAdd("a").findOrAdd("c").putRootValue("cVal");
        assertNull(map.find("a.x.c"));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("specialKeyProvider")
    void findSpecialCharacterKeys(String key) {
        map.findOrAdd(key).putRootValue("val");
        KeyMap<String> node = map.find(key);
        assertNotNull(node);
        assertEquals("val", node.getRootValue());
    }

    @Test
    void findCorruptedMapValueTypeThrowsClassCastException() {
        @SuppressWarnings("unchecked")
        java.util.Map raw = (java.util.Map) map;
        raw.put("a", new Object());
        assertThrows(ClassCastException.class, () -> map.find("a"));
    }

    @Test
    void findIntermediateNullChildThrowsNPE() {
        @SuppressWarnings("unchecked")
        java.util.Map raw = (java.util.Map) map;
        raw.put("a", null);
        assertThrows(NullPointerException.class, () -> map.find("a.b"));
    }
}