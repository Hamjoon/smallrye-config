package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// added import
// import org.eclipse.microprofile.config.spi.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_2_Test {

    /**
     * Simple {@link ConfigSource} that holds a single key/value pair.
     */
    private static ConfigSource configSource(String key, String value) {
        return new ConfigSource() {

            private final Map<String, String> map = Map.of(key, value);

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getOptionalValue_whenPropertyExists_returnsConvertedValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.prop", "1234")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Optional<Integer> result = config.getOptionalValue("my.prop", intConverter);
        assertTrue(result.isPresent(), "Optional should be present for existing property");
        assertEquals(1234, result.get().intValue());
    }

    @Test
    void getOptionalValue_whenPropertyMissing_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("some.other", "value")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Optional<Integer> result = config.getOptionalValue("missing.prop", intConverter);
        assertFalse(result.isPresent(), "Optional should be empty for a missing property");
    }

    @Test
    void getOptionalValue_withCustomConverter_returnsConvertedValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.str", "hello")).build();
        Converter<String> upperCaseConverter = new Converter<String>() {

            @Override
            public String convert(String value) {
                return value == null ? null : value.toUpperCase();
            }
        };
        Optional<String> result = config.getOptionalValue("my.str", upperCaseConverter);
        assertTrue(result.isPresent(), "Optional should be present for existing property");
        assertEquals("HELLO", result.get());
    }

    /* --------------------------------------------------------------
     *  Happy path – property present
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_happyPath_propertyPresent_returnsConvertedValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.timeout", "30")).build();
        Converter<Integer> intConverter = Integer::valueOf;
        Optional<Integer> result = config.getOptionalValue("app.timeout", intConverter);
        assertTrue(result.isPresent(), "Optional should be present for existing property");
        assertEquals(30, result.get());
    }

    /* --------------------------------------------------------------
     *  Property missing
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_propertyMissing_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("some.other", "value")).build();
        Converter<Integer> intConverter = Integer::valueOf;
        Optional<Integer> result = config.getOptionalValue("non.existent.property", intConverter);
        assertFalse(result.isPresent(), "Optional should be empty when the property is absent");
    }

    /* --------------------------------------------------------------
     *  Null arguments
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_nullName_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> intConverter = Integer::valueOf;
        assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, intConverter), "Null property name must cause NullPointerException");
    }

    @Test
    void getOptionalValue_nullConverter_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.timeout", "30")).build();
        // cast null to the appropriate generic type to avoid the overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.timeout", (Converter<Integer>) null), "Null converter must cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Empty raw value
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_emptyRawValue_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.empty", "")).build();
        Converter<Integer> intConverter = Integer::valueOf;
        Optional<Integer> result = config.getOptionalValue("app.empty", intConverter);
        assertFalse(result.isPresent(), "Empty raw value should be treated as missing");
    }

    /* --------------------------------------------------------------
     *  Conversion failure (e.g., non‑numeric string to Integer)
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_conversionFailure_propagatesConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.invalidInt", "notANumber")).build();
        Converter<Integer> intConverter = Integer::valueOf;
        assertThrows(ConfigException.class, () -> config.getOptionalValue("app.invalidInt", intConverter), "Invalid conversion should be wrapped in ConfigException");
    }

    /* --------------------------------------------------------------
     *  Whitespace preservation
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_whitespaceValue_preservesSpaces() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.message", "   hello world   ")).build();
        Converter<String> stringConverter = String::valueOf;
        Optional<String> result = config.getOptionalValue("app.message", stringConverter);
        assertTrue(result.isPresent());
        assertEquals("   hello world   ", result.get(), "String converter must return the raw value unchanged, including spaces");
    }

    /* --------------------------------------------------------------
     *  Custom converter that returns null
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_converterReturnsNull_resultsInEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.nullResult", "any")).build();
        Converter<String> nullReturningConverter = value -> null;
        Optional<String> result = config.getOptionalValue("app.nullResult", nullReturningConverter);
        assertFalse(result.isPresent(), "Converter returning null should be mapped to Optional.empty()");
    }

    /* --------------------------------------------------------------
     *  Empty property name
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_emptyName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> intConverter = Integer::valueOf;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("", intConverter), "Empty property name must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Illegal characters in property name
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_nameWithIllegalCharacters_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> intConverter = Integer::valueOf;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue("invalid name", intConverter), "Property name containing whitespace should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Converter that throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_converterThrowsRuntimeException_propagatesConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.timeout", "30")).build();
        Converter<Integer> runtimeExceptionThrowingConverter = value -> {
            throw new RuntimeException("boom");
        };
        assertThrows(ConfigException.class, () -> config.getOptionalValue("app.timeout", runtimeExceptionThrowingConverter), "RuntimeException from converter must be wrapped in ConfigException");
    }

    /* --------------------------------------------------------------
     *  Converter that throws NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValue_converterThrowsNullPointerException_propagatesConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("app.timeout", "30")).build();
        Converter<Integer> npeThrowingConverter = value -> {
            throw new NullPointerException("null");
        };
        assertThrows(ConfigException.class, () -> config.getOptionalValue("app.timeout", npeThrowingConverter), "NullPointerException from converter must be wrapped in ConfigException");
    }
}