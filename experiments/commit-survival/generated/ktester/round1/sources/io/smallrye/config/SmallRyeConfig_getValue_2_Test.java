package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
// added
import java.util.Set;
// added
// added import
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValue_2_Test {

    private SmallRyeConfig config;

    private static class ThrowingConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            throw new RuntimeException("Conversion failed deliberately");
        }
    }

    private static class NullReturningConfig extends SmallRyeConfig {

        NullReturningConfig(SmallRyeConfigBuilder builder) {
            super(builder);
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            // force a null return
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a deterministic config with a few known properties.
        config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234"), config("another.prop", "valueA"), config("different.prop", "valueB"), config("simple.prop", "simple"), config("throw.prop", "boom")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the config reference (helps GC in larger test suites)
        config = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> dummyProvider() {
        return Stream.empty();
    }

    /**
     * Simple {@link ConfigSource} that contains a single property.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "TestConfigSource-" + key;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return the single key this source knows about
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getValueWithConfigValueConverterReturnsConfigValue() {
        // The ConfigValue converter is a special constant defined in Converters
        ConfigValue value = config.getValue("my.prop", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(value, "ConfigValue should not be null");
        assertEquals("1234", value.getValue(), "Underlying raw value must match the source");
    }

    @Test
    void getValueWithOptionalConverterWrappingConfigValueConverterReturnsOptionalConfigValue() {
        // Build an OptionalConverter that delegates to CONFIG_VALUE_CONVERTER
        Converter<Optional<ConfigValue>> optionalConverter = Converters.newOptionalConverter(Converters.CONFIG_VALUE_CONVERTER);
        @SuppressWarnings("unchecked")
        Converter<Optional<ConfigValue>> wrapper = (Converter<Optional<ConfigValue>>) (Converter<?>) optionalConverter;
        Optional<ConfigValue> optional = config.getValue("my.prop", wrapper);
        assertTrue(optional.isPresent(), "Optional should be present");
        assertEquals("1234", optional.get().getValue(), "ConfigValue inside Optional must contain the correct raw value");
    }

    @Test
    void getValueWithStandardConverterReturnsConvertedValue() {
        // Use the built‑in Integer converter
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Integer result = config.getValue("my.prop", intConverter);
        assertEquals(1234, result.intValue(), "Converted integer value must match the source");
    }

    @Test
    void getValueMissingPropertyThrowsNoSuchElementException() {
        // Property does not exist – getConfigValue will throw NoSuchElementException
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.prop", intConverter), "Missing property should trigger NoSuchElementException");
    }

    @Test
    void getValueWithOptionalConverterNonConfigValueDelegate() {
        // Use a normal String converter wrapped in an OptionalConverter
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(stringConverter);
        @SuppressWarnings("unchecked")
        Converter<Optional<String>> wrapper = (Converter<Optional<String>>) (Converter<?>) optionalConverter;
        Optional<String> result = config.getValue("different.prop", wrapper);
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals("valueB", result.get(), "Converted value must match the source");
    }

    @Test
    void getValueWithNullConverterThrowsNPE() {
        // Cast null to the Converter type to avoid the overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getValue("my.prop", (Converter<String>) null), "Passing a null converter should cause a NullPointerException");
    }

    @Test
    void getValueConfigValueWithProblemsSpecialBranchPropagatesConfigException() {
        // Spy the config and stub getConfigValue to return a ConfigValue that throws on noProblems()
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        ConfigValue problematic = org.mockito.Mockito.mock(ConfigValue.class);
        org.mockito.Mockito.when(problematic.noProblems()).thenThrow(new ConfigException("Problem in ConfigValue"));
        org.mockito.Mockito.doReturn(problematic).when(spy).getConfigValue("problem.prop");
        assertThrows(ConfigException.class, () -> spy.getValue("problem.prop", Converters.CONFIG_VALUE_CONVERTER), "ConfigException from ConfigValue.noProblems() must propagate");
    }

    @Test
    void getValueConfigValueWithProblemsNormalPathPropagatesConfigException() {
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        ConfigValue problematic = org.mockito.Mockito.mock(ConfigValue.class);
        // The normal conversion path eventually calls ConfigValue.getValue()
        org.mockito.Mockito.when(problematic.getValue()).thenThrow(new ConfigException("Problem during conversion"));
        org.mockito.Mockito.doReturn(problematic).when(spy).getConfigValue("problem2.prop");
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        assertThrows(ConfigException.class, () -> spy.getValue("problem2.prop", stringConverter), "ConfigException during normal conversion must propagate");
    }

    @Test
    void getValueOptionalConverterWithNullDelegateFallsThroughToConvertValue() {
        // Create an OptionalConverter whose delegate is null
        Converter<Optional<String>> optionalConverter = Converters.<String>newOptionalConverter(null);
        @SuppressWarnings("unchecked")
        Converter<Optional<String>> wrapper = (Converter<Optional<String>>) (Converter<?>) optionalConverter;
        // Spy to verify that convertValue is invoked
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        String raw = "simple";
        org.mockito.Mockito.doReturn(raw).when(spy).getRawValue("simple.prop");
        Optional<String> result = spy.getValue("simple.prop", wrapper);
        // The OptionalConverter simply returns Optional.of(convertedString)
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals("simple", result.get(), "Converted value must match source");
    }

    @Test
    void getValueWithThrowingConverterPropagatesException() {
        ThrowingConverter<String> throwing = new ThrowingConverter<>();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getValue("throw.prop", throwing), "Exception from converter must propagate");
        assertEquals("Conversion failed deliberately", ex.getMessage());
    }

    @Test
    void getValueWithNullNameThrowsNPE() {
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getValue(null, stringConverter), "Null property name should cause NullPointerException");
    }

    @Test
    void getValueWithEmptyNameThrowsException() {
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        // the underlying implementation throws NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> config.getValue("", stringConverter), "Empty property name should be rejected");
    }

    @Test
    void getValueWhenGetConfigValueReturnsNullThrowsNPE() {
        SmallRyeConfig nullConfig = new NullReturningConfig(new SmallRyeConfigBuilder().withSources(config("some.prop", "value")));
        Converter<String> stringConverter = nullConfig.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> nullConfig.getValue("some.prop", stringConverter), "Null ConfigValue should cause NullPointerException in convertValue");
    }

    @Test
    void getValueWhenConvertValueThrowsIllegalArgumentExceptionPropagates() {
        SmallRyeConfig spy = org.mockito.Mockito.spy(config);
        // Force convertValue to throw for a specific property
        org.mockito.Mockito.doThrow(new IllegalArgumentException("Bad argument")).when(spy).convertValue(org.mockito.Mockito.any(ConfigValue.class), org.mockito.Mockito.any());
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> spy.getValue("illegal.prop", stringConverter), "IllegalArgumentException from convertValue must propagate");
    }

    @ParameterizedTest
    @MethodSource("dummyProvider")
    void placeholderParameterizedTest() {
        // This method exists only to illustrate how additional parameterised
        // tests could be added without changing the existing @Before/@After logic.
    }
}