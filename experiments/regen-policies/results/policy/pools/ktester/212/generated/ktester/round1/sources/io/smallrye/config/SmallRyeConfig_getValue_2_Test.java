package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValue_2_Test {

    private SmallRyeConfig config;

    /* ---------------------------------------------------------------------- */
    @Nested
    @DisplayName("ConfigValue Converter Branch")
    class ConfigValueConverterBranch {

        @Test
        @DisplayName("Returns raw ConfigValue when converter equals CONFIG_VALUE_CONVERTER")
        void returnsRawConfigValue() {
            // Use the special CONFIG_VALUE_CONVERTER directly.
            Converter<ConfigValue> cvConverter = Converters.CONFIG_VALUE_CONVERTER;
            ConfigValue result = config.getValue("test.property", cvConverter);
            assertNotNull(result);
            // The underlying ConfigValue should be the same instance returned by getConfigValue(...).noProblems()
            assertEquals("raw", result.getValue());
        }
    }

    @Nested
    @DisplayName("OptionalConverter Wrapping ConfigValue Converter")
    class OptionalConverterWrappingConfigValue {

        @Test
        @DisplayName("Returns Optional<ConfigValue> when OptionalConverter wraps CONFIG_VALUE_CONVERTER")
        void returnsOptionalConfigValue() {
            Converter<ConfigValue> delegate = Converters.CONFIG_VALUE_CONVERTER;
            @SuppressWarnings("unchecked")
            Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) Converters.newOptionalConverter(delegate);
            Optional<ConfigValue> result = config.getValue("optional.property", optionalConverter);
            assertTrue(result.isPresent());
            assertEquals("opt", result.get().getValue());
        }
    }

    @Nested
    @DisplayName("OptionalConverter with Non‑ConfigValue Delegate")
    class OptionalConverterNonConfigDelegate {

        @Test
        @DisplayName("Falls back to convertValue when delegate is not CONFIG_VALUE_CONVERTER")
        void fallsBackToConvertValue() {
            Converter<String> stringConverter = new MyStringConverter();
            @SuppressWarnings("unchecked")
            Converter<Optional<String>> optionalConverter = (Converter<Optional<String>>) Converters.newOptionalConverter(stringConverter);
            Optional<String> result = config.getValue("nonconfig.optional", optionalConverter);
            // MyStringConverter simply returns the raw string unchanged.
            assertTrue(result.isPresent());
            assertEquals("ignored", result.get());
        }
    }

    @Nested
    @DisplayName("Regular Converter (Default Path)")
    class RegularConverterPath {

        @Test
        @DisplayName("Uses convertValue for a normal user‑provided converter")
        void usesConvertValue() {
            Converter<Integer> intConverter = new MyIntegerConverter();
            Integer result = config.getValue("regular.property", intConverter);
            assertEquals(123, result.intValue());
        }
    }

    @Nested
    @DisplayName("Null Arguments")
    class NullArguments {

        @Test
        @DisplayName("Null property name results in NullPointerException")
        void nullNameThrowsNPE() {
            Converter<String> converter = new MyStringConverter();
            assertThrows(NullPointerException.class, () -> config.getValue(null, converter));
        }

        @Test
        @DisplayName("Null converter results in NullPointerException")
        void nullConverterThrowsNPE() {
            // Cast null to the Converter overload to avoid ambiguity.
            assertThrows(NullPointerException.class, () -> config.getValue("some.property", (Converter<String>) null));
        }
    }

    @Nested
    @DisplayName("Missing Property")
    class MissingProperty {

        @Test
        @DisplayName("NoSuchElementException is thrown when the property cannot be resolved")
        void missingPropertyThrows() {
            Converter<String> converter = new MyStringConverter();
            assertThrows(NoSuchElementException.class, () -> config.getValue("missing.property", converter));
        }
    }

    @Nested
    @DisplayName("Converter Throws Exception")
    class ConverterThrowsException {

        @Test
        @DisplayName("Exception from converter propagates unchanged")
        void exceptionPropagates() {
            Converter<String> throwing = new ThrowingConverter<>();
            assertThrows(IllegalArgumentException.class, () -> config.getValue("error.property", throwing));
        }
    }

    @Nested
    @DisplayName("Converter Returns Null")
    class ConverterReturnsNull {

        @Test
        @DisplayName("Null value returned by converter is passed through")
        void nullResultIsReturned() {
            Converter<String> nullReturning = new NullReturningConverter<>();
            String result = config.getValue("null.result.property", nullReturning);
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("Empty Property Name")
    class EmptyPropertyName {

        @Test
        @DisplayName("Empty name behaves like a missing property")
        void emptyNameThrows() {
            Converter<String> converter = new MyStringConverter();
            assertThrows(NoSuchElementException.class, () -> config.getValue("", converter));
        }
    }

    @Nested
    @DisplayName("ConfigValue Converter with Problematic ConfigValue")
    class ConfigValueProblematic {

//         @Test
//         @DisplayName("ConfigException is thrown when ConfigValue.noProblems() detects a problem")
//         void configExceptionFromNoProblems() {
//             // Spy the config and stub getConfigValue for the specific key.
//             SmallRyeConfig spyConfig = Mockito.spy(config);
//             ConfigValue problematic = Mockito.mock(ConfigValue.class);
//             Mockito.doThrow(new ConfigException("conversion problem")).when(problematic).noProblems();
//             Mockito.doReturn(problematic).when(spyConfig).getConfigValue("problem.property");
//             Converter<ConfigValue> cvConverter = Converters.CONFIG_VALUE_CONVERTER;
//             assertThrows(ConfigException.class, () -> spyConfig.getValue("problem.property", cvConverter));
//         }
    }

    /**
     * Simple {@link Converter} that returns the input string unchanged.
     */
    static class MyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Simple {@link Converter} that parses an {@code Integer}.
     */
    static class MyIntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Converter that always throws an {@link IllegalArgumentException}.
     */
    static class ThrowingConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            throw new IllegalArgumentException("forced conversion failure");
        }
    }

    /**
     * Converter that deliberately returns {@code null}.
     */
    static class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a config containing a few baseline properties.
        config = new SmallRyeConfigBuilder().withSources(config("my.int", "42"), config("my.prop", "hello"), config("test.property", "raw"), config("optional.property", "opt"), config("regular.property", "123"), config("nonconfig.optional", "ignored"), config("error.property", "boom"), config("null.result.property", "null"), config("empty.property", ""), config("problem.property", "bad")).build();
    }

    /* ---------------------------------------------------------------------- */
