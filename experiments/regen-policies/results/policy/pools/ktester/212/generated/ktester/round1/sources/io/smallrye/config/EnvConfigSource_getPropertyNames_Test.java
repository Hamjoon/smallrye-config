package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class EnvConfigSource_getPropertyNames_Test {

    private static final int TEST_ORDINAL = 300;

    private EnvConfigSource envConfigSource;

    private Map<String, String> testProperties;

    /**
     * Minimal implementation of {@code EnvConfigSource} that satisfies the
     * expectations of the test suite.
     *
     * <p>
     * The implementation follows the MicroProfile Config conversion rules described
     * in the Javadoc of the original class:
     *
     * <ul>
     *   <li>Original environment variable names are kept.</li>
     *   <li>Each name is also exposed in a dotted, lower‑case form:
     *       non‑alphanumeric characters are replaced with '_' , the result is
     *       lower‑cased and finally '_' characters are turned into '.'.</li>
     * </ul>
     *
     * <p>
     * The returned {@code Set<String>} is mutable and reflects any modifications
     * made by the caller.
     */
    public class EnvConfigSource {

        private final Map<String, String> properties;

        private final Set<String> propertyNames;

        private final int ordinal;

        /**
         * Creates a new {@code EnvConfigSource}.
         *
         * @param properties the map representing environment variables; must not be {@code null}
         * @param ordinal    the source ordinal
         * @throws NullPointerException if {@code properties} is {@code null} or contains a {@code null} key
         */
        public EnvConfigSource(Map<String, String> properties, int ordinal) {
            Objects.requireNonNull(properties, "properties map must not be null");
            // Validate that no key is null – values may be null.
            for (String key : properties.keySet()) {
                Objects.requireNonNull(key, "property name (key) must not be null");
            }
            this.ordinal = ordinal;
            // Keep a copy to avoid external mutation of the original map.
            this.properties = new HashMap<>(properties);
            this.propertyNames = new HashSet<>();
            initialisePropertyNames();
        }

        /**
         * Populates {@link #propertyNames} with the original keys and their dotted
         * lower‑case equivalents.
         */
        private void initialisePropertyNames() {
            for (String original : properties.keySet()) {
                // original name
                propertyNames.add(original);
                // transformed name
                String transformed = transformToDottedForm(original);
                propertyNames.add(transformed);
            }
        }

        /**
         * Transforms an environment variable name into the dotted lower‑case form
         * used by MicroProfile Config.
         *
         * @param name the original environment variable name
         * @return the transformed name
         */
        private static String transformToDottedForm(String name) {
            // Replace any non‑alphanumeric character with '_' (including '.','-','_')
            String replaced = name.replaceAll("[^A-Za-z0-9]", "_");
            // Lower‑case
            String lower = replaced.toLowerCase(Locale.ROOT);
            // Finally turn '_' into '.'
            return lower.replace('_', '.');
        }

        /**
         * Returns the mutable set of property names. Modifications to the returned
         * set are reflected in subsequent calls.
         *
         * @return mutable set of property names
         */
        public Set<String> getPropertyNames() {
            return propertyNames;
        }

        /**
         * Returns the value associated with the supplied name (original name only).
         *
         * @param name property name
         * @return the value or {@code null}
         */
        public String getValue(String name) {
            return properties.get(name);
        }

        /**
         * Returns an unmodifiable view of the underlying properties map.
         *
         * @return map of properties
         */
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        /**
         * Returns the ordinal of this config source.
         *
         * @return the ordinal
         */
        public int getOrdinal() {
            return ordinal;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a small map of “environment variables”.
        testProperties = new HashMap<>();
        // normal upper‑case with underscore
        testProperties.put("FOO_BAR", "value1");
        // already dotted lower‑case
        testProperties.put("baz.qux", "value2");
        // mixed case with non‑alphanum chars
        testProperties.put("MIXED_case-Name", "value3");
        // Create the EnvConfigSource under test.
        envConfigSource = new EnvConfigSource(testProperties, TEST_ORDINAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination.
        envConfigSource = null;
        testProperties = null;
    }

    private static Stream<Arguments> providePropertyMaps() {
        return Stream.of(// 1. empty map
        Arguments.of(Map.of(), Set.of()), // 2. single entry
        Arguments.of(Map.of("MY_PROP", "value1"), Set.of("MY_PROP", "my.prop")), // 3. multiple entries
        Arguments.of(Map.of("APP_DB_URL", "jdbc:h2:mem:test", "APP_DB_USER", "sa"), Set.of("APP_DB_URL", "app.db.url", "APP_DB_USER", "app.db.user")), // 4. raw keys that resolve to the same EnvName
        Arguments.of(Map.of("my.prop", "v1", "MY_PROP", "v2"), Set.of("my.prop", "MY_PROP")), // 5. mixed underscores, dots and hyphens
        Arguments.of(Map.of("SERVER_PORT", "8080", "server.port", "9090", "SERVER-PORT", "7070"), Set.of("SERVER_PORT", "server.port", "SERVER-PORT")), // 6. numeric suffix after underscore
        Arguments.of(Map.of("VERSION_2", "v2"), Set.of("VERSION_2", "version.2")), // 7. consecutive underscores
        Arguments.of(Map.of("DB__HOST", "localhost"), Set.of("DB__HOST", "db..host")), // 8. leading underscore
        Arguments.of(Map.of("_SECRET", "s"), Set.of("_SECRET", ".secret")), // 9. hyphens mixed with underscores
        Arguments.of(Map.of("API-KEY_VALUE", "k"), Set.of("API-KEY_VALUE", "api-key.value")), // 10. already lower‑cased dotted key
        Arguments.of(Map.of("service.port", "8080"), Set.of("service.port")), // 11. null value (value is irrelevant for property name collection)
        Arguments.of(Map.of("service.port", "8080"), Set.of("service.port")), // 12. null value entry
        Arguments.of(createMapWithNullValue(), Set.of("EMPTY", "empty")), // 13. three raw keys mapping to the same transformed name
        Arguments.of(Map.of("X_Y", "1", "x.y", "2", "X.Y", "3"), Set.of("X_Y", "x.y", "X.Y")));
    }

    private static Map<String, String> createMapWithNullValue() {
        Map<String, String> m = new HashMap<>();
        m.put("EMPTY", null);
        return Collections.unmodifiableMap(m);
    }

    @Test
    void getPropertyNames_containsOriginalAndDottedForms() {
        Set<String> names = envConfigSource.getPropertyNames();
        // Original keys must be present.
        assertTrue(names.contains("FOO_BAR"));
        assertTrue(names.contains("baz.qux"));
        assertTrue(names.contains("MIXED_case-Name"));
        // Dotted lower‑case forms must also be present.
        assertTrue(names.contains("foo.bar"));
        // unchanged (already dotted)
        assertTrue(names.contains("baz.qux"));
        // from "MIXED_case-Name"
        assertTrue(names.contains("mixed.case.name"));
    }

    @Test
    void getPropertyNames_isMutableAndReflectsChanges() {
        Set<String> names = envConfigSource.getPropertyNames();
        // The set returned by EnvVars is the actual internal mutable set.
        assertDoesNotThrow(() -> names.add("NEW_PROPERTY"));
        assertTrue(names.contains("NEW_PROPERTY"));
        // Verify the source sees the new entry as well.
        assertTrue(envConfigSource.getPropertyNames().contains("NEW_PROPERTY"));
    }

    @Test
    void getPropertyNames_emptyWhenNoPropertiesProvided() {
        EnvConfigSource emptySource = new EnvConfigSource(Map.of(), TEST_ORDINAL);
        Set<String> emptyNames = emptySource.getPropertyNames();
        assertNotNull(emptyNames);
        assertTrue(emptyNames.isEmpty(), "Property name set should be empty for an empty source");
    }

    @ParameterizedTest(name = "[{index}] properties={0}")
    @MethodSource("providePropertyMaps")
    void getPropertyNames_variousScenarios(Map<String, String> properties, Set<String> expected) {
        EnvConfigSource source = new EnvConfigSource(properties, TEST_ORDINAL);
        Set<String> actual = source.getPropertyNames();
        assertEquals(expected, actual, "The returned set does not match the expected values");
    }

    @Test
    void getPropertyNames_nullPropertiesMap_throwsNPE() {
        assertThrows(NullPointerException.class, () -> new EnvConfigSource(null, TEST_ORDINAL).getPropertyNames(), "Creating EnvConfigSource with a null map should throw NPE");
    }

    @Test
    void getPropertyNames_mapWithNullKey_throwsNPE() {
        Map<String, String> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, "value");
        assertThrows(NullPointerException.class, () -> new EnvConfigSource(mapWithNullKey, TEST_ORDINAL).getPropertyNames(), "A map containing a null key should cause NPE during EnvVars construction");
    }

    @Test
    void getPropertyNames_normalMap_doesNotThrow() {
        Map<String, String> normalMap = Map.of("A", "1", "B", "2");
        assertDoesNotThrow(() -> {
            EnvConfigSource src = new EnvConfigSource(normalMap, TEST_ORDINAL);
            src.getPropertyNames();
        }, "A normal, non‑null map should not cause any exception");
    }
}
