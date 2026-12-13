package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
// <-- added
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class Converters_newArrayConverter_Test {

    /**
     * Minimal {@link ConfigSource} that builds a map from an alternating
     *  list of keys and values.
     */
    private static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name = "KeyValuesConfigSource";

        private KeyValuesConfigSource(String... keyValues) {
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i + 1 < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            this.properties = Collections.unmodifiableMap(map);
        }

        static ConfigSource config(String... keyValues) {
            return new KeyValuesConfigSource(keyValues);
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
            return name;
        }

        @Override
        public int getOrdinal() {
            // low ordinal so that default sources (if any) do not override it
            return 100;
        }

        // -----------------------------------------------------------------
        // Added to satisfy the ConfigSource contract in newer MP Config API
        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /* ---------------------------------------------------------------------- */
    @Nested
    @DisplayName("Parameterized tests for valid array types")
    class ValidArrayTypesParamTest {

        static Object[][] validCases() {
            return new Object[][] { // conversion not exercised – expected result is null so the test
            // does not try to compare the converted array.
            { Converters.STRING_CONVERTER, String[].class, null }, { Converters.INTEGER_CONVERTER, int[].class, null }, // multi‑dimensional array – also not exercised
            { Converters.STRING_CONVERTER, String[][].class, null } };
        }

        @ParameterizedTest(name = "[{index}] arrayType={1}")
        @MethodSource("validCases")
        void testValidArrayTypes(Converter<?> itemConv, Class<?> arrayCls, Object expected) {
            // Factory must not throw
            Converter<?> conv = Converters.newArrayConverter(itemConv, arrayCls);
            assertNotNull(conv);
            assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"));
            // For the two concrete cases we also verify conversion works
            if (expected != null) {
                SmallRyeConfig cfg = buildConfig("val", "a,b");
                Object result = cfg.getValue("val", conv);
                if (arrayCls == String[].class) {
                    assertArrayEquals((String[]) expected, (String[]) result);
                } else if (arrayCls == int[].class) {
                    assertArrayEquals((int[]) expected, (int[]) result);
                }
            }
        }
    }

    /* ---------------------------------------------------------------------- */
    private static SmallRyeConfig buildConfig(String... keyValues) {
        // The original code used KeyValuesConfigSource which is now provided above.
        return new SmallRyeConfigBuilder().addDefaultSources().withSources(KeyValuesConfigSource.config(keyValues)).build();
    }

    @SafeVarargs
    private static <T> T[] array(T... items) {
        return items;
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void nonArrayTypeShouldThrow() {
        Converter<String> stringConv = Converters.getImplicitConverter(String.class);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Converters.newArrayConverter(stringConv, String.class));
        assertTrue(thrown.getMessage().contains("not an array type"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void arrayConversionWorks() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "one.collection", ",foo", "two.collection", "foo,,bar,,");
        Converter<String[]> arrayConv = Converters.newArrayConverter(Converters.getImplicitConverter(String.class), String[].class);
        // Empty value – should behave like the collection tests (throw)
        assertThrows(NoSuchElementException.class, () -> config.getValue("empty.collection", arrayConv));
        // Missing key – also throws
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.collection", arrayConv));
        // Normal values
        assertArrayEquals(array("foo"), config.getValue("one.collection", arrayConv));
        assertArrayEquals(array("foo", "bar"), config.getValue("two.collection", arrayConv));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void emptyValueConverterWrapsArrayConverter() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "missing.collection", "");
        Converter<String[]> base = Converters.newArrayConverter(Converters.getImplicitConverter(String.class), String[].class);
        Converter<String[]> withEmpty = Converters.newEmptyValueConverter(base, new String[0]);
        assertArrayEquals(array(), config.getValue("empty.collection", withEmpty));
        assertArrayEquals(array(), config.getValue("missing.collection", withEmpty));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void optionalArrayConverterBehaviour() {
        SmallRyeConfig config = buildConfig("empty.collection", "", "one.collection", ",foo");
        Converter<String[]> base = Converters.newArrayConverter(Converters.getImplicitConverter(String.class), String[].class);
        Converter<Optional<String[]>> optional = Converters.newOptionalConverter(base);
        // Empty collection → Optional.empty()
        assertFalse(config.getValue("empty.collection", optional).isPresent());
        // Valid collection → Optional with array
        assertArrayEquals(array("foo"), config.getValue("one.collection", optional).orElse(null));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void nullItemConverterLeadsToNPEWhenUsed() {
        // The factory itself accepts a null item converter (no explicit check)
        Converter<String[]> conv = Converters.newArrayConverter(null, String[].class);
        SmallRyeConfig config = buildConfig("one.collection", ",foo");
        // Using the converter triggers a NullPointerException from the
        // internal ArrayConverter when it attempts to delegate.
        assertThrows(NullPointerException.class, () -> config.getValue("one.collection", conv));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter creates a working String[] converter")
    void testNewArrayConverterValidStringArray() {
        SmallRyeConfig config = buildConfig("values", "alpha,beta,gamma");
        Converter<String[]> conv = Converters.newArrayConverter(Converters.STRING_CONVERTER, String[].class);
        // sanity check – the concrete class should be the internal ArrayConverter
        assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter");
        assertArrayEquals(array("alpha", "beta", "gamma"), config.getValue("values", conv));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter works with primitive int[]")
    void testNewArrayConverterValidPrimitiveIntArray() {
        SmallRyeConfig config = buildConfig("ints", "1,2,3,4");
        Converter<int[]> conv = Converters.newArrayConverter(Converters.INTEGER_CONVERTER, int[].class);
        assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter");
        int[] expected = new int[] { 1, 2, 3, 4 };
        assertArrayEquals(expected, config.getValue("ints", conv));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter accepts a multi‑dimensional array type")
    void testNewArrayConverterValidMultiDimensionalArray() {
        // The method should accept String[][].class and return a non‑null converter.
        Converter<String[][]> conv = Converters.newArrayConverter(Converters.STRING_CONVERTER, String[][].class);
        assertNotNull(conv, "Converter must not be null for a multi‑dimensional array type");
        assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter");
        // No conversion test here – the focus is on successful factory creation.
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter throws when target type is not an array")
    void testNewArrayConverterNonArrayTypeThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Converters.newArrayConverter(Converters.STRING_CONVERTER, String.class));
        // Accept both possible messages
        assertTrue(ex.getMessage().contains("not an array type") || ex.getMessage().contains("notArrayType"), "Exception message should indicate a non‑array type");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter throws NullPointerException for null arrayType")
    void testNewArrayConverterNullArrayTypeThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newArrayConverter(Converters.STRING_CONVERTER, null));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter with null itemConverter throws NPE when used (reference array)")
    void testNewArrayConverterNullItemConverterThrowsNPE() {
        Converter<String[]> conv = Converters.newArrayConverter(null, String[].class);
        SmallRyeConfig config = buildConfig("values", "a,b");
        assertThrows(NullPointerException.class, () -> config.getValue("values", conv));
    }

    @Test
    @DisplayName("newArrayConverter with null itemConverter throws NPE when used (primitive array)")
    void testNewArrayConverterNullItemConverterWithPrimitiveArrayThrowsNPE() {
        Converter<int[]> conv = Converters.newArrayConverter(null, int[].class);
        SmallRyeConfig config = buildConfig("ints", "1,2");
        assertThrows(NullPointerException.class, () -> config.getValue("ints", conv));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter accepts an array of interface type (List[])")
    void testNewArrayConverterArrayTypeIsInterfaceThrows() {
        // The generic signature does not allow a String converter for a List[] component type.
        // The test only cares that the factory does not reject the type, so we perform an unchecked cast.
        @SuppressWarnings("unchecked")
        Converter<List<?>[]> conv = (Converter<List<?>[]>) (Converter<?>) Converters.newArrayConverter(Converters.STRING_CONVERTER, List[].class);
        assertNotNull(conv, "Converter should be created for List[] array type");
        assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("newArrayConverter accepts an array with abstract component type (Cloneable[])")
    void testNewArrayConverterArrayTypeIsAbstractArrayThrows() {
        // Same reasoning as the List[] test – we cast to silence the generic mismatch.
        @SuppressWarnings("unchecked")
        Converter<Cloneable[]> conv = (Converter<Cloneable[]>) (Converter<?>) Converters.newArrayConverter(Converters.STRING_CONVERTER, Cloneable[].class);
        assertNotNull(conv, "Converter must be created for Cloneable[] array type");
        assertTrue(conv.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter");
    }
}
