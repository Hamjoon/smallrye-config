package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValue_2_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Create a tiny ConfigSource that holds the properties required for the tests
        ConfigSource testSource = new ConfigSource() {

            private final Map<String, String> props = Map.of("my.prop", "1234", "int.prop", "123", "list.prop", "a,b,c");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // New method required by the ConfigSource interface (MicroProfile 4+)
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
        config = new SmallRyeConfigBuilder().withSources(testSource).build();
    }

    private static Stream<Arguments> configValueConverterProvider() {
        return Stream.of(Arguments.of("my.prop", true), Arguments.of("missing.prop", false));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, false), Arguments.of("some.prop", true));
    }

    /**
     * Verify the branch where the supplied converter is {@code Converters.CONFIG_VALUE_CONVERTER}.
     * In this case the method must return the raw {@link ConfigValue} (with no conversion problems).
     */
    @Test
    void getValue_withConfigValueConverter_returnsConfigValue() {
        ConfigValue value = config.getValue("my.prop", ConfigValue.class);
        assertNotNull(value, "ConfigValue should not be null");
        assertEquals("1234", value.getValue(), "The raw value should match the source");
    }

    /**
     * Verify the branch where the supplied converter is an {@code OptionalConverter}
     * that delegates to {@code Converters.CONFIG_VALUE_CONVERTER}.
     * This is exercised via {@link SmallRyeConfig#getOptionalValue(String, Converter)}.
     */
    @Test
    void getOptionalValue_withConfigValueConverter_returnsOptionalConfigValue() {
        Optional<ConfigValue> optional = config.getOptionalValue("my.prop", ConfigValue.class);
        assertTrue(optional.isPresent(), "Optional should be present");
        ConfigValue value = optional.get();
        assertEquals("1234", value.getValue(), "The raw value inside Optional should match the source");
    }

    /**
     * Verify the normal conversion path: a regular {@link Converter} (e.g. Integer) is supplied.
     * The method should delegate to {@link SmallRyeConfig#convertValue(ConfigValue, Converter)}.
     */
    @Test
    void getValue_withRegularConverter_returnsConvertedValue() {
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Integer result = config.getValue("my.prop", intConverter);
        assertNotNull(result, "Converted Integer should not be null");
        assertEquals(1234, result.intValue(), "The converted Integer value should match the source");
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_withConfigValueConverter_missingProperty_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.prop", Converters.CONFIG_VALUE_CONVERTER), "Missing property should cause NoSuchElementException when using CONFIG_VALUE_CONVERTER");
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_withOptionalConverterWrappingConfigValueConverter_returnsOptionalConfigValue() {
        @SuppressWarnings("unchecked")
        Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) new Converters.OptionalConverter<>(Converters.CONFIG_VALUE_CONVERTER);
        Optional<ConfigValue> result = config.getValue("my.prop", optionalConverter);
        assertTrue(result.isPresent(), "Optional should contain ConfigValue");
        assertEquals("1234", result.get().getValue(), "ConfigValue inside Optional must match source");
    }

    @Test
    void getValue_withOptionalConverterWrappingConfigValueConverter_missingProperty_throwsNoSuchElementException() {
        @SuppressWarnings("unchecked")
        Converter<Optional<ConfigValue>> optionalConverter = (Converter<Optional<ConfigValue>>) new Converters.OptionalConverter<>(Converters.CONFIG_VALUE_CONVERTER);
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.prop", optionalConverter), "Missing property should propagate NoSuchElementException even when wrapped in OptionalConverter");
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_withCustomIntegerConverter_delegatesToConvertValue() {
        Converter<Integer> customIntConverter = new Converter<Integer>() {

            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Integer result = config.getValue("int.prop", customIntConverter);
        assertEquals(123, result);
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_withCollectionConverter_returnsParsedList() {
        Converter<List<String>> listConverter = new Converters.CollectionConverter<>(Converters.STRING_CONVERTER, ArrayList::new);
        List<String> result = config.getValue("list.prop", listConverter);
        assertEquals(Arrays.asList("a", "b", "c"), result);
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_withFailingConverter_propagatesException() {
        Converter<Integer> failingConverter = new Converter<Integer>() {

            @Override
            public Integer convert(String value) {
                throw new IllegalArgumentException("bad");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValue("int.prop", failingConverter));
        assertEquals("bad", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_nullName_throwsNullPointerException() {
        Converter<String> stringConverter = Converters.STRING_CONVERTER;
        assertThrows(NullPointerException.class, () -> config.getValue(null, stringConverter));
    }

    @Test
    void getValue_nullConverter_throwsNullPointerException() {
        // Cast null to the specific Converter type to avoid the overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getValue("my.prop", (Converter<String>) null));
    }

    // -----------------------------------------------------------------
    @Test
    void getValue_whenGetConfigValueReturnsNull_throwsNullPointerException() {
        // Spy the config instance so we can stub getConfigValue
        SmallRyeConfig spyConfig = Mockito.spy(config);
        Mockito.doReturn(null).when(spyConfig).getConfigValue("some.prop");
        // Use a harmless converter – the method will fail before conversion
        Converter<String> stringConverter = Converters.STRING_CONVERTER;
        assertThrows(NullPointerException.class, () -> spyConfig.getValue("some.prop", stringConverter), "If getConfigValue returns null, a NullPointerException should be thrown when dereferencing it");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => name={0}, present={1}")
    @MethodSource("configValueConverterProvider")
    void getValue_configValueConverter_branchParameterized(String name, boolean present) {
        if (present) {
            ConfigValue value = config.getValue(name, ConfigValue.class);
            assertNotNull(value);
            assertEquals("1234", value.getValue());
        } else {
            assertThrows(NoSuchElementException.class, () -> config.getValue(name, Converters.CONFIG_VALUE_CONVERTER));
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => name={0}, converterIsNull={1}")
    @MethodSource("nullArgumentProvider")
    void getValue_nullArgumentValidation(String name, boolean converterIsNull) {
        Converter<String> converter = converterIsNull ? null : Converters.STRING_CONVERTER;
        if (name == null) {
            assertThrows(NullPointerException.class, () -> config.getValue(name, converter));
        } else {
            // When the converter is null we need to disambiguate the overload
            assertThrows(NullPointerException.class, () -> config.getValue(name, (Converter<String>) converter));
        }
    }
}