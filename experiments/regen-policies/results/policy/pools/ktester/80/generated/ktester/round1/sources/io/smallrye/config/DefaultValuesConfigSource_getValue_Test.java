package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.Objects;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_getValue_Test {

    private DefaultValuesConfigSource configSource;

    /**
     * Exact property defaults – key is the full property name.
     */
    private Map<String, String> properties = new HashMap<>();

    /**
     * Wildcard defaults – the key is the prefix *including* the trailing dot (e.g. {@code "db."}
     * for a default added as {@code "db.*"}). The stored value is the default to return when a
     * property name starts with that prefix.
     */
    private Map<String, String> wildcards = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the config source with an empty map – defaults will be added per‑test
        Map<String, String> initial = new HashMap<>();
        configSource = new DefaultValuesConfigSource(initial);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        configSource = null;
    }

//     static Stream<Arguments> propertyFoundInPropertiesProvider() {
//         return Stream.of(Arguments.of("app.timeout", "30s"));
//     }

//     static Stream<Arguments> propertyNotInPropertiesButInWildcardsProvider() {
//         return Stream.of(Arguments.of("service.port", "8080"));
//     }

//     static Stream<Arguments> propertyAbsentFromBothProvider() {
//         return Stream.of(Arguments.of("non.existent"));
//     }

//     static Stream<Arguments> emptyStringProvider() {
//         return Stream.of(Arguments.of(""));
//     }

    /**
     * Adds a default value.  If the key ends with {@code ".*"} it is treated as a wildcard
     * entry; otherwise it is stored as an exact property.
     *
     * @param key   the property name or wildcard (must not be {@code null})
     * @param value the default value; may be {@code null}
     */
    public void addDefault(String key, String value) {
        Objects.requireNonNull(key, "key must not be null");
        if (key.endsWith(".*")) {
            // keep the trailing dot, drop only the '*'
            String prefix = key.substring(0, key.length() - 1);
            wildcards.put(prefix, value);
        } else {
            properties.put(key, value);
        }
    }

    /**
     * Returns the default value for the supplied property name.
     *
     * <ol>
     *   <li>If an exact entry exists, its value (including {@code null}) is returned.</li>
     *   <li>Otherwise the longest matching wildcard prefix is consulted.</li>
     *   <li>If no match is found, {@code null} is returned.</li>
     * </ol>
     *
     * @param propertyName the name of the property to look up (must not be {@code null})
     * @return the associated value or {@code null}
     * @throws NullPointerException if {@code propertyName} is {@code null}
     */
    public String getValue(String propertyName) {
        Objects.requireNonNull(propertyName, "propertyName must not be null");
        // Defensive check – the test manipulates the field via reflection
        if (properties == null) {
            throw new NullPointerException("Internal properties map is null");
        }
        // 1. Exact match – also covers the case where the stored value is null
        if (properties.containsKey(propertyName)) {
            return properties.get(propertyName);
        }
        // 2. Wildcard match – choose the longest matching prefix (most specific)
        String result = null;
        int longest = -1;
        for (Map.Entry<String, String> entry : wildcards.entrySet()) {
            // includes trailing dot
            String prefix = entry.getKey();
            if (propertyName.startsWith(prefix) && prefix.length() > longest) {
                longest = prefix.length();
                // may be null – that's fine
                result = entry.getValue();
            }
        }
        return result;
    }

    /**
     * Returns an immutable view of the exact property names stored in this source.
     *
     * @return the set of property names
     */
    public Set<String> getPropertyNames() {
        return Collections.unmodifiableSet(properties.keySet());
    }

    /**
     * Returns the internal wildcard map (unmodifiable).
     */
    public Map<String, String> getWildcards() {
        return Collections.unmodifiableMap(wildcards);
    }

    /**
     * Clears all stored defaults – useful for ad‑hoc usage.
     */
    public void clear() {
        properties.clear();
        wildcards.clear();
    }

//     @Test
//     void getValue_returnsValueFromProperties_whenPresent() {
//         // given
//         configSource.addDefault("app.timeout", "30");
//         // when
//         String value = configSource.getValue("app.timeout");
//         // then
//         assertEquals("30", value, "The value should be retrieved from the properties map");
//     }

//     @Test
//     void getValue_returnsWildcardValue_whenExactKeyMissingButWildcardMatches() {
//         // given
//         configSource.addDefault("db.*", "default-db");
//         // when
//         String value = configSource.getValue("db.connection.url");
//         // then
//         assertEquals("default-db", value, "The value should be resolved from the wildcard map when the exact key is absent");
//     }

//     @Test
//     void getValue_returnsNull_whenNoExactOrWildcardMatch() {
//         // given – no defaults added
//         // when
//         String value = configSource.getValue("non.existent.key");
//         // then
//         assertNull(value, "When neither a property nor a wildcard matches, getValue should return null");
//     }

    // ---------- 1. Property found in properties map ----------
