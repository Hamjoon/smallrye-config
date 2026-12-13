package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Consumer;

class KeyMap_toString_Test {

    @Test
    void emptyMapShowsNoValue() {
        KeyMap<String> map = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {}", sb.toString());
    }

    @Test
    void rootValueOnly() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("root");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=root) {}", sb.toString());
    }

    @Test
    void singleChildRepresentation() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child").putRootValue("cval");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        // Expected: parent has no value, one child "child" whose value is "cval"
        String expected = "KeyMap(no value) {child=>KeyMap(value=cval) {}}";
        assertEquals(expected, sb.toString());
    }

    @Test
    void multipleChildrenAndAnyWildcard() {
        KeyMap<String> map = new KeyMap<>();
        // two normal children
        map.findOrAdd("first").putRootValue("v1");
        map.findOrAdd("second").putRootValue("v2");
        // any wildcard child
        KeyMap<String> any = map.findOrAdd("*");
        any.putRootValue("wild");
        map.putAny(any);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        // Order of iteration over HashMap is not guaranteed, so we accept either ordering.
        String child1 = "first=>KeyMap(value=v1) {}";
        String child2 = "second=>KeyMap(value=v2) {}";
        String anyPart = "(any)=>KeyMap(value=wild) {}";
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) {"));
        assertTrue(result.endsWith("}"));
        // Remove surrounding prefix/suffix to examine inner part
        String inner = result.substring("KeyMap(no value) {".length(), result.length() - 1);
        // The inner part must contain the three components separated by commas, order of the first two may vary
        assertTrue(inner.contains(child1));
        assertTrue(inner.contains(child2));
        assertTrue(inner.contains(anyPart));
        // Verify commas are correctly placed (exact count of commas = number of entries - 1)
        long commaCount = inner.chars().filter(ch -> ch == ',').count();
        assertEquals(2, commaCount);
    }

    @Test
    void toStringConvenienceMethodMatchesBuilderVersion() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a").putRootValue("1");
        map.findOrAdd("b").putRootValue("2");
        // Build an explicit any map
        KeyMap<String> any = map.findOrAdd("*");
        any.putRootValue("any");
        map.putAny(any);
        String viaBuilder = map.toString(new StringBuilder()).toString();
        // calls the no‑arg version
        String viaConvenience = map.toString();
        assertEquals(viaBuilder, viaConvenience);
    }

    @Test
    @DisplayName("Root value handling – no value, no children, no any")
    void rootNoValueNoChildrenNoAny() {
        KeyMap<String> map = new KeyMap<>();
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {}", sb.toString());
    }

    @Test
    @DisplayName("Root value handling – with value, no children, no any")
    void rootWithValueNoChildrenNoAny() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=ROOT) {}", sb.toString());
    }

    @Test
    @DisplayName("Any map handling – empty map with any (no root value)")
    void anyMapOnlyNoRootValue() {
        KeyMap<String> map = new KeyMap<>();
        // any with no value and no children
        map.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {(any)=>KeyMap(no value) {}}", sb.toString());
    }

    @Test
    @DisplayName("Any map handling – empty map with any (parent has root value)")
    void anyMapOnlyWithRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        // any child
        map.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=ROOT) {(any)=>KeyMap(no value) {}}", sb.toString());
    }

    @Test
    @DisplayName("Single child entry without any")
    void singleChildNoAny() {
        KeyMap<String> map = new KeyMap<>();
        // child with no root value
        map.findOrAdd("child");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(no value) {}}", sb.toString());
    }

    @Test
    @DisplayName("Single child entry with any")
    void singleChildWithAny() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child");
        // any map
        map.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(no value) {},(any)=>KeyMap(no value) {}}", sb.toString());
    }

    @Test
    @DisplayName("Multiple children without any")
    void multipleChildrenNoAny() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a");
        map.findOrAdd("b");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        // Order of the two children is not guaranteed – accept both possibilities
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) {"));
        assertTrue(result.endsWith("}"));
        String inner = result.substring("KeyMap(no value) {".length(), result.length() - 1);
        assertTrue(inner.contains("a=>KeyMap(no value) {}"));
        assertTrue(inner.contains("b=>KeyMap(no value) {}"));
        long commaCount = inner.chars().filter(ch -> ch == ',').count();
        assertEquals(1, commaCount);
    }

    @Test
    @DisplayName("Multiple children with any")
    void multipleChildrenWithAny() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a");
        map.findOrAdd("b");
        map.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) {"));
        assertTrue(result.endsWith("}"));
        String inner = result.substring("KeyMap(no value) {".length(), result.length() - 1);
        assertTrue(inner.contains("a=>KeyMap(no value) {}"));
        assertTrue(inner.contains("b=>KeyMap(no value) {}"));
        assertTrue(inner.contains("(any)=>KeyMap(no value) {}"));
        long commaCount = inner.chars().filter(ch -> ch == ',').count();
        // three entries -> two commas
        assertEquals(2, commaCount);
    }

    @Test
    @DisplayName("Root value together with children and any")
    void rootChildrenAnyCombined() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        map.findOrAdd("a");
        map.findOrAdd("b");
        map.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(value=ROOT) {"));
        assertTrue(result.endsWith("}"));
        String inner = result.substring("KeyMap(value=ROOT) {".length(), result.length() - 1);
        assertTrue(inner.contains("a=>KeyMap(no value) {}"));
        assertTrue(inner.contains("b=>KeyMap(no value) {}"));
        assertTrue(inner.contains("(any)=>KeyMap(no value) {}"));
        long commaCount = inner.chars().filter(ch -> ch == ',').count();
        // three entries -> two commas
        assertEquals(2, commaCount);
    }

    @Test
    @DisplayName("Root value null handling")
    void rootValueExplicitNull() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=null) {}", sb.toString());
    }

    @Test
    @DisplayName("Child entry with its own root value")
    void childOwnRootValue() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("child").putRootValue("CVAL");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(value=CVAL) {}}", sb.toString());
    }

    @Test
    @DisplayName("Child entry with its own any map")
    void childWithOwnAnyMap() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("child");
        // any inside child
        child.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(no value) {(any)=>KeyMap(no value) {}}}", sb.toString());
    }

    @Test
    @DisplayName("Child entry with root value and any map")
    void childRootValueAndAny() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> child = map.findOrAdd("child");
        child.putRootValue("CVAL");
        child.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {child=>KeyMap(value=CVAL) {(any)=>KeyMap(no value) {}}}", sb.toString());
    }

    @Test
    @DisplayName("Parent any map that contains its own child")
    void parentAnyWithOwnChild() {
        KeyMap<String> map = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        // inner child inside any
        any.findOrAdd("inner");
        map.putAny(any);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(no value) {(any)=>KeyMap(no value) {inner=>KeyMap(no value) {}}}", sb.toString());
    }

    @Test
    @DisplayName("Parent and child both have root values")
    void parentAndChildRootValues() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("ROOT");
        map.findOrAdd("child").putRootValue("CHILD");
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=ROOT) {child=>KeyMap(value=CHILD) {}}", sb.toString());
    }

    @Test
    @DisplayName("Multiple children where one child has an any map")
    void multipleChildrenOneHasAny() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a");
        KeyMap<String> childB = map.findOrAdd("b");
        // any inside child b
        childB.putAny(new KeyMap<>());
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        String result = sb.toString();
        assertTrue(result.startsWith("KeyMap(no value) {"));
        assertTrue(result.endsWith("}"));
        String inner = result.substring("KeyMap(no value) {".length(), result.length() - 1);
        assertTrue(inner.contains("a=>KeyMap(no value) {}"));
        assertTrue(inner.contains("b=>KeyMap(no value) {(any)=>KeyMap(no value) {}}"));
        long commaCount = inner.chars().filter(ch -> ch == ',').count();
        // two entries -> one comma
        assertEquals(1, commaCount);
    }

    @Test
    @DisplayName("Parent root value null and any map with its own root value")
    void parentNullRootValueAnyWithValue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        KeyMap<String> any = new KeyMap<>();
        any.putRootValue("ANYVAL");
        map.putAny(any);
        StringBuilder sb = new StringBuilder();
        map.toString(sb);
        assertEquals("KeyMap(value=null) {(any)=>KeyMap(value=ANYVAL) {}}", sb.toString());
    }

    @Test
    @DisplayName("Null StringBuilder argument should throw NPE")
    void toStringNullStringBuilder() {
        KeyMap<String> map = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> map.toString(null));
    }

    @Test
    @DisplayName("Child entry with null value should cause NPE")
    void childEntryNullValueThrows() {
        KeyMap<String> map = new KeyMap<>();
        // Directly put a null child (bypassing the API) to simulate a corrupt map.
        map.put("child", null);
        StringBuilder sb = new StringBuilder();
        assertThrows(NullPointerException.class, () -> map.toString(sb));
    }

    /**
     * Convenience method to build a map from a description string.
     * Not used in the current test suite but kept for potential future extensions.
     */
    @SuppressWarnings("unused")
    private static KeyMap<String> buildMap(Consumer<KeyMap<String>> configurator) {
        KeyMap<String> map = new KeyMap<>();
        configurator.accept(map);
        return map;
    }
}
