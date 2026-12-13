package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingNames_Test {

    /**
     * A simple {@code @ConfigMapping} interface used to trigger the generation of the
     * implementation class that contains the {@code getNames()} static method.
     */
    @ConfigMapping(prefix = "test")
    interface TestMapping {

        String name();

        int value();
    }

    /**
     * An interface that is **not** annotated with {@code @ConfigMapping}. The generated
     * implementation class (if any) will not contain a {@code getNames()} method,
     * causing {@code ConfigMappingLoader.configMappingNames} to throw a
     * {@code NoSuchMethodError}.
     */
    interface NoMapping {

        String foo();
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Force the generation of the implementation class for the valid mapping.
        // This populates the internal ClassValue cache used by configMappingNames().
        ConfigMappingLoader.getImplementationClass(TestMapping.class);
    }

    /**
     * Provider for the successful‑path test cases.
     *
     * <p>According to the JSON specification the interface name is
     * {@code com.example.SuccessfulMapping}.  In this test suite we reuse the
     * {@code TestMapping} interface because it satisfies the same contract:
     * a generated implementation class with a static {@code getNames()} method.
     */
    static Stream<Arguments> successfulMappingProvider() {
        return Stream.of(// argument: the interface class to pass to configMappingNames()
        Arguments.of(TestMapping.class));
    }

    /**
     * Provider for the error‑path test cases (missing {@code getNames()} method).
     *
     * <p>The JSON uses {@code com.example.NoNamesMapping}; we reuse {@code NoMapping}
     * which deliberately lacks the required static method.
     */
    static Stream<Arguments> missingNamesProvider() {
        return Stream.of(Arguments.of(NoMapping.class));
    }

    @Test
    void configMappingNamesReturnsStructureForValidMapping() {
        // Act
        Map<String, Map<String, Set<String>>> result = ConfigMappingLoader.configMappingNames(TestMapping.class);
        // Assert – the method must return a non‑null map containing at least one entry.
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result map should contain at least one prefix entry");
        // The exact content of the map is implementation‑specific, but we can verify
        // that the outer key corresponds to the prefix defined on the interface.
        assertTrue(result.containsKey("test"), "Result should contain the prefix defined on the interface");
        // The inner map should also be non‑empty.
        Map<String, Set<String>> inner = result.get("test");
        assertNotNull(inner);
        assertFalse(inner.isEmpty(), "Inner map for the prefix should not be empty");
    }

    @Test
    void configMappingNamesThrowsNoSuchMethodErrorForNonConfigMapping() {
        // Act & Assert – invoking the method with a class that does not have a
        // generated implementation containing getNames() must result in NoSuchMethodError.
        assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingNames(NoMapping.class));
    }

    /**
     * Verifies that {@code configMappingNames} returns a correctly‑structured
     * nested map when the implementation class provides a {@code getNames()} method.
     *
     * <p>The exact content of the map is implementation‑specific, therefore the
     * assertions focus on structural properties (non‑null, non‑empty, contains the
     * expected prefix key).
     */
    @ParameterizedTest(name = "[{index}] Successful mapping: {0}")
    @MethodSource("successfulMappingProvider")
    void configMappingNamesSuccessfulPath(Class<?> interfaceType) {
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> result = (Map<String, Map<String, Set<String>>>) ConfigMappingLoader.configMappingNames(interfaceType);
        // Assert – basic structural checks
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result map should contain at least one entry");
        // The outer map key corresponds to the prefix defined on the interface.
        // For TestMapping the prefix is "test".
        String expectedPrefix = "test";
        assertTrue(result.containsKey(expectedPrefix), () -> "Result should contain the prefix '" + expectedPrefix + "'");
        Map<String, Set<String>> inner = result.get(expectedPrefix);
        assertNotNull(inner, "Inner map for the prefix should not be null");
        assertFalse(inner.isEmpty(), "Inner map for the prefix should not be empty");
    }

    /**
     * Verifies that {@code configMappingNames} throws {@link NoSuchMethodError}
     * when the generated implementation class does not contain a static
     * {@code getNames()} method.
     */
    @ParameterizedTest(name = "[{index}] Missing getNames(): {0}")
    @MethodSource("missingNamesProvider")
    void configMappingNamesMissingGetNames(Class<?> interfaceType) {
        // Act & Assert
        assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingNames(interfaceType), "Expected NoSuchMethodError because the implementation class lacks getNames()");
    }
}
