package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import org.eclipse.microprofile.config.spi.Converter;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_6_Test {

    /**
     * Converter for {@link EnumKey}.
     */
//     static class EnumKeyConverter implements Converter<EnumKey> {

//         @Override
//         public EnumKey convert(String value) {
//             // The test expects case‑insensitive conversion.
//             return EnumKey.valueOf(value.toUpperCase());
//         }
    }

    /**
     * CollectionFactory that throws a RuntimeException – the exception must propagate.
     */
    static class FailingFactory implements IntFunction<List<Integer>> {

        @Override
        public List<Integer> apply(int value) {
            throw new RuntimeException("Factory failure");
        }
    }

    /**
     * Missing key converter – expect IllegalArgumentException from {@code requireConverter}.
     */
    static class NoConverterKey {
    }

    /**
     * Missing value converter – expect IllegalArgumentException.
     */
    static class NoConverterValue {
    }

    /**
     * Collection factory returns {@code null} – NPE when adding a value.
     */
    static class NullReturningFactory implements IntFunction<List<Integer>> {

        @Override
        public List<Integer> apply(int value) {
            return null;
        }
    }

    /**
     * Collection factory returns an unmodifiable collection – adding a value should
     * raise {@code UnsupportedOperationException}.
     */
    static class UnmodifiableListFactory implements IntFunction<List<String>> {

        @Override
        public List<String> apply(int value) {
            return Collections.unmodifiableList(new ArrayList<>());
        }
    }

    /**
     * Key converter returns {@code null} – inserting a null key must cause NPE.
     */
    static class NullKeyConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            // deliberately return null
            return null;
        }
    }

    /**
     * Helper method to create a simple source map for the builder.
     */
    private static Map<String, String> config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    /**
     * Verify that a map of collections is correctly built when the underlying
     * configuration contains entries for several keys.
     */
    @Test
    void getOptionalValues_mapOfCollections_present() {
        // Arrange: two keys, each with a comma‑separated list of integers.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.first", "1,2,3"), config("my.map.second", "4,5")).build();
        // Act: request the map of collections.
        Optional<Map<String, ArrayList<Integer>>> optional = config.getOptionalValues("my.map", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        // Assert: the optional is present and contains the expected mapping.
        assertTrue(optional.isPresent(), "Optional should be present when the map exists");
        Map<String, ArrayList<Integer>> result = optional.get();
        assertEquals(2, result.size(), "Map should contain two keys");
        assertEquals(List.of(1, 2, 3), result.get("first"), "Values for key 'first' are not as expected");
        assertEquals(List.of(4, 5), result.get("second"), "Values for key 'second' are not as expected");
    }

    /**
     * Verify that an empty {@link Optional} is returned when the requested map
     * prefix does not exist in the configuration.
     */
    @Test
    void getOptionalValues_mapOfCollections_absent() {
        // Arrange: configuration without any entries that start with the requested prefix.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("unrelated.prop", "value")).build();
        // Act: request a map that is not present.
        Optional<Map<String, ArrayList<Integer>>> optional = config.getOptionalValues("missing.map", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        // Assert: the optional must be empty.
        assertFalse(optional.isPresent(), "Optional should be empty when the map is absent");
    }

    /**
     * Successful map retrieval with default factories (same scenario as the
     * first group in the JSON matrix).
     */
    @Test
    void successfulMapRetrievalWithDefaultFactories() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings.timeout", "30,60"), config("app.settings.retries", "3,5")).build();
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues("app.settings", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        assertTrue(opt.isPresent());
        Map<String, ArrayList<Integer>> map = opt.get();
        assertEquals(List.of(30, 60), map.get("timeout"));
        assertEquals(List.of(3, 5), map.get("retries"));
    }

    /**
     * Property not present – should return {@code Optional.empty()}.
     */
    @Test
    void propertyNotPresent_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "true")).build();
        Optional<Map<String, ArrayList<Boolean>>> opt = config.getOptionalValues("non.existent.property", String.class, Boolean.class, (IntFunction<ArrayList<Boolean>>) size -> new ArrayList<>());
        assertFalse(opt.isPresent());
    }

    /**
     * Key conversion failure – using {@code LocalDate} which has no built‑in
     * converter for the test key format.
     */
    @Test
    void keyConversionFailure_throwsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.invalidKeys.2021-13-01", "value")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("app.invalidKeys", java.time.LocalDate.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
    }

    /**
     * Value conversion failure – non‑numeric value for {@code Integer}.
     */
    @Test
    void valueConversionFailure_throwsNumberFormatException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.invalidValues.key", "notANumber")).build();
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("app.invalidValues", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>()));
    }

    /**
     * Null arguments validation – each argument must cause NPE.
     */
    @Test
    void nullArguments_validation() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        // name null
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues(null, String.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
        // keyClass null
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("app.settings", null, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
        // valueClass null
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("app.settings", String.class, null, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
        // collectionFactory null
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("app.settings", String.class, String.class, null));
    }

    /**
     * Empty collection handling – property exists but resolves to an empty map.
     */
    @Test
    void emptyCollectionHandling_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.emptyMap", "")).build();
        Optional<Map<String, ArrayList<String>>> opt = config.getOptionalValues("app.emptyMap", String.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>());
        assertFalse(opt.isPresent(), "Empty map should result in Optional.empty()");
    }

    /**
     * Multiple values for same key aggregation – values must be accumulated
     * in the same collection preserving order.
     */
    @Test
    void multipleValuesForSameKey_aggregationPreservesOrder() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.multiple.service", "10"), config("app.multiple.service", "20")).build();
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues("app.multiple", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        assertTrue(opt.isPresent());
        List<Integer> values = opt.get().get("service");
        assertEquals(List.of(10, 20), values, "Values must be aggregated in order");
    }

    /**
     * Custom collection type (LinkedHashSet) preserves insertion order.
     */
    @Test
    void customCollectionLinkedHashSet_preservesInsertionOrder() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ordered.colors", "red,green,blue")).build();
        Optional<Map<String, LinkedHashSet<String>>> opt = config.getOptionalValues("app.ordered", String.class, String.class, (IntFunction<LinkedHashSet<String>>) size -> new LinkedHashSet<>());
        assertTrue(opt.isPresent());
        LinkedHashSet<String> set = opt.get().get("colors");
        assertEquals(List.of("red", "green", "blue"), new ArrayList<>(set));
    }

    /**
     * Empty property name – should be treated as absent.
     */
    @Test
    void emptyPropertyName_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("", "1,2,3")).build();
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues("", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        assertFalse(opt.isPresent());
    }

    /**
     * Whitespace‑only property name – also treated as absent.
     */
    @Test
    void whitespaceOnlyPropertyName_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("   ", "true")).build();
        Optional<Map<String, ArrayList<Boolean>>> opt = config.getOptionalValues("   ", String.class, Boolean.class, (IntFunction<ArrayList<Boolean>>) size -> new ArrayList<>());
        assertFalse(opt.isPresent());
    }

    @Test
    void enumKeyConversion_successful() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.enums.FIRST", "alpha,beta"), config("app.enums.SECOND", "gamma")).withConverters(new EnumKeyConverter()).build();
        Optional<Map<EnumKey, ArrayList<String>>> opt = config.getOptionalValues("app.enums", EnumKey.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>());
        assertTrue(opt.isPresent());
        Map<EnumKey, ArrayList<String>> map = opt.get();
        assertEquals(List.of("alpha", "beta"), map.get(EnumKey.FIRST));
        assertEquals(List.of("gamma"), map.get(EnumKey.SECOND));
    }

    /**
     * Value conversion using {@code java.time.Duration}.
     */
    @Test
    void durationValueConversion_successful() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeouts.read", "PT5S,PT10S")).build();
        Optional<Map<String, ArrayList<Duration>>> opt = config.getOptionalValues("app.timeouts", String.class, Duration.class, (IntFunction<ArrayList<Duration>>) size -> new ArrayList<>());
        assertTrue(opt.isPresent());
        List<Duration> durations = opt.get().get("read");
        assertEquals(List.of(Duration.ofSeconds(5), Duration.ofSeconds(10)), durations);
    }

    @Test
    void collectionFactoryThrowsRuntimeException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.failure.key", "1")).build();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("app.failure", String.class, Integer.class, new FailingFactory()));
    }

    /**
     * Malformed map syntax – missing ‘=’ leads to ConfigException.
     */
    @Test
    void malformedMapSyntax_throwsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.malformed", "justAStringWithoutEquals")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("app.malformed", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>()));
    }

    /**
     * Isolation of collections per map entry – each key gets its own collection instance.
     */
    @Test
    void isolationOfCollections_perEntry() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.isolation.one", "1,2"), config("app.isolation.two", "3")).build();
        Optional<Map<String, ArrayList<Integer>>> opt = config.getOptionalValues("app.isolation", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>());
        assertTrue(opt.isPresent());
        Map<String, ArrayList<Integer>> map = opt.get();
        ArrayList<Integer> first = map.get("one");
        ArrayList<Integer> second = map.get("two");
        assertNotSame(first, second, "Collections must be distinct instances");
        first.add(99);
        assertFalse(second.contains(99), "Modifying one collection must not affect the other");
    }

    @Test
    void missingKeyConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.missingKeyConverter.someKey", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.missingKeyConverter", NoConverterKey.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
    }

    @Test
    void missingValueConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.missingValueConverter.key", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.missingValueConverter", String.class, NoConverterValue.class, (IntFunction<ArrayList<NoConverterValue>>) size -> new ArrayList<>()));
    }

    @Test
    void collectionFactoryReturnsNull_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.nullCollectionFactory.key", "1")).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.nullCollectionFactory", String.class, Integer.class, new NullReturningFactory()));
    }

    @Test
    void unmodifiableCollectionFactory_throwsUnsupportedOperationException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.unmodifiableCollection.key", "a")).build();
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("app.unmodifiableCollection", String.class, String.class, new UnmodifiableListFactory()));
    }

    @Test
    void keyConverterReturnsNull_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.nullKey.someKey", "value")).withConverters(new NullKeyConverter()).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.nullKey", String.class, String.class, (IntFunction<ArrayList<String>>) size -> new ArrayList<>()));
    }

    /**
     * Empty map key syntax error – key part before ‘=’ is missing.
     */
    @Test
    void emptyMapKeySyntaxError_throwsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.emptyKey", "=42")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("app.emptyKey", String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>()));
    }
}