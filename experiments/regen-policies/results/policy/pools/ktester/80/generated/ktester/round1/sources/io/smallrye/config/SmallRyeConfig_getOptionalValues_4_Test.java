package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import org.eclipse.microprofile.config.spi.ConfigException;

// added import
@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_4_Test {

    /**
     * A minimal {@link ConfigSource} that returns {@code null} for a single key.
     */
    private static class NullValueConfigSource implements ConfigSource {

        private final String key;

        NullValueConfigSource(String key) {
            this.key = key;
        }

        @Override
        public Map<String, String> getProperties() {
            // Returning a map with a null value satisfies the ConfigSource contract.
            return Collections.singletonMap(key, null);
        }

        @Override
        public String getValue(String propertyName) {
            return key.equals(propertyName) ? null : null;
        }

        @Override
        public String getName() {
            return "NullValueConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.singleton(key);
        }
    }

    @Nested
    @DisplayName("Standard behaviour")
    class StandardBehaviour {

        static Stream<Arguments> standardCases() {
            return Stream.of(// happy path – two key/value pairs, identity converters
            Arguments.of("app.settings", (Converter<String>) String::trim, (Converter<Object>) (Converter) String::trim, "host=localhost,port=8080", Optional.of(Map.of("host", "localhost", "port", "8080")), null, "Property exists and contains a comma‑separated list of key=value pairs."), // missing property – should yield empty Optional
            Arguments.of("missing.property", (Converter<String>) String::trim, (Converter<Object>) (Converter) String::trim, null, Optional.empty(), null, "The requested property name is not defined in any ConfigSource."), // empty raw value – treated as “no value”
            Arguments.of("app.empty", (Converter<String>) String::trim, (Converter<Object>) (Converter) String::trim, "", Optional.empty(), null, "The property is defined but its raw value is an empty string."), // malformed token – missing ‘=’
            Arguments.of("app.malformed", (Converter<String>) String::trim, (Converter<Object>) (Converter) String::trim, "host=localhost,invalidToken", Optional.empty(), ConfigException.class, "A token does not follow the required key=value format."), // value conversion failure – non‑numeric port
            Arguments.of("app.numbers", (Converter<String>) String::trim, (Converter<Object>) (Converter) Integer::parseInt, "host=localhost,port=abc", Optional.empty(), ConfigException.class, "One of the values cannot be converted to Integer."));
        }

        @ParameterizedTest(name = "{6}")
        @MethodSource("standardCases")
        void testStandardCases(String name, Converter<String> keyConverter, Converter<Object> valueConverter, String rawValue, Optional<Map<String, Object>> expectedOptional, Class<? extends Throwable> expectedException, String description) {
            SmallRyeConfig config = buildConfig(name, rawValue);
            if (expectedException != null) {
                assertThrows(expectedException, () -> config.getOptionalValues(name, keyConverter, valueConverter));
            } else {
                Optional<Map<String, Object>> result = config.getOptionalValues(name, keyConverter, valueConverter);
                assertEquals(expectedOptional.isPresent(), result.isPresent(), "Optional presence does not match expectation");
                result.ifPresent(map -> assertEquals(expectedOptional.get(), map, "Parsed map does not match expected values"));
            }
        }

        @Test
        @DisplayName("null property name → NullPointerException")
        void shouldThrowNPEWhenNameIsNull() {
            SmallRyeConfig config = buildConfig("any", "host=localhost");
            Converter<String> keyConverter = s -> s.trim();
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, keyConverter, valueConverter));
        }

        @Test
        @DisplayName("null key converter → IllegalArgumentException")
        void shouldThrowIAEWhenKeyConverterIsNull() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost");
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.settings", (Converter<String>) null, valueConverter));
        }

        @Test
        @DisplayName("null value converter → IllegalArgumentException")
        void shouldThrowIAEWhenValueConverterIsNull() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost");
            Converter<String> keyConverter = s -> s.trim();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.settings", keyConverter, (Converter<String>) null));
        }
    }

    @Nested
    @DisplayName("Additional edge cases")
    class AdditionalEdgeCases {

        static Stream<Arguments> edgeCases() {
            return Stream.of(// duplicate keys – later value wins
            Arguments.of("app.duplicateKeys", (Converter<String>) String::trim, (Converter<String>) String::trim, "host=127.0.0.1,host=192.168.0.1,port=8080", Map.of("host", "192.168.0.1", "port", "8080"), "Duplicate key, last occurrence should overwrite earlier one."), // key converter changes case
            Arguments.of("app.settings", (Converter<String>) s -> s.toUpperCase(), (Converter<String>) String::trim, "host=localhost,port=8080", Map.of("HOST", "localhost", "PORT", "8080"), "Key converter toUpperCase should affect map keys."), // value converter trims spaces
            Arguments.of("app.spacesValues", (Converter<String>) String::trim, (Converter<String>) s -> s.trim(), "host= localhost , port= 8080 ", Map.of("host", "localhost", "port", "8080"), "Values contain surrounding spaces; custom converter trims them."), // whitespace‑only raw value → empty Optional
            Arguments.of("app.whitespaceOnly", (Converter<String>) String::trim, (Converter<String>) String::trim, "   ", Collections.emptyMap(), "Raw property value consists only of whitespace."), // empty value for a key
            Arguments.of("app.emptyValue", (Converter<String>) String::trim, (Converter<String>) String::trim, "host=,port=8080", Map.of("host", "", "port", "8080"), "A key is present with an empty value."), // leading/trailing commas are ignored
            Arguments.of("app.leadingTrailingCommas", (Converter<String>) String::trim, (Converter<String>) String::trim, ",host=localhost,port=8080,", Map.of("host", "localhost", "port", "8080"), "Empty tokens caused by leading/trailing commas are ignored."), // spaces in keys – key converter trims them
            Arguments.of("app.spacesInKey", (Converter<String>) s -> s.trim(), (Converter<String>) String::trim, " host =localhost , port =8080 ", Map.of("host", "localhost", "port", "8080"), "Keys have surrounding spaces; key converter trims them."), // value contains an '=' character – split on first '=' only
            Arguments.of("app.equalsInValue", (Converter<String>) String::trim, (Converter<String>) String::trim, "path=/a=b/c", Map.of("path", "/a=b/c"), "Value part contains an '='; parser preserves remainder."), // missing key before '='
            Arguments.of("app.missingKey", (Converter<String>) String::trim, (Converter<String>) String::trim, "=value", Collections.emptyMap(), "Token lacks a key before the '=', should throw ConfigException."));
        }

        @ParameterizedTest(name = "{5}")
        @MethodSource("edgeCases")
        void testEdgeCases(String name, Converter<String> keyConverter, Converter<String> valueConverter, String rawValue, Map<String, String> expectedMap, String description) {
            SmallRyeConfig config = buildConfig(name, rawValue);
            // The test for the “missingKey” case expects an exception, not a map.
            if (expectedMap.isEmpty() && description.contains("ConfigException")) {
                assertThrows(ConfigException.class, () -> config.getOptionalValues(name, keyConverter, valueConverter), description);
                return;
            }
            Optional<Map<String, String>> result = config.getOptionalValues(name, keyConverter, valueConverter);
            if (rawValue.trim().isEmpty()) {
                // whitespace‑only case – should be empty
                assertTrue(result.isEmpty(), description);
            } else {
                assertTrue(result.isPresent(), description);
                assertEquals(expectedMap, result.get(), description);
            }
        }
    }

    @Nested
    @DisplayName("Exception edge cases")
    class ExceptionEdgeCases {

        @Test
        @DisplayName("empty property name → IllegalArgumentException")
        void shouldThrowIAEForEmptyPropertyName() {
            SmallRyeConfig config = buildConfig("any", "host=localhost");
            Converter<String> keyConverter = s -> s.trim();
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", keyConverter, valueConverter));
        }

        @Test
        @DisplayName("key conversion failure (String->Integer) → ConfigException")
        void shouldWrapKeyConversionFailure() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost,port=8080");
            Converter<Integer> keyConverter = s -> Integer.parseInt(s);
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(ConfigException.class, () -> config.getOptionalValues("app.settings", keyConverter, valueConverter));
        }

        @Test
        @DisplayName("value converter throws runtime exception → ConfigException")
        void shouldWrapRuntimeExceptionFromValueConverter() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost");
            Converter<String> keyConverter = s -> s.trim();
            Converter<String> explodingConverter = s -> {
                throw new IllegalStateException("boom");
            };
            assertThrows(ConfigException.class, () -> config.getOptionalValues("app.settings", keyConverter, explodingConverter));
        }

        @Test
        @DisplayName("key converter returns null → IllegalArgumentException")
        void shouldThrowIAEWhenKeyConverterReturnsNull() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost");
            Converter<String> nullKeyConverter = s -> null;
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.settings", nullKeyConverter, valueConverter));
        }

        @Test
        @DisplayName("value converter returns null → IllegalArgumentException")
        void shouldThrowIAEWhenValueConverterReturnsNull() {
            SmallRyeConfig config = buildConfig("app.settings", "host=localhost");
            Converter<String> keyConverter = s -> s.trim();
            Converter<String> nullValueConverter = s -> null;
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.settings", keyConverter, nullValueConverter));
        }

        @Test
        @DisplayName("null raw value from ConfigSource → NullPointerException")
        void shouldThrowNPEWhenRawValueIsNull() {
            SmallRyeConfig config = buildConfig("app.nullValue", null);
            Converter<String> keyConverter = s -> s.trim();
            Converter<String> valueConverter = s -> s.trim();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.nullValue", keyConverter, valueConverter));
        }
    }

    /**
     * Builds a {@link SmallRyeConfig} containing a single property.
     *
     * @param name  property name
     * @param value raw property value (may be {@code null})
     * @return a ready‑to‑use {@link SmallRyeConfig}
     */
    private SmallRyeConfig buildConfig(String name, String value) {
        // The {@code config(...)} helper creates a KeyValuesConfigSource.
        // It does not accept {@code null} values, therefore we treat {@code null}
        // specially by providing a custom ConfigSource.
        if (value == null) {
            return new SmallRyeConfigBuilder().withSources(new NullValueConfigSource(name)).build();
        }
        return new SmallRyeConfigBuilder().withSources(config(name, value)).build();
    }

    /**
     * Simple {@link ConfigSource} that holds a single key/value pair.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    /**
     * Verify that a map is correctly built from configuration entries that share a common prefix.
     */
    @Test
    void shouldReturnOptionalMapWhenPropertiesExist() {
        // Arrange: create a config source with two map entries under the prefix "my.map"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.foo", "10"), config("my.map.bar", "20")).build();
        // Obtain the required converters from the config instance
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        // Act: invoke the method under test
        Optional<Map<String, Integer>> result = config.getOptionalValues("my.map", keyConverter, valueConverter);
        // Assert: the optional is present and contains the expected map entries
        assertTrue(result.isPresent(), "Optional should be present when matching properties exist");
        Map<String, Integer> map = result.get();
        // The implementation uses a HashMap by default; order is not guaranteed
        Map<String, Integer> expected = new HashMap<>();
        expected.put("foo", 10);
        expected.put("bar", 20);
        assertEquals(expected, map, "Returned map does not match expected values");
    }

    /**
     * Verify that an empty {@link Optional} is returned when no configuration entries match the prefix.
     */
    @Test
    void shouldReturnEmptyOptionalWhenNoPropertiesMatch() {
        // Arrange: a config that does NOT contain any keys with the prefix "missing.map"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.key", "value")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        // Act
        Optional<Map<String, Integer>> result = config.getOptionalValues("missing.map", keyConverter, valueConverter);
        // Assert
        assertFalse(result.isPresent(), "Optional should be empty when no matching properties are found");
    }
}