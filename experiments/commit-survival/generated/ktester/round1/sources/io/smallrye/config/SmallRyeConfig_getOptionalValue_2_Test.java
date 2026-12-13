package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValue_2_Test {

    private SmallRyeConfig config;

    @Mock
    private Converter<Integer> mockIntConverter;

    private static class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final String name;

        private KeyValuesConfigSource(String name, Map<String, String> map) {
            this.name = name;
            this.map = map;
        }

        static ConfigSource config(String key, String value) {
            return new KeyValuesConfigSource("KeyValuesConfigSource[" + key + "]", Collections.singletonMap(key, value));
        }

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
            return name;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.port", "8080"), KeyValuesConfigSource.config("app.name", "myapp"), KeyValuesConfigSource.config("feature.enabled", "true"), KeyValuesConfigSource.config("empty.value", ""), KeyValuesConfigSource.config("app.timeout", "30")).build();
    }

    private static java.util.stream.Stream<Arguments> successfulConversionProvider() {
        return java.util.stream.Stream.of(Arguments.of("app.port", new Converter<Integer>() {

            public Integer convert(String s) {
                return Integer.valueOf(s);
            }
        }, Optional.of(8080)), Arguments.of("feature.enabled", new Converter<Boolean>() {

            public Boolean convert(String s) {
                return Boolean.valueOf(s);
            }
        }, Optional.of(true)), Arguments.of("app.name", new Converter<String>() {

            public String convert(String s) {
                return s;
            }
        }, Optional.of("myapp")), Arguments.of("empty.value", new Converter<String>() {

            public String convert(String s) {
                return s;
            }
        }, Optional.of("")));
    }

    private static java.util.stream.Stream<Arguments> illegalNameProvider() {
        return java.util.stream.Stream.of(Arguments.of(""), Arguments.of(" app.port"), Arguments.of("app.port "), Arguments.of("app.port?"));
    }

    @Test
    void getOptionalValue_presentProperty_callsConverterAndReturnsValue() {
        when(mockIntConverter.convert("123")).thenReturn(123);
        Optional<Integer> result = config.getOptionalValue("my.prop", mockIntConverter);
        assertTrue(result.isPresent(), "Optional should be present when property exists");
        assertEquals(123, result.get(), "Converted value should match the converter's output");
        verify(mockIntConverter, times(1)).convert("123");
    }

    @Test
    void getOptionalValue_missingProperty_returnsEmptyAndDoesNotCallConverter() {
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().build();
        Optional<Integer> result = emptyConfig.getOptionalValue("non.existent", mockIntConverter);
        assertFalse(result.isPresent(), "Optional should be empty when property does not exist");
        verifyNoInteractions(mockIntConverter);
    }

    @Test
    void getOptionalValue_nullValueProperty_returnsEmptyAndDoesNotCallConverter() {
        SmallRyeConfig nullValueConfig = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("null.prop", null)).build();
        Optional<Integer> result = nullValueConfig.getOptionalValue("null.prop", mockIntConverter);
        assertFalse(result.isPresent(), "Optional should be empty when the raw value is null");
        verifyNoInteractions(mockIntConverter);
    }

    @ParameterizedTest(name = "{index} => name={0}, expected={2}")
    @MethodSource("successfulConversionProvider")
    void getOptionalValue_successfulConversion(String name, Converter<?> converter, Optional<?> expected) {
        Optional<?> result = config.getOptionalValue(name, converter);
        assertEquals(expected, result);
    }

    @Test
    void getOptionalValue_converterReturnsNull_resultsInEmptyOptional() {
        Converter<String> nullReturningConverter = new Converter<String>() {

            public String convert(String s) {
                return null;
            }
        };
        Optional<String> result = config.getOptionalValue("app.name", nullReturningConverter);
        assertFalse(result.isPresent(), "Converter returned null, so Optional must be empty");
    }

    @Test
    void getOptionalValue_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValue("app.port", (Converter<?>) null));
    }

    @Test
    void getOptionalValue_nullPropertyName_throwsNullPointerException() {
        Converter<String> dummy = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValue(null, dummy));
    }

    @ParameterizedTest
    @MethodSource("illegalNameProvider")
    void getOptionalValue_illegalPropertyName_throwsIllegalArgumentException(String illegalName) {
        Converter<String> dummy = s -> s;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValue(illegalName, dummy));
    }

    @Test
    void getOptionalValue_converterThrowsIllegalArgumentException_wrappedInConfigException() {
        Converter<Integer> badConverter = new Converter<Integer>() {

            public Integer convert(String s) {
                throw new IllegalArgumentException("bad format");
            }
        };
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.timeout", badConverter));
        assertTrue(ex.getCause() instanceof IllegalArgumentException, "Cause should be the original IllegalArgumentException");
    }

    @Test
    void getOptionalValue_converterThrowsConfigException_propagatesAsIs() {
        Converter<Integer> configExceptionConverter = new Converter<Integer>() {

            public Integer convert(String s) {
                throw new ConfigException("invalid");
            }
        };
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.timeout", configExceptionConverter));
        assertEquals("invalid", ex.getMessage());
    }

    @Test
    void getOptionalValue_converterThrowsRuntimeException_wrappedInConfigException() {
        Converter<Integer> runtimeConverter = new Converter<Integer>() {

            public Integer convert(String s) {
                throw new RuntimeException("unexpected");
            }
        };
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.port", runtimeConverter));
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("unexpected", ex.getCause().getMessage());
    }

    @Test
    void getOptionalValue_converterThrowsError_propagatesError() {
        Converter<Integer> errorConverter = new Converter<Integer>() {

            public Integer convert(String s) {
                throw new AssertionError("assertion failed");
            }
        };
        AssertionError err = assertThrows(AssertionError.class, () -> config.getOptionalValue("app.port", errorConverter));
        assertEquals("assertion failed", err.getMessage());
    }

    @Test
    void getOptionalValue_converterThrowsNullPointerException_wrappedInConfigException() {
        Converter<String> npeConverter = new Converter<String>() {

            public String convert(String s) {
                throw new NullPointerException("null inside converter");
            }
        };
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValue("app.name", npeConverter));
        assertTrue(ex.getCause() instanceof NullPointerException);
        assertEquals("null inside converter", ex.getCause().getMessage());
    }

    @Test
    void getOptionalValue_underlyingConfigSourceThrowsConfigException_propagates() {
        ConfigSource throwingSource = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                throw new ConfigException("faulty source");
            }

            @Override
            public String getName() {
                return "ThrowingSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(throwingSource).build();
        Converter<String> dummy = s -> s;
        ConfigException ex = assertThrows(ConfigException.class, () -> cfg.getOptionalValue("faulty.property", dummy));
        assertEquals("faulty source", ex.getMessage());
    }
}