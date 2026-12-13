package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class Converters_newArrayConverter_Test {

    @Nested
    @DisplayName("Successful creation of ArrayConverter")
    class SuccessfulCreation {

        /**
         * Parameterised test that checks the method returns a converter whose
         * concrete class name contains {@code ArrayConverter}.  The test does
         * not need to invoke the converter – only the creation contract is
         * verified.
         */
        @ParameterizedTest(name = "[{index}] arrayType={1}")
        @MethodSource("io.smallrye.config.Converters_newArrayConverter_Test#validArrayProvider")
        void createsArrayConverter(Converter<?> itemConverter, Class<?> arrayType) {
            // Act
            Converter<?> result = Converters.newArrayConverter(itemConverter, arrayType);
            // Assert – the concrete implementation class is the private
            // ArrayConverter (its name ends with "ArrayConverter").
            assertNotNull(result, "The returned converter must not be null");
            String implName = result.getClass().getSimpleName();
            assertTrue(implName.contains("ArrayConverter"), () -> "Expected an ArrayConverter implementation, got: " + implName);
        }
    }

    @Nested
    @DisplayName("Invalid target type handling")
    class InvalidTargetType {

        @ParameterizedTest(name = "[{index}] arrayType={1}")
        @MethodSource("io.smallrye.config.Converters_newArrayConverter_Test#nonArrayProvider")
        void rejectsNonArrayType(Converter<?> itemConverter, Class<?> nonArrayType) {
            // The method is expected to throw an IllegalArgumentException with a
            // message that contains the offending type name.
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.newArrayConverter(itemConverter, nonArrayType));
            assertTrue(thrown.getMessage().contains(nonArrayType.getSimpleName()), () -> "Exception message should contain the non‑array type name: " + nonArrayType);
        }
    }

    @Nested
    @DisplayName("Null argument handling")
    class NullArguments {

        @Test
        void nullArrayTypeThrowsNPE() {
            Converter<String> itemConv = Converters.getImplicitConverter(String.class);
            assertThrows(NullPointerException.class, () -> Converters.newArrayConverter(itemConv, null));
        }

        @Test
        void nullItemConverterThrowsNPE() {
            assertThrows(NullPointerException.class, () -> Converters.newArrayConverter(null, String[].class));
        }
    }

    /**
     * Simple {@link ConfigSource} implementation used only for the unit tests.
     */
//     private static class SimpleKeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private SimpleKeyValuesConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        static ConfigSource config(String... keyValues) {
            if (keyValues.length % 2 != 0) {
                throw new IllegalArgumentException("keyValues must contain an even number of elements (key/value pairs)");
            }
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            return new SimpleKeyValuesConfigSource(Collections.unmodifiableMap(map));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "SimpleKeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            // Default ordinal for test sources
            return 100;
        }
    }

    private static SmallRyeConfig buildConfig(String... keyValues) {
        return new SmallRyeConfigBuilder().addDefaultSources().withSources(SimpleKeyValuesConfigSource.config(keyValues)).build();
    }

    /**
     * Data provider for successful cases.
     */
    private static Stream<Arguments> validArrayProvider() {
        return Stream.of(Arguments.of(Converters.STRING_CONVERTER, String[].class), Arguments.of(Converters.INTEGER_CONVERTER, int[].class), Arguments.of(Converters.LONG_CONVERTER, long[].class), Arguments.of(Converters.STRING_CONVERTER, String[][].class), Arguments.of(Converters.CLASS_CONVERTER, Class[].class), Arguments.of(Converters.DOUBLE_CONVERTER, double[].class));
    }

    /**
     * Data provider for non‑array types that must trigger an exception.
     */
    private static Stream<Arguments> nonArrayProvider() {
        return Stream.of(Arguments.of(Converters.INTEGER_CONVERTER, Integer.class), Arguments.of(Converters.STRING_CONVERTER, int.class));
    }

    /**
     * Verify that {@code newArrayConverter} creates a converter that can transform a
     * comma‑separated string into an array of the expected component type.
     */
    @Test
    void newArrayConverterCreatesWorkingArrayConverter() {
        // Build a tiny configuration that contains a comma‑separated value.
        SmallRyeConfig config = buildConfig("my.array", "alpha,,beta, ,gamma");
        // Use the implicit String converter for the array items.
        Converter<String> itemConv = Converters.getImplicitConverter(String.class);
        Converter<String[]> arrayConv = Converters.newArrayConverter(itemConv, String[].class);
        // The underlying ArrayConverter trims items and skips empty entries,
        // mirroring the behaviour exercised in ConvertersTest.arrayConverters().
        String[] result = config.getValue("my.array", arrayConv);
        assertArrayEquals(array("alpha", "beta", "gamma"), result);
    }

    /**
     * Verify that supplying a non‑array type results in the expected configuration exception.
     */
    @Test
    void newArrayConverterRejectsNonArrayType() {
        Converter<String> itemConv = Converters.getImplicitConverter(String.class);
        // The method should reject a non‑array class such as {@code String.class}.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.newArrayConverter(itemConv, String.class));
        // The message should contain the name of the offending class.
        assertTrue(thrown.getMessage().contains("String"));
    }

    @SafeVarargs
    private static <T> T[] array(T... items) {
        return items;
    }

    @Test
    @DisplayName("ArrayConverter actually converts a CSV string")
    void arrayConverterConvertsCsvToArray() {
        // Build a tiny configuration that contains a comma‑separated value.
        SmallRyeConfig config = buildConfig("my.array", "alpha,,beta, ,gamma");
        // Use the implicit String converter for the array items.
        Converter<String> itemConv = Converters.getImplicitConverter(String.class);
        Converter<String[]> arrayConv = Converters.newArrayConverter(itemConv, String[].class);
        // The underlying ArrayConverter trims items and skips empty entries.
        String[] result = config.getValue("my.array", arrayConv);
        assertArrayEquals(array("alpha", "beta", "gamma"), result);
    }
}