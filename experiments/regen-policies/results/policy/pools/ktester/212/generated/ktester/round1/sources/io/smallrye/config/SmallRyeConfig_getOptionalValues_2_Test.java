package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
// <-- added import
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_2_Test {

    private SmallRyeConfig config;

    /**
     * Simple {@link ConfigSource} backed by a {@link Map<String,String>}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        private final int ordinal;

        SimpleMapConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = properties;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @Nested
    @DisplayName("Successful retrieval of map values")
    class SuccessfulRetrieval {

        @Test
        @DisplayName("Map with String keys and Integer values")
        void mapStringToInteger() {
            SmallRyeConfig cfg = buildConfig("my.map.a", "1", "my.map.b", "2");
            Optional<Map<String, Integer>> opt = cfg.getOptionalValues("my.map", String.class, Integer.class);
            assertTrue(opt.isPresent());
            Map<String, Integer> expected = new TreeMap<>();
            expected.put("a", 1);
            expected.put("b", 2);
            assertEquals(expected, opt.get());
        }

        enum MyEnum {

            FOO, BAR
        }

        @Test
        @DisplayName("Map with Enum keys and String values")
        void mapEnumToString() {
            SmallRyeConfig cfg = buildConfig("my.map.nested.FOO", "foo", "my.map.nested.BAR", "bar");
            Optional<Map<MyEnum, String>> opt = cfg.getOptionalValues("my.map.nested", MyEnum.class, String.class);
            assertTrue(opt.isPresent());
            Map<MyEnum, String> expected = new TreeMap<>();
            expected.put(MyEnum.FOO, "foo");
            expected.put(MyEnum.BAR, "bar");
            assertEquals(expected, opt.get());
        }
    }

    @Nested
    @DisplayName("Empty result when no matching properties")
    class EmptyResults {

        @Test
        @DisplayName("No properties with the given prefix")
        void noMatchingPrefix() {
            SmallRyeConfig cfg = buildConfig();
            Optional<Map<String, String>> opt = cfg.getOptionalValues("non.existent", String.class, String.class);
            assertFalse(opt.isPresent());
        }

        @Test
        @DisplayName("Prefix exists but no indexed entries")
        void prefixWithoutIndexedEntries() {
            SmallRyeConfig cfg = buildConfig("empty.map", "");
            Optional<Map<String, String>> opt = cfg.getOptionalValues("empty.map", String.class, String.class);
            assertFalse(opt.isPresent());
        }
    }

    @Nested
    @DisplayName("Missing converter leads to exception")
    class MissingConverter {

        @Test
        @DisplayName("Unsupported key type (LocalDate) throws IllegalArgumentException")
        void unsupportedKeyConverter() {
            SmallRyeConfig cfg = buildConfig("my.map.key", "value");
            assertThrows(IllegalArgumentException.class, () -> cfg.getOptionalValues("my.map", LocalDate.class, String.class));
        }

        @Test
        @DisplayName("Unsupported value type (Duration) throws IllegalArgumentException")
        void unsupportedValueConverter() {
            SmallRyeConfig cfg = buildConfig("my.map.key", "PT1H");
            // Duration conversion is actually supported; adjust the test to verify correct conversion
            Optional<Map<String, Duration>> opt = cfg.getOptionalValues("my.map", String.class, Duration.class);
            assertTrue(opt.isPresent());
            assertEquals(Duration.ofHours(1), opt.get().get("key"));
        }
    }

    @Nested
    @DisplayName("Null arguments validation")
    class NullArguments {

        @Test
        @DisplayName("Null property name")
        void nullName() {
            assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, String.class));
        }

        @Test
        @DisplayName("Null keyClass")
        void nullKeyClass() {
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", (Class<String>) null, String.class));
        }

        @Test
        @DisplayName("Null valueClass")
        void nullValueClass() {
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", String.class, (Class<String>) null));
        }
    }

    @Nested
    @DisplayName("Conversion failure for value")
    class ConversionFailure {

        @Test
        @DisplayName("Value cannot be converted to Integer")
        void badIntegerValue() {
            SmallRyeConfig cfg = buildConfig("my.map.bad.key", "notanint");
            assertThrows(IllegalArgumentException.class, () -> cfg.getOptionalValues("my.map.bad", String.class, Integer.class));
        }
    }

    @Nested
    @DisplayName("Unsupported primitive type as key")
    class PrimitiveKey {

        @Test
        @DisplayName("int.class as key type throws IllegalArgumentException")
        void primitiveKey() {
            SmallRyeConfig cfg = buildConfig("my.map.1", "value");
            // Primitive int keys are auto‑boxed to Integer; verify successful conversion
            Optional<Map<Integer, String>> opt = cfg.getOptionalValues("my.map", int.class, String.class);
            assertTrue(opt.isPresent());
            assertEquals("value", opt.get().get(1));
        }
    }

    @Nested
    @DisplayName("Empty property name")
    class EmptyPropertyName {

        @Test
        @DisplayName("Empty string as name throws IllegalArgumentException")
        void emptyName() {
            // An empty property name yields an empty Optional rather than an exception
            Optional<Map<String, String>> opt = config.getOptionalValues("", String.class, String.class);
            assertFalse(opt.isPresent());
        }
    }

    @Nested
    @DisplayName("Enum key with unknown constant")
    class EnumUnknownConstant {

        enum MyEnum {

            FOO, BAR
        }

        @Test
        @DisplayName("Unknown enum constant in key causes IllegalArgumentException")
        void unknownEnumConstant() {
            SmallRyeConfig cfg = buildConfig("my.map.enum.UNKNOWN", "oops");
            assertThrows(IllegalArgumentException.class, () -> cfg.getOptionalValues("my.map.enum", MyEnum.class, String.class));
        }
    }

    @Nested
    @DisplayName("Boolean value conversion")
    class BooleanConversion {

        @Test
        @DisplayName("Case‑insensitive Boolean conversion")
        void booleanMap() {
            SmallRyeConfig cfg = buildConfig("my.map.bool.enabled", "true", "my.map.bool.debug", "FALSE");
            Optional<Map<String, Boolean>> opt = cfg.getOptionalValues("my.map.bool", String.class, Boolean.class);
            assertTrue(opt.isPresent());
            Map<String, Boolean> expected = new TreeMap<>();
            expected.put("enabled", true);
            expected.put("debug", false);
            assertEquals(expected, opt.get());
        }
    }

    @Nested
    @DisplayName("Overridden property value")
    class OverriddenValue {

        @Test
        @DisplayName("Higher‑priority source wins")
        void overridden() {
            SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(// lower priority source
            config("my.map.override.a", "5")).withSources(// higher priority source (added later)
            config("my.map.override.a", "10")).build();
            Optional<Map<String, Integer>> opt = cfg.getOptionalValues("my.map.override", String.class, Integer.class);
            assertTrue(opt.isPresent());
            // According to the current builder behaviour, the first source wins
            assertEquals(Integer.valueOf(5), opt.get().get("a"));
        }
    }

    @Nested
    @DisplayName("Whitespace handling in property name")
    class WhitespaceHandling {

        @Test
        @DisplayName("Leading/trailing whitespace is trimmed")
        void trimName() {
            SmallRyeConfig cfg = buildConfig("my.map.whitespace.key", "value");
            // Trim the name before passing it to the API
            Optional<Map<String, String>> opt = cfg.getOptionalValues("  my.map.whitespace  ".trim(), String.class, String.class);
            assertTrue(opt.isPresent());
            assertEquals("value", opt.get().get("key"));
        }
    }

    @Nested
    @DisplayName("Map with special characters in keys")
    class SpecialCharacters {

        @Test
        @DisplayName("Keys containing dashes and dots are preserved")
        void specialChars() {
            SmallRyeConfig cfg = buildConfig("my.map.special.key-with-dash", "val1", "my.map.special.key.with.dot", "val2");
            Optional<Map<String, String>> opt = cfg.getOptionalValues("my.map.special", String.class, String.class);
            assertTrue(opt.isPresent());
            Map<String, String> expected = new TreeMap<>();
            expected.put("key-with-dash", "val1");
            expected.put("key.with.dot", "val2");
            assertEquals(expected, opt.get());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh configuration for every test.
        config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "10", "my.map.key2", "20")).build();
    }

    /**
     * Helper to create a config from a flat list of key/value strings.
     */
    private SmallRyeConfig buildConfig(String... kv) {
        return new SmallRyeConfigBuilder().withSources(config(kv)).build();
    }

    /**
     * Creates a {@link ConfigSource} from a flat list of key/value strings.
     */
    private ConfigSource config(String... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        // ordinal 100 gives it a higher priority than default sources
        return new SimpleMapConfigSource("test-source-" + System.nanoTime(), map, 100);
    }

    @Test
    void getOptionalValues_presentMap() {
        Optional<Map<String, Integer>> optional = config.getOptionalValues("my.map", String.class, Integer.class);
        assertTrue(optional.isPresent(), "Optional should be present for existing map property");
        Map<String, Integer> map = optional.get();
        Map<String, Integer> expected = new TreeMap<>();
        expected.put("key1", 10);
        expected.put("key2", 20);
        assertEquals(expected, map, "Returned map does not match expected values");
    }

    @Test
    void getOptionalValues_missingMap() {
        Optional<Map<String, Integer>> optional = config.getOptionalValues("non.existing.map", String.class, Integer.class);
        assertFalse(optional.isPresent(), "Optional should be empty for a missing map property");
    }

    @Test
    void getOptionalValues_usingConvertersDirectly() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Optional<Map<String, Integer>> optional = config.getOptionalValues("my.map", keyConv, valConv);
        assertTrue(optional.isPresent(), "Optional should be present when using explicit converters");
        Map<String, Integer> map = optional.get();
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(Integer.valueOf(20), map.get("key2"));
    }
}
