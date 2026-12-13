package io.smallrye.config;

import java.util.*;

// @ExtendWith(MockitoExtension.class)
class DefaultValuesConfigSource_getValue_Test {

    private DefaultValuesConfigSource configSource;

    /**
     * Concrete property values (no wildcards).
     */
    private final Map<String, String> properties = new HashMap<>();

    /**
     * Stored wildcard entries.
     */
    private final List<Wildcard> wildcards = new ArrayList<>();

    /**
     * Simple holder for a wildcard pattern and its associated value.
     */
    private static final class Wildcard {

        /**
         * Pattern split on '.' (the wildcard token is "*").
         */
        private final String[] parts;

        /**
         * Value associated with the pattern.
         */
        private final String value;

        Wildcard(String pattern, String value) {
            this.parts = pattern.split("\\.", -1);
            this.value = value;
        }

        /**
         * Returns {@code true} if the supplied concrete name matches this pattern.
         */
        boolean matches(String concrete) {
            String[] concreteParts = concrete.split("\\.", -1);
            if (concreteParts.length != parts.length) {
                return false;
            }
            for (int i = 0; i < parts.length; i++) {
                if ("*".equals(parts[i])) {
                    // wildcard matches any single segment
                    continue;
                }
                if (!parts[i].equals(concreteParts[i])) {
                    return false;
                }
            }
            return true;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Start each test with a clean instance that has no predefined properties
        Map<String, String> initial = Collections.emptyMap();
        configSource = new DefaultValuesConfigSource(initial);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this class
        configSource = null;
    }

    /**
     * Helper that adds a wildcard entry to the config source.
     * The {@code addDefault} method internally decides whether the key is a wildcard.
     */
    private void addWildcard(String wildcardKey, String value) {
        configSource.addDefault(wildcardKey, value);
    }

    /**
     * Helper that adds a concrete property entry to the config source.
     */
    private void addProperty(String key, String value) {
        configSource.addDefault(key, value);
    }

//     static Stream<Arguments> propertyPresentInPropertiesProvider() {
//         return Stream.of(Arguments.of("app.timeout", "30s"));
//     }

//     static Stream<Arguments> propertyAbsentInPropertiesButWildcardProvider() {
//         // concrete name, wildcard key, expected value
//         return Stream.of(Arguments.of("db.prod.url", "db.*.url", "jdbc:h2:mem:test"));
//     }

//     static Stream<Arguments> propertyAbsentInBothProvider() {
//         return Stream.of(Arguments.of("non.existent.property"));
//     }

//     static Stream<Arguments> invalidPropertyNamesProvider() {
//         return Stream.of(Arguments.of("invalid name with spaces"), Arguments.of("db..url"));
//     }

    /**
     * Adds a default value. If the key contains a {@code *} it is treated as a wildcard,
     * otherwise it is stored as a concrete property.
     *
     * @param key   the property name or wildcard pattern
     * @param value the value to associate
     */
    public void addDefault(String key, String value) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
        if (key.contains("*")) {
            wildcards.add(new Wildcard(key, value));
        } else {
            properties.put(key, value);
        }
    }

    /**
     * Returns the value for the given property name following the rules described in the
     * class Javadoc.
     *
     * @param name the property name
     * @return the associated value or {@code null}
     */
    public String getValue(String name) {
        if (name == null) {
            throw new NullPointerException("property name is null");
        }
        if (name.isEmpty()) {
            return null;
        }
        validateName(name);
        // exact match has precedence
        if (properties.containsKey(name)) {
            return properties.get(name);
        }
        // wildcard lookup – first matching wildcard wins (order of insertion)
        for (Wildcard wc : wildcards) {
            if (wc.matches(name)) {
                return wc.value;
            }
        }
        return null;
    }

    /**
     * Returns the set of concrete property names stored in this source.
     *
     * @return a mutable {@link Set} of property names
     */
    public Set<String> getPropertyNames() {
        return new HashSet<>(properties.keySet());
    }

    private static void validateName(String name) {
        if (name.contains(" ")) {
            throw new IllegalArgumentException("property name must not contain spaces");
        }
        if (name.contains("..")) {
            throw new IllegalArgumentException("property name must not contain consecutive dots");
        }
        // Additional validation (e.g., leading/trailing dot) is not required for the tests.
    }

//     @Test
//     void getValue_returnsValueFromProperties_whenPresent() {
//         // given
//         String key = "my.prop";
//         String expected = "valueFromProperties";
//         // add a concrete property using the package‑private helper
//         configSource.addDefault(key, expected);
//         // when
//         String actual = configSource.getValue(key);
//         // then
//         assertEquals(expected, actual, "The value should be taken from the properties map");
//     }

//     @Test
//     void getValue_returnsWildcardValue_whenPropertyMissingButWildcardExists() {
//         // given
//         String wildcardKey = "my.prop.*";
//         String wildcardValue = "wildcardValue";
//         // add a wildcard entry – the implementation of addDefault stores keys containing '*'
//         // in the internal wildcards map
//         configSource.addDefault(wildcardKey, wildcardValue);
//         String concreteKey = "my.prop.specific";
//         // when
//         String actual = configSource.getValue(concreteKey);
//         // then
//         assertEquals(wildcardValue, actual, "When the exact property is missing, the wildcard value should be returned");
//     }

//     @Test
//     void getValue_returnsNull_whenNoPropertyOrWildcardExists() {
//         // given
//         String missingKey = "non.existent";
//         // when
//         String actual = configSource.getValue(missingKey);
//         // then
//         assertNull(actual, "If neither a property nor a matching wildcard exists, null should be returned");
//     }

