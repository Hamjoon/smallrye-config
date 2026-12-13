package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.Collections;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_Test {

    /**
     * Dummy type for the “custom converter returning null” test.
     */
    static final class Foo {
    }

    /**
     * Dummy type for the “converter throws unexpected RuntimeException” test.
     */
    static final class Bar {
    }

    /**
     * Minimal {@link ConfigSource} implementation used by the tests.
     */
    private static class KeyValuesConfigSource implements ConfigSource {

        private final String name;

        private final Map<String, String> properties;

        private final int ordinal;

        KeyValuesConfigSource(String name, Map<String, String> properties, int ordinal) {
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
    @DisplayName("Successful retrieval of existing property")
    class SuccessfulRetrieval {

        static Stream<Arguments> successfulCases() {
            return Stream.of(Arguments.of("app.timeout", Integer.class, Optional.of(30)), Arguments.of("app.name", String.class, Optional.of("MyApp")), Arguments.of("feature.enabled", Boolean.class, Optional.of(true)));
        }

        @ParameterizedTest(name = "[{index}] name={0}, type={1}")
        @MethodSource("successfulCases")
        void getOptionalValue_returnsConvertedValue(String name, Class<?> type, Optional<?> expected) {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30"), config("app.name", "MyApp"), config("feature.enabled", "true")).build();
            Optional<?> result = config.getOptionalValue(name, type);
            assertEquals(expected, result);
        }
    }

    @Nested
    @DisplayName("Property not present – should return empty Optional")
    class MissingProperty {

        static Stream<Arguments> missingCases() {
            return Stream.of(Arguments.of("non.existent.property", String.class), Arguments.of("missing.int", Integer.class));
        }

        @ParameterizedTest(name = "[{index}] name={0}, type={1}")
        @MethodSource("missingCases")
        void getOptionalValue_returnsEmpty(String name, Class<?> type) {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            Optional<?> opt = config.getOptionalValue(name, type);
            assertNotNull(opt, "Method must never return null");
            assertTrue(opt.isEmpty(), "Optional must be empty for missing property");
        }
    }

    @Nested
    @DisplayName("Conversion failure – should propagate exception")
    class ConversionFailure {

        @Test
        void booleanConversionFailsOnNumericValue() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", Boolean.class), "Converting \"30\" to Boolean must fail with IllegalArgumentException");
        }

        @Test
        void integerConversionFailsOnNonNumericValue() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.port", "abc")).build();
            assertThrows(NumberFormatException.class, () -> config.getOptionalValue("app.port", Integer.class), "Non‑numeric value for Integer conversion must throw NumberFormatException");
        }
    }

    @Nested
    @DisplayName("Invalid arguments – defensive checks")
    class DefensiveChecks {

        @Test
        void nullPropertyNameThrowsNPE() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, String.class));
        }

        @Test
        void nullTargetClassThrowsNPE() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            // Cast null to Class<String> to disambiguate the overloaded method.
            assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.name", (Class<String>) null));
        }

        @Test
        void blankPropertyNameThrowsIAE() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("   ", String.class));
        }
    }

    /**
     * Creates a simple {@link ConfigSource} containing a single key/value pair.
     *
     * @param name  the property name
     * @param value the property value (may be {@code null})
     * @return a {@link ConfigSource}
     */
    private static ConfigSource config(String name, String value) {
        return new KeyValuesConfigSource("testSource", Collections.singletonMap(name, value), 100);
    }

    @Test
    void getOptionalValue_propertyPresent_returnsConvertedValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        Optional<Integer> opt = config.getOptionalValue("my.prop", Integer.class);
        assertTrue(opt.isPresent(), "Optional should be present when the property exists");
        assertEquals(1234, opt.get().intValue());
    }

    @Test
    void getOptionalValue_propertyMissing_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<String> opt = config.getOptionalValue("non.existing", String.class);
        assertNotNull(opt, "Method must never return null");
        assertFalse(opt.isPresent(), "Optional should be empty when the property does not exist");
    }

    @Test
    void getOptionalValue_convertToConfigValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        Optional<ConfigValue> opt = config.getOptionalValue("my.prop", ConfigValue.class);
        assertTrue(opt.isPresent(), "ConfigValue should be present for an existing property");
        ConfigValue cv = opt.get();
        assertEquals("my.prop", cv.getName());
        assertEquals("1234", cv.getValue());
    }

    @Test
    void getOptionalValue_booleanConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.bool", "true")).build();
        Optional<Boolean> opt = config.getOptionalValue("my.bool", Boolean.class);
        assertTrue(opt.isPresent(), "Boolean property should be present");
        assertTrue(opt.get(), "The converted Boolean value must be true");
    }

    @Test
    void getOptionalValue_nullValue_isEmptyOptional() {
        // The builder creates a source that contains a null value – this is a
        // legitimate way to represent “no value” for a key that is present.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.null", null)).build();
        Optional<String> opt = config.getOptionalValue("my.null", String.class);
        // According to the contract, a null raw value results in an empty Optional.
        assertFalse(opt.isPresent(), "Null raw value must lead to an empty Optional");
    }

    @Test
    void getOptionalValue_nameWithLeadingTrailingWhitespaceThrowsIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("  app.timeout  ", Integer.class));
    }

    @Test
    void getOptionalValue_primitiveTargetClassThrowsIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", int.class));
    }

    @Test
    void customConverterReturningNullResultsInEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// returns null
        config("custom.null", "whatever")).withConverter(Foo.class, 0, // returns null
        (Converter<Foo>) value -> null).build();
        Optional<Foo> opt = config.getOptionalValue("custom.null", Foo.class);
        assertTrue(opt.isEmpty(), "Converter that returns null should translate to Optional.empty()");
    }

    @Test
    void emptyStringPropertyValueIsWrappedInOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.prop", "")).build();
        Optional<String> opt = config.getOptionalValue("empty.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("", opt.get(), "Empty raw value must be converted to empty string");
    }

    @Test
    void quotedStringPropertyValueIsUnquoted() {
        // The raw value includes surrounding quotes.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.prop", "\"hello\"")).build();
        Optional<String> opt = config.getOptionalValue("quoted.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get(), "Quotes should be stripped by the unquoted handling");
    }

    @Test
    void higherOrdinalConfigSourceOverridesLowerOne() {
        // lower‑ordinal source (default 100)
        var low = config("override.prop", "low");
        // higher‑ordinal source (ordinal 200)
        var high = new KeyValuesConfigSource("highSource", Collections.singletonMap("override.prop", "high"), 200);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(low, high).build();
        Optional<String> opt = config.getOptionalValue("override.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("high", opt.get(), "Value from the highest‑priority source must be returned");
    }

    @Test
    void missingConverterForDurationThrowsIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.timeout", "30")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app.timeout", Duration.class), "Absence of a Converter for Duration must result in IllegalArgumentException");
    }

    @Test
    void illegalCharactersInPropertyNameThrowIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app@timeout!", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("app@timeout!", String.class));
    }

    @Test
    void emptyPropertyNameThrowsIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("", String.class));
    }

    @Test
    void converterThrowingRuntimeExceptionIsPropagated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("exploding.prop", "anything")).withConverter(Bar.class, 0, (Converter<Bar>) value -> {
            throw new RuntimeException("boom");
        }).build();
        assertThrows(RuntimeException.class, () -> config.getOptionalValue("exploding.prop", Bar.class));
    }

    @Test
    void arrayTargetClassThrowsIAE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("array.prop", "a,b,c")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("array.prop", String[].class));
    }

    @Test
    void nullRawValueFromConfigSourceLeadsToNPE() {
        // ConfigSource that returns null for the key
        var nullSource = new KeyValuesConfigSource("nullSource", Collections.singletonMap("null.value.prop", null), 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullSource).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValue("null.value.prop", String.class));
    }
}
