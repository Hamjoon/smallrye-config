package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_toString_Test {

    private static Stream<Arguments> rootValueBranchProvider() {
        return Stream.of(// case 1 – sentinel NO_VALUE, no children, no any
        Arguments.of((Consumer<KeyMap<String>>) map -> {
        }, /* nothing */
        "KeyMap(no value) {}", true, "Root value sentinel, empty map"), // case 2 – normal root value, no children, no any
        Arguments.of((Consumer<KeyMap<String>>) map -> map.putRootValue("root"), "KeyMap(value=root) {}", true, "Root value present, empty map"));
    }

    private static Stream<Arguments> childrenBranchProvider() {
        return Stream.of(// 1 child, root value present
        Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            map.findOrAdd("child");
        }, // empty child
        "KeyMap(value=root) {child=>KeyMap(no value) {}}", true, "One child entry"), // 2 children, root value present
        Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            map.findOrAdd("a");
            map.findOrAdd("b");
        }, // order of a/b is not guaranteed – we check both substrings
        "KeyMap(value=root) {a=>KeyMap(no value) {},b=>KeyMap(no value) {}}", false, "Two child entries"), // child + any map
        Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            map.findOrAdd("c");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            map.putAny(any);
        }, "KeyMap(value=root) {c=>KeyMap(no value) {},(any)=>KeyMap(value=any) {}}", false, "One child plus non‑null any map"));
    }

    private static Stream<Arguments> anyBranchProvider() {
        return Stream.of(// root value present, only any map
        Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            map.putAny(any);
        }, "KeyMap(value=root) {(any)=>KeyMap(value=any) {}}", false, "Root value present, only any map"), // sentinel root value, only any map
        Arguments.of((Consumer<KeyMap<String>>) map -> {
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            map.putAny(any);
        }, "KeyMap(no value) {(any)=>KeyMap(value=any) {}}", false, "Root sentinel, only any map"));
    }

    private static Stream<Arguments> rootValueNoValueWithChildrenProvider() {
        return Stream.of(Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.findOrAdd("a");
            map.findOrAdd("b");
        }, // root stays NO_VALUE
        "KeyMap(no value) {a=>KeyMap(no value) {},b=>KeyMap(no value) {}}", false, "NO_VALUE root with two children"));
    }

    private static Stream<Arguments> rootValueNoValueWithChildrenAndAnyProvider() {
        return Stream.of(Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.findOrAdd("c");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            map.putAny(any);
        }, "KeyMap(no value) {c=>KeyMap(no value) {},(any)=>KeyMap(value=any) {}}", false, "NO_VALUE root, one child and an any map"));
    }

    private static Stream<Arguments> nestedChildMapProvider() {
        return Stream.of(Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            map.findOrAdd("parent").findOrAdd("leaf");
        }, // leaf is empty
        "KeyMap(value=root) {parent=>KeyMap(no value) {leaf=>KeyMap(no value) {}}}", false, "Root with a child that itself has a child"));
    }

    private static Stream<Arguments> anyMapWithChildrenProvider() {
        return Stream.of(Arguments.of((Consumer<KeyMap<String>>) map -> {
            map.putRootValue("root");
            KeyMap<String> any = new KeyMap<>();
            any.findOrAdd("sub");
            map.putAny(any);
        }, // empty sub child
        "KeyMap(value=root) {(any)=>KeyMap(no value) {sub=>KeyMap(no value) {}}}", false, "Any map that contains its own child"));
    }

    @Test
    void emptyMapToString() {
        KeyMap<String> map = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {}", sb.toString());
    }

    @Test
    void rootValueToString() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=root) {}", sb.toString());
    }

    @Test
    void singleChildToString() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child").putRootValue("cval");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(value=cval) {}}", sb.toString());
    }

    @Test
    void nestedChildToString() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("parent").findOrAdd("child").putRootValue("val");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {parent=>KeyMap(no value) {child=>KeyMap(value=val) {}}}", sb.toString());
    }

    @Test
    void mapWithAnyWildcardToString() {
        KeyMap<String> map = new KeyMap<>();
        // regular entries
        map.findOrAdd("a").putRootValue("A");
        map.findOrAdd("b").putRootValue("B");
        // the wildcard (any) entry
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("anyVal");
        map.putAny(any);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        // Basic structure checks – we do not rely on iteration order
        assertTrue(result.startsWith("KeyMap(no value) {"));
        assertTrue(result.contains("a=>KeyMap(value=A) {}"));
        assertTrue(result.contains("b=>KeyMap(value=B) {}"));
        assertTrue(result.contains("(any)=>KeyMap(value=anyVal) {}"));
        assertTrue(result.endsWith("}"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("rootValueBranchProvider")
    void rootValueBranchTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        if (exactMatch) {
            assertEquals(expected, result, description);
        } else {
            assertTrue(result.contains(expected), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("childrenBranchProvider")
    void childrenBranchTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        if (exactMatch) {
            assertEquals(expected, result, description);
        } else {
            // Verify prefix (root part) and that each expected fragment appears
            String prefix = expected.substring(0, expected.indexOf('{') + 1);
            assertTrue(result.startsWith(prefix), description);
            for (String part : expected.substring(expected.indexOf('{') + 1, expected.length() - 1).split(",")) {
                assertTrue(result.contains(part.trim()), description + " – missing part: " + part.trim());
            }
            assertTrue(result.endsWith("}"), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("anyBranchProvider")
    void anyBranchTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        // The representation contains the "(any)=>" fragment – order is irrelevant
        assertTrue(result.contains("(any)=>"), description);
        assertTrue(result.contains("KeyMap(value=any) {}"), description);
        if (expected.startsWith("KeyMap(value=root)")) {
            assertTrue(result.startsWith("KeyMap(value=root) "), description);
        } else {
            assertTrue(result.startsWith("KeyMap(no value) "), description);
        }
        assertTrue(result.endsWith("}"), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("rootValueNoValueWithChildrenProvider")
    void rootValueNoValueWithChildrenTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) "), description);
        for (String part : expected.substring(expected.indexOf('{') + 1, expected.length() - 1).split(",")) {
            assertTrue(result.contains(part.trim()), description + " – missing part: " + part.trim());
        }
        assertTrue(result.endsWith("}"), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("rootValueNoValueWithChildrenAndAnyProvider")
    void rootValueNoValueWithChildrenAndAnyTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) "), description);
        assertTrue(result.contains("c=>KeyMap(no value) {}"), description);
        assertTrue(result.contains("(any)=>KeyMap(value=any) {}"), description);
        assertTrue(result.endsWith("}"), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nestedChildMapProvider")
    void nestedChildMapTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        // Verify the hierarchical fragments are present
        assertTrue(result.startsWith("KeyMap(value=root) "), description);
        assertTrue(result.contains("parent=>KeyMap(no value) {leaf=>KeyMap(no value) {}}"), description);
        assertTrue(result.endsWith("}"), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("anyMapWithChildrenProvider")
    void anyMapWithChildrenTest(Consumer<KeyMap<String>> setup, String expected, boolean exactMatch, String description) {
        KeyMap<String> map = new KeyMap<>();
        setup.accept(map);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(value=root) "), description);
        assertTrue(result.contains("(any)=>KeyMap(no value) {sub=>KeyMap(no value) {}}"), description);
        assertTrue(result.endsWith("}"), description);
    }

    @Test
    void builderReferenceReturn() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        StringBuilder sb = new StringBuilder();
        StringBuilder returned = map.toString(sb);
        assertSame(sb, returned, "toString(StringBuilder) should return the same builder instance");
    }

    @Test
    void nullBuilderThrows() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> map.toString(null), "Passing a null StringBuilder must throw NullPointerException");
    }
}
