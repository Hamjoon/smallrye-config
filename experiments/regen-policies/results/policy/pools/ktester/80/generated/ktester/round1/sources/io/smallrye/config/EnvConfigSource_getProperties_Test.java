package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getProperties_Test {

    /**
     * Supplies the arguments for {@link #getProperties_normalScenarios}.
     */
    static Stream<Arguments> normalEnvironmentProvider() {
        return Stream.of(// single entry (no duplicates)
        Arguments.of("single entry (no duplicates)", Map.of("APP_PORT", "8080"), Map.of("APP_PORT", "8080")), // multiple entries for the same logical name
        Arguments.of("multiple entries for the same logical name", new HashMap<String, String>() {

            {
                put("APP_PORT", "8080");
                put("app.port", "9090");
                put("APP_PORT_", "7070");
            }
        }, new HashMap<String, String>() {

            {
                put("APP_PORT", "8080");
                put("app.port", "9090");
                put("APP_PORT_", "7070");
            }
        }), // mixed single and multi‑entry EnvEntry
        Arguments.of("mixed single and multi‑entry EnvEntry", new HashMap<String, String>() {

            {
                put("SINGLE", "value1");
                put("MULTI", "v1");
                put("MULTI_", "v2");
            }
        }, new HashMap<String, String>() {

            {
                put("SINGLE", "value1");
                put("MULTI", "v1");
                put("MULTI_", "v2");
            }
        }), // empty environment
        Arguments.of("empty environment", Map.of(), Map.of()), // entry with null value (note: Map.of does not allow nulls, use HashMap)
        Arguments.of("entry with null value", new HashMap<String, String>() {

            {
                put("NULL_VAL", null);
                put("NULL_VAL_", "fallback");
            }
        }, new HashMap<String, String>() {

            {
                put("NULL_VAL", null);
                put("NULL_VAL_", "fallback");
            }
        }), // entry with empty string key
        Arguments.of("entry with empty string key", new HashMap<String, String>() {

            {
                put("", "emptyKeyValue");
                put("NON_EMPTY", "value");
            }
        }, new HashMap<String, String>() {

            {
                put("", "emptyKeyValue");
                put("NON_EMPTY", "value");
            }
        }), // entry with empty string value
        Arguments.of("entry with empty string value", new HashMap<String, String>() {

            {
                put("EMPTY_VAL", "");
                put("ANOTHER", "present");
            }
        }, new HashMap<String, String>() {

            {
                put("EMPTY_VAL", "");
                put("ANOTHER", "present");
            }
        }), // many distinct entries (stress test)
        Arguments.of("many distinct entries (stress test)", new HashMap<String, String>() {

            {
                put("DB_HOST", "localhost");
                put("DB_PORT", "5432");
                put("CACHE_SIZE", "256");
                put("CACHE_TTL", "60");
                put("SERVICE_URL", "http://example.com");
                put("SERVICE_TIMEOUT", "30");
                put("FEATURE_FLAG_X", "true");
                put("FEATURE_FLAG_Y", "false");
                put("LOG_LEVEL", "INFO");
                put("LOG_FILE", "/var/log/app.log");
            }
        }, new HashMap<String, String>() {

            {
                put("DB_HOST", "localhost");
                put("DB_PORT", "5432");
                put("CACHE_SIZE", "256");
                put("CACHE_TTL", "60");
                put("SERVICE_URL", "http://example.com");
                put("SERVICE_TIMEOUT", "30");
                put("FEATURE_FLAG_X", "true");
                put("FEATURE_FLAG_Y", "false");
                put("LOG_LEVEL", "INFO");
                put("LOG_FILE", "/var/log/app.log");
            }
        }));
    }

    /**
     * Verify that a single environment variable is returned unchanged.
     */
    @Test
    void getProperties_singleEntry() {
        Map<String, String> env = Map.of("FOO", "bar");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();
        assertEquals(1, props.size(), "Exactly one property should be present");
        assertEquals("bar", props.get("FOO"));
    }

    /**
     * When the same logical environment variable is supplied with different
     * keys (e.g. original case and a lower‑case variant), {@code getProperties()}
     * must expose *all* supplied keys.
     */
    @Test
    void getProperties_multipleKeysForSameEnvVar() {
        Map<String, String> env = new HashMap<>();
        env.put("FOO", "upper");
        env.put("foo", "lower");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();
        // Both keys should be present because the underlying EnvEntry stores them in its entries map
        assertEquals(2, props.size(), "Both variants of the same env variable should be present");
        assertEquals("upper", props.get("FOO"));
        assertEquals("lower", props.get("foo"));
    }

    /**
     * A more realistic scenario where an environment variable name contains
     * non‑alphanumeric characters. The {@code EnvVars} logic adds a dotted
     * representation to the names set, but {@code getProperties()} must still
     * expose the original entries that were supplied.
     */
    @Test
    void getProperties_preservesOriginalAndDottedNames() {
        Map<String, String> env = Map.of("SMALLRYE_MP_CONFIG_PROP", "value", "smallrye.mp.config.prop", "dotted");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();
        // Both the original (uppercase with underscores) and the dotted form should be present
        assertEquals(2, props.size());
        assertEquals("value", props.get("SMALLRYE_MP_CONFIG_PROP"));
        assertEquals("dotted", props.get("smallrye.mp.config.prop"));
    }

    /**
     * Ensure that the map returned by {@code getProperties()} is a new mutable
     * instance and modifications to it do not affect the source's internal state.
     */
    @Test
    void getProperties_returnsMutableCopy() {
        Map<String, String> env = Map.of("ONE", "1");
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        Map<String, String> props = source.getProperties();
        // mutate the returned map
        props.put("TWO", "2");
        // The source should still report only the original entry
        Map<String, String> propsAfter = source.getProperties();
        assertFalse(propsAfter.containsKey("TWO"), "Modifying the returned map must not affect the source");
        assertEquals(Set.of("ONE"), propsAfter.keySet());
    }

    /**
     * Parameterised test that validates the map returned by {@code getProperties()}
     * for a variety of normal input environments.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a description (used only for readability in the test name)</li>
     *   <li>the environment map passed to the constructor</li>
     *   <li>the expected map returned by {@code getProperties()}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("normalEnvironmentProvider")
    void getProperties_normalScenarios(String description, Map<String, String> env, Map<String, String> expected) {
        // Construct the source with the supplied environment
        EnvConfigSource source = new EnvConfigSource(env, EnvConfigSource.ORDINAL);
        // Invoke the method under test
        Map<String, String> actual = source.getProperties();
        // Verify size and content (including possible null values)
        assertEquals(expected.size(), actual.size(), "Returned map size should match expected size");
        expected.forEach((k, v) -> {
            assertTrue(actual.containsKey(k), "Returned map should contain key: " + k);
            assertEquals(v, actual.get(k), "Value for key '" + k + "' does not match");
        });
    }

    /**
     * When the internal {@code envVars} field is {@code null}, {@code getProperties()}
     * must throw a {@link NullPointerException}.
     */
    @Test
    void getProperties_envVarsIsNull_throwsNPE() throws Exception {
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Force envVars to null via reflection
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, null);
        assertThrows(NullPointerException.class, source::getProperties, "Calling getProperties() with envVars == null should throw NPE");
    }

    /**
     * When {@code envVars.getEnv()} returns {@code null}, the method should also
     * throw a {@link NullPointerException}.
     */
    @Test
    void getProperties_envVarsGetEnvReturnsNull_throwsNPE() throws Exception {
        // Create a mock EnvVars that returns null for getEnv()
        EnvConfigSource.EnvVars mockEnvVars = mock(EnvConfigSource.EnvVars.class);
        when(mockEnvVars.getEnv()).thenReturn(null);
        EnvConfigSource source = new EnvConfigSource(Map.of(), EnvConfigSource.ORDINAL);
        // Replace the internal envVars with the mock
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        envVarsField.set(source, mockEnvVars);
        assertThrows(NullPointerException.class, source::getProperties, "Calling getProperties() when envVars.getEnv() returns null should throw NPE");
    }

    /**
     * If the internal map contains a {@code null} entry value, the iteration in
     * {@code getProperties()} will attempt to dereference it and throw a
     * {@link NullPointerException}.
     */
    @Test
    void getProperties_envMapContainsNullEntry_throwsNPE() throws Exception {
        // Normal source with a single valid entry
        EnvConfigSource source = new EnvConfigSource(Map.of("VALID", "value"), EnvConfigSource.ORDINAL);
        // Obtain the internal EnvVars instance
        Field envVarsField = EnvConfigSource.class.getDeclaredField("envVars");
        envVarsField.setAccessible(true);
        Object envVarsObj = envVarsField.get(source);
        // Access the private 'env' map inside EnvVars
        Field envMapField = envVarsObj.getClass().getDeclaredField("env");
        envMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> envMap = (Map<Object, Object>) envMapField.get(envVarsObj);
        // Create an EnvName instance for the key we want to tamper with
        Class<?> envNameClass = Class.forName("io.smallrye.config.EnvConfigSource$EnvName");
        Constructor<?> ctor = envNameClass.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);
        Object envNameKey = ctor.newInstance("VALID");
        // Insert a null value for that key
        envMap.put(envNameKey, null);
        // Now getProperties should throw NPE when it reaches the null entry
        assertThrows(NullPointerException.class, source::getProperties, "Calling getProperties() with a null entry value should throw NPE");
    }
}
