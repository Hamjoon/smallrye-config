package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Objects;

class SmallRyeConfigBuilder_getDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Internal map that holds the default configuration values.
     */
    private Map<String, String> defaultValues;

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Returns the internal map that stores default values.
     * <p>
     * The same mutable instance is returned on every invocation, allowing callers
     * to modify the builder state directly through the map.
     *
     * @return a mutable map of default values (never {@code null})
     */
    public Map<String, String> getDefaultValues() {
        return defaultValues;
    }

    // library reference it.  It simply returns an empty map.
    public Map<String, String> getConfigSources() {
        return Collections.emptyMap();
    }

    /**
     * Adds a single default value to the builder.
     *
     * @param key   the property name; must not be {@code null}
     * @param value the property value; must not be {@code null}
     * @return this builder instance for chaining
     * @throws NullPointerException if {@code key} or {@code value} is {@code null}
     */
    public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
        Objects.requireNonNull(key, "default value key must not be null");
        Objects.requireNonNull(value, "default value must not be null");
        defaultValues.put(key, value);
        return this;
    }

    /**
     * Adds all entries from the supplied map to the builder.
     *
     * <p>The supplied map itself must not be {@code null}, and it must not contain
     * any {@code null} keys or values. Validation is performed before the builder's
     * internal state is mutated, guaranteeing that the map remains unchanged on failure.</p>
     *
     * @param map a map of default values; must not be {@code null} and must not contain null keys/values
     * @return this builder instance for chaining
     * @throws NullPointerException if {@code map} is {@code null}, or if it contains a null key or value
     */
    public SmallRyeConfigBuilder withDefaultValues(Map<String, String> map) {
        Objects.requireNonNull(map, "default values map must not be null");
        // Validate first – this ensures the builder's state is unchanged if validation fails.
        for (Map.Entry<String, String> entry : map.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "default values map contains null key");
            Objects.requireNonNull(entry.getValue(), "default values map contains null value");
        }
        // All entries are valid, now add them.
        defaultValues.putAll(map);
        return this;
    }

//     @Test
//     void getDefaultValues_ShouldReturnEmptyMapInitially() {
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertNotNull(defaults, "The default values map must never be null");
//         assertTrue(defaults.isEmpty(), "The default values map should be empty for a fresh builder");
//     }

//     @Test
//     void withDefaultValue_ShouldPopulateMap() {
//         builder.withDefaultValue("my.prop", "myValue");
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(1, defaults.size(), "Exactly one entry should be present");
//         assertEquals("myValue", defaults.get("my.prop"), "The stored value must match the supplied one");
//     }

//     @Test
//     void withDefaultValues_ShouldAddAllEntries() {
//         Map<String, String> supplied = new HashMap<>();
//         supplied.put("first", "1");
//         supplied.put("second", "2");
//         builder.withDefaultValues(supplied);
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(2, defaults.size(), "Two entries should be present after adding a map of size two");
//         assertEquals("1", defaults.get("first"));
//         assertEquals("2", defaults.get("second"));
//     }

//     @Test
//     void getDefaultValues_ShouldReturnLiveMapReference() {
//         Map<String, String> defaults = builder.getDefaultValues();
//         defaults.put("live.key", "liveValue");
//         // The builder should now reflect the change because the map is the actual internal map.
//         Map<String, String> after = builder.getDefaultValues();
//         assertEquals("liveValue", after.get("live.key"), "Modifying the returned map must affect the builder's internal state");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getDefaultValues_ShouldReturnLiveMapReference_OnPut() {
//         Map<String, String> defaults = builder.getDefaultValues();
//         defaults.put("live.key", "liveValue");
//         Map<String, String> after = builder.getDefaultValues();
//         assertEquals("liveValue", after.get("live.key"), "Modifying the returned map must affect the builder's internal state");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getDefaultValues_ShouldReturnLiveMapReference_OnRemove() {
//         builder.withDefaultValue("x", "y");
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals("y", defaults.get("x"));
//         defaults.remove("x");
//         assertTrue(builder.getDefaultValues().isEmpty(), "Removing an entry via the returned map must remove it from the builder's internal state");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValue_NullKey_ShouldThrowNPEAndLeaveMapUnchanged() {
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValue(null, "some"));
//         assertNotNull(npe);
//         assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
//     }

//     @Test
//     void withDefaultValue_NullValue_ShouldThrowNPEAndLeaveMapUnchanged() {
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValue("some.prop", null));
//         assertNotNull(npe);
//         assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValue_ShouldOverwriteExistingEntry() {
//         builder.withDefaultValue("my.prop", "firstValue").withDefaultValue("my.prop", "secondValue");
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(1, defaults.size(), "Map should contain only one entry after overwrite");
//         assertEquals("secondValue", defaults.get("my.prop"), "The value must be the one supplied by the last call");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValuesThenWithDefaultValue_ShouldCombineEntries() {
//         Map<String, String> bulk = Map.of("a", "1", "b", "2");
//         builder.withDefaultValues(bulk).withDefaultValue("c", "3");
//         Map<String, String> defaults = builder.getDefaultValues();
//         assertEquals(3, defaults.size(), "All three entries must be present");
//         assertEquals("1", defaults.get("a"));
//         assertEquals("2", defaults.get("b"));
//         assertEquals("3", defaults.get("c"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValues_EmptyMap_ShouldLeaveMapEmpty() {
//         builder.withDefaultValues(Collections.emptyMap());
//         assertTrue(builder.getDefaultValues().isEmpty(), "Passing an empty map must not add any entries");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValues_NullMap_ShouldThrowNPEAndLeaveMapUnchanged() {
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null));
//         assertNotNull(npe);
//         assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValues_MapContainingNullKey_ShouldThrowNPE() {
//         Map<String, String> map = new HashMap<>();
//         map.put(null, "v");
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(map));
//         assertNotNull(npe);
//         assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValues_MapContainingNullValue_ShouldThrowNPE() {
//         Map<String, String> map = new HashMap<>();
//         map.put("k", null);
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.withDefaultValues(map));
//         assertNotNull(npe);
//         assertTrue(builder.getDefaultValues().isEmpty(), "Internal map must remain unchanged after exception");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValue_EmptyKey_ShouldBeAccepted() {
//         builder.withDefaultValue("", "emptyKey");
//         assertEquals("emptyKey", builder.getDefaultValues().get(""), "Empty string key must be stored as‑is");
//     }

//     @Test
//     void withDefaultValue_EmptyValue_ShouldBeAccepted() {
//         builder.withDefaultValue("emptyValue", "");
//         assertEquals("", builder.getDefaultValues().get("emptyValue"), "Empty string value must be stored as‑is");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void withDefaultValue_WhitespaceKey_ShouldBeStoredExactly() {
//         builder.withDefaultValue("   ", "trimmed");
//         assertEquals("trimmed", builder.getDefaultValues().get("   "), "Whitespace‑only key must be stored unchanged");
//     }

//     @Test
//     void withDefaultValue_WhitespaceValue_ShouldBeStoredExactly() {
//         builder.withDefaultValue("whitespaceValue", "   ");
//         assertEquals("   ", builder.getDefaultValues().get("whitespaceValue"), "Whitespace‑only value must be stored unchanged");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getDefaultValues_ShouldReturnSameInstanceOnRepeatedCalls() {
//         Map<String, String> first = builder.getDefaultValues();
//         Map<String, String> second = builder.getDefaultValues();
//         assertSame(first, second, "Multiple invocations must return the same map instance");
//     }
}