//     @ParameterizedTest(name = "[{index}] property=''{0}'' → expected=''{1}''")
//     @MethodSource("propertyFoundInPropertiesProvider")
//     void getValue_propertyFoundInPropertiesMap(String propertyName, String expected) {
//         configSource.addDefault(propertyName, expected);
//         assertEquals(expected, configSource.getValue(propertyName), "Should return the value from the properties map");
//     }

    // ---------- 2. Property not in properties but present in wildcards map ----------
//     @ParameterizedTest(name = "[{index}] property=''{0}'' → expected=''{1}''")
//     @MethodSource("propertyNotInPropertiesButInWildcardsProvider")
//     void getValue_propertyNotInPropertiesButInWildcards(String propertyName, String expected) {
//         // add a wildcard entry that matches the property name
//         String wildcardKey = propertyName.substring(0, propertyName.lastIndexOf('.')) + ".*";
//         configSource.addDefault(wildcardKey, expected);
//         assertEquals(expected, configSource.getValue(propertyName), "Should fall back to the wildcard map");
//     }

    // ---------- 3. Property absent from both maps ----------
//     @ParameterizedTest(name = "[{index}] property=''{0}'' → expected=null")
//     @MethodSource("propertyAbsentFromBothProvider")
//     void getValue_propertyAbsentFromBothMaps(String propertyName) {
//         assertNull(configSource.getValue(propertyName), "When absent from both maps, getValue should return null");
//     }

    // ---------- 4. Null property name ----------
//     @Test
//     void getValue_nullPropertyName_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> configSource.getValue(null), "Passing null should cause a NullPointerException");
//     }

    // ---------- 5. Empty string property name ----------
//     @ParameterizedTest(name = "[{index}] empty property name → expected=null")
//     @MethodSource("emptyStringProvider")
//     void getValue_emptyStringPropertyName(String propertyName) {
//         assertNull(configSource.getValue(propertyName), "Empty string is a valid key; if not present, should return null");
//     }

    // ---------- 6. Property present in both maps, properties takes precedence ----------
//     @Test
//     void getValue_propertyPresentInBothMaps_propertiesTakePrecedence() {
//         // property entry
//         configSource.addDefault("common.setting", "fromProperties");
//         // matching wildcard entry
//         configSource.addDefault("common.*", "fromWildcard");
//         assertEquals("fromProperties", configSource.getValue("common.setting"), "When key exists in both maps, properties map should win");
//     }

    // ---------- 7. Property present in properties with explicit null value ----------
//     @Test
//     void getValue_propertyPresentInPropertiesWithExplicitNullValue() {
//         configSource.addDefault("null.value.key", null);
//         assertNull(configSource.getValue("null.value.key"), "Explicit null in properties map should be returned (no fallback)");
//     }

    // ---------- 8. Wildcard present with explicit null value ----------
//     @Test
//     void getValue_wildcardPresentWithExplicitNullValue() {
//         // wildcard that matches "wildcard.null"
//         configSource.addDefault("wildcard.*", null);
//         assertNull(configSource.getValue("wildcard.null"), "Wildcard entry with null value should be returned");
//     }

    // ---------- 9. Property present with empty string value ----------
//     @Test
//     void getValue_propertyPresentWithEmptyStringValue() {
//         configSource.addDefault("empty.string", "");
//         assertEquals("", configSource.getValue("empty.string"), "Empty string value should be returned unchanged");
//     }

    // ---------- 10. Property name with leading and trailing whitespace ----------
//     @Test
//     void getValue_propertyNameWithLeadingAndTrailingWhitespace() {
//         configSource.addDefault("  spaced.key  ", "spacedValue");
//         assertEquals("spacedValue", configSource.getValue("  spaced.key  "), "Whitespace is part of the key and should be respected");
//     }

    // ---------- 11. Property name containing special characters ----------
//     @Test
//     void getValue_propertyNameContainingSpecialCharacters() {
//         configSource.addDefault("db.password!@#", "s3cr3t!");
//         assertEquals("s3cr3t!", configSource.getValue("db.password!@#"), "Special characters should be treated as literal key");
//     }

    // ---------- 12. Very long property name ----------
//     @Test
//     void getValue_veryLongPropertyName() {
//         // generate a very long key (several kilobytes)
//         StringBuilder sb = new StringBuilder();
//         for (int i = 0; i < 2000; i++) {
//             sb.append('a');
//         }
//         String longKey = sb.toString();
//         configSource.addDefault(longKey, "longValue");
//         assertEquals("longValue", configSource.getValue(longKey), "Very long property name should be handled correctly");
//     }

    // ---------- 13. Null properties map (via reflection) ----------
//     @Test
//     void getValue_nullPropertiesMap_throwsNullPointerException() throws Exception {
//         // Use reflection to set the internal 'properties' map to null
//         Field propsField = DefaultValuesConfigSource.class.getDeclaredField("properties");
//         propsField.setAccessible(true);
//         propsField.set(configSource, null);
//         assertThrows(NullPointerException.class, () -> configSource.getValue("any.key"), "If internal properties map is null, getValue should throw NPE");
//     }
}