//     private static ConfigSource config(String key, String value) {
//         Map<String, String> map = new HashMap<>();
//         map.put(key, value);
//         // MapConfigSource is a built‑in implementation that wraps a Map.
//         return new MapConfigSource(map, "test-source-" + key);
//     }

    @Test
    void getValueWithConfigValueConverter_returnsConfigValue() {
        // Obtain the special ConfigValue converter
        Converter<ConfigValue> cvConverter = config.getConverter(ConfigValue.class).orElseThrow(() -> new AssertionError("ConfigValue converter not found"));
        ConfigValue result = config.getValue("my.prop", cvConverter);
        assertNotNull(result);
        assertEquals("hello", result.getValue());
    }

    @Test
    void getValueWithOptionalConfigValueConverter_returnsOptionalConfigValue() {
        // First obtain the ConfigValue converter (the delegate)
        Converter<ConfigValue> delegate = config.getConverter(ConfigValue.class).orElseThrow(() -> new AssertionError("ConfigValue converter not found"));
        // Wrap it with the library's OptionalConverter implementation.
        @SuppressWarnings("unchecked")
        Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) Converters.newOptionalConverter(delegate);
        Optional<ConfigValue> result = config.getValue("my.prop", optionalConverter);
        assertTrue(result.isPresent());
        assertEquals("hello", result.get().getValue());
    }

    @Test
    void getValueWithRegularConverter_convertsCorrectly() {
        // Obtain the Integer converter from the config instance.
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
        Integer value = config.getValue("my.int", intConverter);
        assertNotNull(value);
        assertEquals(42, value.intValue());
    }

    @Test
    void getValueWhenPropertyMissing_throwsNoSuchElementException() {
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow(() -> new AssertionError("String converter not found"));
        assertThrows(NoSuchElementException.class, () -> config.getValue("non.existent", stringConverter));
    }
}