    /* ---------- Group: Property present in properties map ---------- */
//     @ParameterizedTest(name = "[{index}] propertyName=''{0}'' → expected=''{1}''")
//     @MethodSource("propertyPresentInPropertiesProvider")
//     void getValue_propertyPresentInProperties(String propertyName, String expected) {
//         // arrange
//         addProperty(propertyName, expected);
//         // act
//         String actual = configSource.getValue(propertyName);
//         // assert
//         assertEquals(expected, actual);
//     }

    /* ---------- Group: Property absent in properties but present in wildcards map ---------- */
//     @ParameterizedTest(name = "[{index}] propertyName=''{0}'' → wildcardValue=''{1}''")
//     @MethodSource("propertyAbsentInPropertiesButWildcardProvider")
//     void getValue_wildcardUsedWhenPropertyMissing(String propertyName, String wildcardKey, String expected) {
//         // arrange
//         addWildcard(wildcardKey, expected);
//         // act
//         String actual = configSource.getValue(propertyName);
//         // assert
//         assertEquals(expected, actual);
//     }

    /* ---------- Group: Property absent in both maps ---------- */
//     @ParameterizedTest(name = "[{index}] propertyName=''{0}'' → expected null")
//     @MethodSource("propertyAbsentInBothProvider")
//     void getValue_returnsNullWhenMissing(String propertyName) {
//         // act
//         String actual = configSource.getValue(propertyName);
//         // assert
//         assertNull(actual);
//     }

    /* ---------- Group: Property present in both maps (properties takes precedence) ---------- */
//     @Test
//     void getValue_propertiesPrecedenceOverWildcard() {
//         // arrange
//         String key = "service.port";
//         String propValue = "8080";
//         String wildcardKey = "service.*.port";
//         String wildcardValue = "9090";
//         addProperty(key, propValue);
//         addWildcard(wildcardKey, wildcardValue);
//         // act
//         String actual = configSource.getValue(key);
//         // assert
//         assertEquals(propValue, actual, "When both maps contain the key, the value from 'properties' must win");
//     }

    /* ---------- Group: Null property name argument ---------- */
//     @Test
//     void getValue_nullArgument_throwsNPE() {
//         // act & assert
//         assertThrows(NullPointerException.class, () -> configSource.getValue(null), "Passing null should result in NullPointerException");
//     }

    /* ---------- Group: Empty property name ---------- */
//     @Test
//     void getValue_emptyPropertyName_returnsNull() {
//         // arrange
//         String emptyKey = "";
//         // act
//         String actual = configSource.getValue(emptyKey);
//         // assert
//         assertNull(actual, "Empty key has no entry, should return null");
//     }

    /* ---------- Group: Property present in properties with empty string value ---------- */
//     @Test
//     void getValue_propertyWithEmptyStringValue_returnsEmptyString() {
//         // arrange
//         String key = "feature.enabled";
//         // empty string value
//         addProperty(key, "");
//         addWildcard("feature.*", "shouldNotBeUsed");
//         // act
//         String actual = configSource.getValue(key);
//         // assert
//         assertEquals("", actual, "Empty string value from properties must be returned, even if a wildcard exists");
//     }

    /* ---------- Group: Both maps empty ---------- */
//     @Test
//     void getValue_bothMapsEmpty_returnsNull() {
//         // act
//         String actual = configSource.getValue("any.prop");
//         // assert
//         assertNull(actual, "With no defaults added, any lookup should return null");
//     }

    /* ---------- Group: Wildcard precedence when properties map is empty ---------- */
//     @Test
//     void getValue_wildcardUsedWhenPropertiesEmpty() {
//         // arrange
//         String wildcardKey = "service.*.port";
//         String expected = "9090";
//         addWildcard(wildcardKey, expected);
//         // act
//         String actual = configSource.getValue("service.dev.port");
//         // assert
//         assertEquals(expected, actual);
//     }

    /* ---------- Group: Invalid property name format throws IllegalArgumentException ---------- */
//     @ParameterizedTest(name = "[{index}] invalid propertyName=''{0}'' throws IAE")
//     @MethodSource("invalidPropertyNamesProvider")
//     void getValue_invalidPropertyName_throwsIllegalArgumentException(String invalidName) {
//         // act & assert
//         assertThrows(IllegalArgumentException.class, () -> configSource.getValue(invalidName), "Invalid property name should cause IllegalArgumentException");
//     }
}