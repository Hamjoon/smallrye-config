package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyMap_toString_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation
        map = null;
    }

    private static Stream<Arguments> branchCoverageCases() {
        return Stream.of(// 1. empty map, no root, no any
        Arguments.of("Root value is NO_VALUE, map has no child entries and no \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> {
        }, /* nothing */
        new StringBuilder(), "KeyMap(no value) {}", null), // 2. empty map, any sub‑map with value
        Arguments.of("Root value is NO_VALUE, map has no child entries but an \"any\" sub‑map with a concrete root value.", (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("anyVal");
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(no value) {(any)=>KeyMap(value=anyVal) {}}", null), // 3. root value present, one child without its own value
        Arguments.of("Root value is present, one child entry (key \"a\") with no value, and no \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            m.findOrAdd("a");
        }, // child with NO_VALUE
        new StringBuilder(), "KeyMap(value=root) {a=>KeyMap(no value) {}}", null), // 4. root value present, one child and any map
        Arguments.of("Root value present, one child entry, and a non‑null \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            m.findOrAdd("a");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(value=root) {a=>KeyMap(no value) {},(any)=>KeyMap(value=any) {}}", null), // 5. root value present, no children, no any
        Arguments.of("Root value present, no child entries, and no \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> m.putRootValue("root"), new StringBuilder(), "KeyMap(value=root) {}", null), // 6. root value present, any map only
        Arguments.of("Root value present, no child entries, but an \"any\" sub‑map exists.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("any");
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(value=root) {(any)=>KeyMap(value=any) {}}", null), // 7. root value present, two children, no any
        Arguments.of("Root value present with two child entries (keys \"a\" and \"b\"), no \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            m.findOrAdd("a");
            m.findOrAdd("b");
        }, new StringBuilder(), "KeyMap(value=root) {a=>KeyMap(no value) {},b=>KeyMap(no value) {}}", null));
    }

    private static Stream<Arguments> additionalCoverageCases() {
        return Stream.of(// a) root NO_VALUE, single child with its own value
        Arguments.of("Root has NO_VALUE, a single child entry \"a\" with its own root value.", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a").putRootValue("childVal");
        }, new StringBuilder(), "KeyMap(no value) {a=>KeyMap(value=childVal) {}}", null), // b) root NO_VALUE, two children each with values + any map
        Arguments.of("Root NO_VALUE, two child entries (\"a\" and \"b\") each with values, plus a non‑null \"any\" sub‑map.", (Consumer<KeyMap<String>>) m -> {
            m.findOrAdd("a").putRootValue("valA");
            m.findOrAdd("b").putRootValue("valB");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("anyVal");
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(no value) {a=>KeyMap(value=valA) {},b=>KeyMap(value=valB) {},(any)=>KeyMap(value=anyVal) {}}", null), // c) root value, child with nested child
        Arguments.of("Root has a concrete value and a child \"a\" that itself contains a nested child \"x\" with a value.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            KeyMap<String> child = m.findOrAdd("a");
            child.findOrAdd("x").putRootValue("xVal");
        }, new StringBuilder(), "KeyMap(value=root) {a=>KeyMap(no value) {x=>KeyMap(value=xVal) {}}}", null), // d) root value, any map containing its own child
        Arguments.of("Root value present, no regular children, but the \"any\" sub‑map contains its own child \"y\" with a value.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            KeyMap<String> any = new KeyMap<>();
            any.findOrAdd("y").putRootValue("yVal");
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(value=root) {(any)=>KeyMap(no value) {y=>KeyMap(value=yVal) {}}}", null), // e) builder pre‑populated with a prefix
        Arguments.of("Builder is pre‑populated with a prefix; after toString the prefix should remain and the map representation should be appended.", (Consumer<KeyMap<String>>) m -> m.putRootValue("root"), new StringBuilder("prefix-"), "prefix-KeyMap(value=root) {}", null), // f) child with its own any map
        Arguments.of("Root value present, child \"a\" has no root value but defines an \"any\" sub‑map with its own value.", (Consumer<KeyMap<String>>) m -> {
            m.putRootValue("root");
            KeyMap<String> child = m.findOrAdd("a");
            KeyMap<String> any = new KeyMap<>();
            any.putRootValue("anyChild");
            child.putAny(any);
        }, new StringBuilder(), "KeyMap(value=root) {a=>KeyMap(no value) {(any)=>KeyMap(value=anyChild) {}}}", null), // g) nested any maps
        Arguments.of("Root NO_VALUE, no regular children, but the top‑level \"any\" map itself contains another \"any\" map with a concrete value.", (Consumer<KeyMap<String>>) m -> {
            KeyMap<String> any = new KeyMap<>();
            KeyMap<String> deepAny = new KeyMap<>();
            deepAny.putRootValue("deepAny");
            any.putAny(deepAny);
            m.putAny(any);
        }, new StringBuilder(), "KeyMap(no value) {(any)=>KeyMap(no value) {(any)=>KeyMap(value=deepAny) {}}}", null));
    }

    @Test
    void toStringEmptyMap_NoRootValue_NoAny() {
        // A freshly created map has no root value and no entries
        String result = map.toString();
        assertEquals("KeyMap(no value) {}", result);
    }

    @Test
    void toStringEmptyMap_WithRootValue() {
        // Set a root value without adding any child entries
        map.putRootValue("rootVal");
        String result = map.toString();
        assertEquals("KeyMap(value=rootVal) {}", result);
    }

    @Test
    void toStringSingleChild() {
        // Add a single child entry and verify the nested representation
        map.findOrAdd("child").putRootValue("childVal");
        String result = map.toString();
        // Expected format: KeyMap(no value) {child=>KeyMap(value=childVal) {}}
        assertEquals("KeyMap(no value) {child=>KeyMap(value=childVal) {}}", result);
    }

    @Test
    void toStringWithAnyOnly() {
        // Create an "any" map (the wildcard map) and attach it via putAny
        KeyMap<String> anyMap = map.findOrAdd("any");
        anyMap.putRootValue("anyVal");
        map.putAny(anyMap);
        String result = map.toString();
        // Expected format: KeyMap(no value) {(any)=>KeyMap(value=anyVal) {}}
        assertEquals("KeyMap(no value) {(any)=>KeyMap(value=anyVal) {}}", result);
    }

    @Test
    void toStringWithChildAndAny() {
        // Combine a regular child and an any map
        map.findOrAdd("child").putRootValue("childVal");
        KeyMap<String> anyMap = map.findOrAdd("any");
        anyMap.putRootValue("anyVal");
        map.putAny(anyMap);
        String result = map.toString();
        // The order of regular entries is deterministic for a single entry,
        // the any map is always appended after the regular entries.
        String expected = "KeyMap(no value) {child=>KeyMap(value=childVal) {},(any)=>KeyMap(value=anyVal) {}}";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("branchCoverageCases")
    void toString_branchCoverage(String description, Consumer<KeyMap<String>> mapSetup, StringBuilder builder, String expected, Class<? extends Throwable> expectedException) {
        // Apply the custom map configuration
        mapSetup.accept(map);
        // Execute and verify
        if (expectedException != null) {
            assertThrows(expectedException, () -> map.toString(builder));
        } else {
            String result = map.toString(builder).toString();
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalCoverageCases")
    void toString_additionalCoverage(String description, Consumer<KeyMap<String>> mapSetup, StringBuilder builder, String expected, Class<? extends Throwable> expectedException) {
        mapSetup.accept(map);
        if (expectedException != null) {
            assertThrows(expectedException, () -> map.toString(builder));
        } else {
            String result = map.toString(builder).toString();
            assertEquals(expected, result, description);
        }
    }

    @Test
    void toString_nullBuilder_throwsNPE() {
        // Passing a null StringBuilder must result in NPE
        assertThrows(NullPointerException.class, () -> map.toString(null));
    }

    @Test
    void toString_childEntryIsNull_throwsNPE() {
        // Directly insert a null child value – the method will dereference it.
        map.put("nullChild", null);
        assertThrows(NullPointerException.class, () -> map.toString(new StringBuilder()));
    }

    @Test
    void toString_rootValueToStringThrowsRuntimeException() {
        // Use a map with Object values so we can store a throwing object.
        KeyMap<Object> objMap = new KeyMap<>();
        objMap.putRootValue(new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        });
        // The exception is propagated from StringBuilder.append(rootValue)
        RuntimeException ex = assertThrows(RuntimeException.class, () -> objMap.toString(new StringBuilder()));
        assertEquals("boom", ex.getMessage());
    }
}
