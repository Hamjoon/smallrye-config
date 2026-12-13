package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

class SmallRyeConfigBuilder_getDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Internal map that holds the default key/value pairs.
     */
    private final Map<String, String> defaultValues = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    /**
     * Returns the map that holds the default values.
     *
     * <p>The returned map is the live internal map, so callers can modify it
     * directly and the builder will see those changes (as required by the tests).
     *
     * @return the internal default‑values map
     */
    public Map<String, String> getDefaultValues() {
        return defaultValues;
    }

    /**
     * Adds a single default value.
     *
     * @param key   the configuration key – must not be {@code null}
     * @param value the configuration value – may be {@code null}
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code key} is {@code null}
     */
    public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
        Objects.requireNonNull(key, "Default key must not be null");
        defaultValues.put(key, value);
        return this;
    }

    /**
     * Adds several default values at once.
     *
     * @param values a map of key/value pairs – must not be {@code null} and must not contain {@code null} keys
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code values} is {@code null} or contains a {@code null} key
     */
    public SmallRyeConfigBuilder withDefaultValues(Map<String, String> values) {
        Objects.requireNonNull(values, "Values map must not be null");
        // Verify that none of the supplied keys are null.
        for (Map.Entry<String, String> entry : values.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "Default key in supplied map must not be null");
        }
        defaultValues.putAll(values);
        return this;
    }

//     @Test
//     void getDefaultValues_shouldReturnEmptyMapWhenNoDefaultsAdded() {
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertNotNull(defaults, "The map returned by getDefaultValues() must not be null");
//         assertTrue(defaults.isEmpty(), "The map should be empty when no defaults have been added");
//     }

//     @Test
//     void getDefaultValues_shouldContainEntryAddedViaWithDefaultValue() {
//         builder.withDefaultValue("my.key", "myValue");
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(1, defaults.size(), "Exactly one entry should be present");
//         assertEquals("myValue", defaults.get("my.key"), "The stored value must match the one supplied");
//     }

//     @Test
//     void getDefaultValues_shouldContainAllEntriesAddedViaWithDefaultValues() {
//         Map<String, String> supplied = new HashMap<>();
//         supplied.put("first", "1");
//         supplied.put("second", "2");
//         builder.withDefaultValues(supplied);
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(supplied.size(), defaults.size(), "All supplied entries should be present");
//         assertEquals(supplied, defaults, "The map returned should be equal to the supplied map");
//     }

//     @Test
//     void getDefaultValues_shouldReturnLiveMapThatCanBeModifiedDirectly() {
//         // Obtain the internal map.
//         Map<String, String> defaults = builder.getDefaultValues();
//         // Directly modify it.
//         defaults.put("direct.key", "directValue");
//         // The builder should now reflect the change.
//         Map<String, String> afterModification = builder.getDefaultValues();
//         assertEquals(1, afterModification.size(), "Modification of the returned map must be reflected");
//         assertEquals("directValue", afterModification.get("direct.key"));
//     }

//     @Test
//     void getDefaultValues_shouldAcceptNullValue() {
//         // The builder should allow a null value (HashMap permits it).
//         builder.withDefaultValue("nullKey", null);
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertTrue(defaults.containsKey("nullKey"), "The map must contain the supplied key");
//         assertNull(defaults.get("nullKey"), "The value associated with the key must be null");
//     }

//     @Test
//     void getDefaultValues_shouldThrowWhenNullKeyIsProvided() {
//         // Null key should result in NullPointerException.
//         assertThrows(NullPointerException.class, () -> builder.withDefaultValue(null, "someValue"), "Providing a null key must result in NullPointerException");
//     }
}