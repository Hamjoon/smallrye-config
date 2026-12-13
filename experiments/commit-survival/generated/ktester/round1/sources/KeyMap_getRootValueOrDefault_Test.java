package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_getRootValueOrDefault_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test contamination
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map reference (helps GC in large test suites)
        map = null;
    }

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} entry corresponds to one test case.
     * The order of parameters matches the signature of {@link #testGetRootValueOrDefault}.</p>
     */
    private static Stream<Arguments> provideScenarios() {
        // Helper values
        List<String> listRoot = Arrays.asList("a", "b");
        List<String> listDefault = Arrays.asList("fallback");
        return Stream.of(// -----------------------------------------------------------------
        // Group: KeyMap.getRootValueOrDefault
        // -----------------------------------------------------------------
        // 1. Root value set to a non‑NO_VALUE value ("actual")
        Arguments.of(true, "actual", "default", "actual", "Root value is set to a non‑NO_VALUE value (\"actual\"). The method should return the stored root value and ignore the supplied default."), // 2. Root value is the internal sentinel NO_VALUE (i.e. not set)
        Arguments.of(false, null, "fallback", "fallback", "Root value is the internal sentinel NO_VALUE. The method should return the provided default value (\"fallback\")."), // 3. Root value is NO_VALUE and caller passes null default
        Arguments.of(false, null, null, null, "Root value is NO_VALUE and the caller passes a null default. The method should return null (the default) without throwing."), // 4. Root value is a non‑null object while default is null
        Arguments.of(true, "nonNullRoot", null, "nonNullRoot", "Root value is a non‑null object (\"nonNullRoot\") while the caller supplies null as default. The method must return the stored root value, not the null default."), // -----------------------------------------------------------------
        // Group: KeyMap.getRootValueOrDefault - additional scenarios
        // -----------------------------------------------------------------
        // 5. Root value explicitly set to null
        Arguments.of(true, null, "default", null, "Root value has been explicitly set to null (via putRootValue(null)). The method should return the stored null root value, not the supplied default \"default\"."), // 6. Both stored root value and supplied default are null
        Arguments.of(true, null, null, null, "Both the stored root value and the supplied default are null. The method should return null without throwing."), // 7. Root value is an Integer 42, default is 0
        Arguments.of(true, 42, 0, 42, "Root value is an Integer 42 (set via putRootValue(42)). The supplied default is 0. Since the root value is not the sentinel NO_VALUE, the method must return 42."), // 8. Root value is Integer 42, default is null
        Arguments.of(true, 42, null, 42, "Root value is an Integer 42, default is null. The method should return the stored root value, ignoring the null default."), // 9. Root value is a List [\"a\",\"b\"], default is a different List [\"fallback\"]
        Arguments.of(true, listRoot, listDefault, listRoot, "Root value is a List containing \"a\" and \"b\" (set via putRootValue(Arrays.asList(\"a\",\"b\"))). The default is a different list [\"fallback\"]. The method must return the original list instance, not the default."), // 10. Root value and default are the exact same String instance
        Arguments.of(true, "same", "same", "same", "Root value is the exact same String instance as the default (set via putRootValue(\"same\")). The method should return the stored root value, which equals the default."), // 11. Verify that getRootValueOrDefault does not mutate the stored root value
        Arguments.of(true, "unchanged", "unused", "unchanged", "After calling getRootValueOrDefault, verify that the internal root value remains unchanged (still \"unchanged\"). This ensures the method is side‑effect free."));
    }

    @Test
    void whenRootValueNotSet_thenReturnsDefault() {
        String defaultValue = "default";
        // No root value has been put yet (sentinel NO_VALUE)
        Object result = map.getRootValueOrDefault(defaultValue);
        assertEquals(defaultValue, result, "Should return the supplied default when no root value is present");
    }

    @Test
    void whenRootValueSet_thenReturnsRootValueIgnoringDefault() {
        String rootValue = "actual";
        String defaultValue = "default";
        // set a concrete root value
        map.putRootValue(rootValue);
        Object result = map.getRootValueOrDefault(defaultValue);
        assertEquals(rootValue, result, "Should return the stored root value even when a default is supplied");
    }

    @Test
    void afterRemovingRootValue_thenReturnsDefaultAgain() {
        String rootValue = "actual";
        String defaultValue = "default";
        map.putRootValue(rootValue);
        // Verify that the value is initially returned
        assertEquals(rootValue, map.getRootValueOrDefault("ignored"));
        // Remove the root value; the method returns the previous value but we ignore it here
        map.removeRootValue();
        // Now the map should behave as if no root value was ever set
        Object result = map.getRootValueOrDefault(defaultValue);
        assertEquals(defaultValue, result, "After removal, should fall back to the supplied default");
    }

    @Test
    void whenRootValueIsNull_thenReturnsNullNotDefault() {
        // The API permits storing a null root value; this is distinct from “no value”
        map.putRootValue(null);
        Object result = map.getRootValueOrDefault("default");
        assertNull(result, "A stored null root value should be returned, not the default");
    }

    /**
     * Executes a single scenario described in the JSON test cases.
     *
     * @param setRoot      {@code true} if a root value must be stored before the call
     * @param rootValue    the value to store via {@code putRootValue} (ignored when {@code setRoot} is false)
     * @param defaultVal   the argument supplied to {@code getRootValueOrDefault}
     * @param expected     the expected return value
     * @param description a short description used as the test name
     */
//     @ParameterizedTest(name = "{4}")
//     @MethodSource("provideScenarios")
//     void testGetRootValueOrDefault(boolean setRoot, Object rootValue, Object defaultVal, Object expected, String description) {
//         // Arrange: optionally store a root value
//         if (setRoot) {
//             map.putRootValue(rootValue);
//         }
//         // Act: invoke the method under test
//         Object result = map.getRootValueOrDefault(defaultVal);
//         // Assert: the returned value matches the expectation
//         assertEquals(expected, result, description);
//         // Additional verification for the “no side‑effect” scenario
//         if (description != null && description.contains("internal root value remains unchanged")) {
//             assertEquals(rootValue, map.getRootValue(), "Root value must stay unchanged after getRootValueOrDefault");
//         }
//     }
}