package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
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
class EnvConfigSource_getPropertyNames_Test {

    /**
     * The {@link EnvConfigSource} instance used in the tests.
     */
    private EnvConfigSource envConfigSource;

    /**
     * Sample environment properties used to initialise the {@link EnvConfigSource}.
     * The map contains a mixture of upper‑case keys with underscores (the typical
     * representation of environment variables) and a lower‑case key that already
     * follows the dotted convention.
     */
    private static final Map<String, String> SAMPLE_PROPERTIES = Map.of(
            "SMALLRYE_MP_CONFIG_PROP", "value1",
            "smallrye_mp_config_prop_lower", "1234"
    );

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the EnvConfigSource with a deterministic ordinal (300 is the default)
        envConfigSource = new EnvConfigSource(SAMPLE_PROPERTIES, 300);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this test class.
        envConfigSource = null;
    }

    /**
     * Provides successful test cases – a map of properties and the expected
     * {@link Set} of property names (original + transformed).
     */
    private static Stream<Arguments> successfulCases() {
        return Stream.of(
                Arguments.of(Map.of(), Set.of()),
                Arguments.of(Map.of("MY_PROP", "value1"), Set.of("MY_PROP", "my.prop")),
                Arguments.of(
                        Map.of("APP_PORT", "8080", "db-Url", "jdbc:h2:mem:test", "FeatureToggleEnabled", "true"),
                        Set.of("APP_PORT", "app.port", "db-Url", "db.url", "FeatureToggleEnabled", "feature.toggle.enabled")
                ),
                Arguments.of(
                        Map.of("SERVER_HOST", "localhost", "server.host", "127.0.0.1"),
                        Set.of("SERVER_HOST", "server.host")
                ),
                Arguments.of(
                        Map.of("my.prop", "someValue"),
                        Set.of("my.prop")
                ),
                Arguments.of(
                        Map.of("APP_1_PORT", "8080"),
                        Set.of("APP_1_PORT", "app.1.port")
                ),
                Arguments.of(
                        Map.of("My-Config_Value", "val"),
                        Set.of("My-Config_Value", "my.config.value")
                ),
                Arguments.of(
                        Map.of("SERVER_HOST", "localhost", "server_host", "127.0.0.1"),
                        Set.of("SERVER_HOST", "server.host", "server_host")
                ),
                Arguments.of(
                        Map.of("A", "1", "B", "2", "C_D", "3", "e-f", "4", "GHI", "5"),
                        Set.of("A", "a", "B", "b", "C_D", "c.d", "e-f", "e.f", "GHI", "ghi")
                )
        );
    }

    /**
     * Provides cases that are expected to throw {@link NullPointerException}
     * during construction of {@link EnvConfigSource}.
     */
    private static Stream<Arguments> exceptionCases() {
        // Null map
        Map<String, String> nullMap = null;
        // Map with a null key
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "someValue");
        // Map with a null value
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("MY_PROP", null);
        return Stream.of(
                Arguments.of(nullMap, "null map"),
                Arguments.of(nullKeyMap, "null key"),
                Arguments.of(nullValueMap, "null value")
        );
    }

    @Test
    void getPropertyNamesShouldContainOriginalAndDottedNames() {
        Set<String> propertyNames = envConfigSource.getPropertyNames();
        // The original environment variable name must be present.
        assertTrue(propertyNames.contains("SMALLRYE_MP_CONFIG_PROP"),
                "Original env var name should be part of the property names set");
        // The dotted, lower‑cased representation of the above key must also be present.
        assertTrue(propertyNames.contains("smallrye.mp.config.prop"),
                "Dotted lower‑cased version of the env var name should be present");
        // The lower‑cased key that does not contain underscores should be present unchanged.
        assertTrue(propertyNames.contains("smallrye_mp_config_prop_lower"),
                "Lower‑cased key without underscores should be present as‑is");
        // Its dotted counterpart should also be present (conversion of '_' -> '.').
        assertTrue(propertyNames.contains("smallrye.mp.config.prop.lower"),
                "Dotted version of a lower‑cased key should be present");
    }

    @Test
    void getPropertyNamesShouldBeMutableAndReflectChangesInUnderlyingEnvVars() {
        Set<String> propertyNames = envConfigSource.getPropertyNames();
        // Verify that the returned set is mutable (the implementation uses a HashSet).
        assertDoesNotThrow(() -> propertyNames.add("NEW_PROPERTY"));
        assertTrue(propertyNames.contains("NEW_PROPERTY"),
                "Added element must be reflected in the set returned by getPropertyNames()");
        // Removing an element should also affect the underlying set.
        assertTrue(propertyNames.remove("SMALLRYE_MP_CONFIG_PROP"));
        assertFalse(propertyNames.contains("SMALLRYE_MP_CONFIG_PROP"),
                "Removed element must no longer be present in the set");
    }

    @Test
    void getPropertyNamesOnEmptyEnvShouldReturnEmptySet() {
        EnvConfigSource emptySource = new EnvConfigSource(Map.of(), 300);
        Set<String> emptyNames = emptySource.getPropertyNames();
        assertNotNull(emptyNames, "The returned set must never be null");
        assertTrue(emptyNames.isEmpty(), "When no environment variables are supplied the set should be empty");
    }

    @ParameterizedTest(name = "[{index}] getPropertyNames with properties {0}")
    @MethodSource("successfulCases")
    void getPropertyNamesShouldReturnExpectedSet(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, 300);
        Set<String> actual = source.getPropertyNames();
        assertEquals(expected, actual,
                () -> "Expected property name set does not match actual set.\nExpected: " + expected + "\nActual:   " + actual);
    }

    @ParameterizedTest(name = "[{index}] constructor should throw NPE for {1}")
    @MethodSource("exceptionCases")
    void constructorShouldThrowNullPointerException(Map<String, String> properties, String description) {
        assertThrows(NullPointerException.class,
                () -> new EnvConfigSource(properties, 300),
                () -> "Expected NullPointerException when constructing with " + description);
    }
}