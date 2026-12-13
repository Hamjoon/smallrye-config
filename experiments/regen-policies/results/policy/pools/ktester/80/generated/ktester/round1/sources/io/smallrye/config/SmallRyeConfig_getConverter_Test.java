import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class SmallRyeConfig_getConverter_Test {

    class Dummy {
    }

//     class Dummy {
    }

    /**
     * Dummy custom type for the custom‑converter test.
     */
    static final class CustomType {

        private final String value;

        CustomType(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }

    /**
     * Converter for {@link CustomType}.
     */
    static final class CustomTypeConverter implements Converter<CustomType> {

        @Override
        public CustomType convert(String value) {
            return new CustomType(value);
        }
    }

    // no fields required
    static final class FaultyTarget {
    }

    /**
     * Converter whose constructor deliberately throws an exception.
     */
    public static final class FaultyConverter implements Converter<FaultyTarget> {

        public FaultyConverter() {
            throw new IllegalStateException("Intentional failure in converter constructor");
        }

        @Override
        public FaultyTarget convert(String value) {
            // never reached
            return null;
        }
    }

//     class Dummy {
    }

    private static Stream<Arguments> basicTypeProvider() {
        return Stream.of(Arguments.of(String.class, null), Arguments.of(Integer.class, null), Arguments.of(int.class, null));
    }

    private static Stream<Arguments> wrapperTypeProvider() {
        return Stream.of(Arguments.of(Boolean.class, null), Arguments.of(Double.class, null));
    }

    private static Stream<Arguments> primitiveOtherProvider() {
        return Stream.of(Arguments.of(boolean.class, null), Arguments.of(long.class, null));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(LocalDate.class), Arguments.of(Void.class));
    }

    private static Stream<Arguments> collectionTypeProvider() {
        return Stream.of(Arguments.of(List.class), Arguments.of(Set.class));
    }

//     @Test
//     void getConverterForInteger_shouldReturnPresentConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<Converter<Integer>> converterOpt = config.getConverter(Integer.class);
//         assertTrue(converterOpt.isPresent(), "Converter for Integer should be present");
//         Converter<Integer> converter = converterOpt.get();
//         assertEquals(123, converter.convert("123"));
//     }

//     @Test
//     void getConverterForBoolean_shouldReturnPresentConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<Converter<Boolean>> converterOpt = config.getConverter(Boolean.class);
//         assertTrue(converterOpt.isPresent(), "Converter for Boolean should be present");
//         Converter<Boolean> converter = converterOpt.get();
//         assertTrue(converter.convert("true"));
//         assertFalse(converter.convert("false"));
//     }

//     @Test
//     void getConverterForUnsupportedType_shouldReturnEmptyOptional() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         class Dummy {
//         }
//         Optional<Converter<Dummy>> converterOpt = config.getConverter(Dummy.class);
//         assertFalse(converterOpt.isPresent(), "Converter for Dummy should be empty");
//     }

//     @Test
//     void getConverterResultCanBeUsedByConfigConvertMethod() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<Converter<Long>> converterOpt = config.getConverter(Long.class);
//         assertTrue(converterOpt.isPresent());
//         Long value = converterOpt.get().convert("987654321");
//         assertEquals(987654321L, value.longValue());
//         Long valueViaConfig = config.convert("987654321", Long.class);
//         assertEquals(value, valueViaConfig);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => type={0}")
//     @MethodSource("basicTypeProvider")
//     void getConverter_basicTypes(Class<?> type, Class<? extends Converter<?>> expectedConverterClass) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<? extends Converter<?>> opt = config.getConverter(type);
//         assertTrue(opt.isPresent(), ("Converter for " + type.getName()) + " should be present");
//         Converter<?> converter = opt.get();
//         assertNotNull(converter, "Converter instance must not be null");
//         if (type == String.class) {
//             assertEquals("foo", converter.convert("foo"));
//         } else if ((type == Integer.class) || (type == int.class)) {
//             assertEquals(42, converter.convert("42"));
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => wrapper={0}")
//     @MethodSource("wrapperTypeProvider")
//     void getConverter_wrapperTypes(Class<?> type, Class<? extends Converter<?>> expectedConverterClass) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<? extends Converter<?>> opt = config.getConverter(type);
//         assertTrue(opt.isPresent(), ("Converter for " + type.getName()) + " should be present");
//         Converter<?> converter = opt.get();
//         assertNotNull(converter);
//         if (type == Boolean.class) {
//             assertTrue(((Boolean) (converter.convert("true"))));
//             assertFalse(((Boolean) (converter.convert("false"))));
//         } else if (type == Double.class) {
//             assertEquals(3.14, ((Double) (converter.convert("3.14"))), 1.0E-4);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => primitive={0}")
//     @MethodSource("primitiveOtherProvider")
//     void getConverter_primitiveOtherTypes(Class<?> type, Class<? extends Converter<?>> expectedConverterClass) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<? extends Converter<?>> opt = config.getConverter(type);
//         assertTrue(opt.isPresent(), ("Converter for " + type.getName()) + " should be present");
//         Converter<?> converter = opt.get();
//         assertNotNull(converter);
//         if (type == boolean.class) {
//             assertTrue(((Boolean) (converter.convert("true"))));
//         } else if (type == long.class) {
//             assertEquals(123456L, ((Long) (converter.convert("123456"))).longValue());
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => unsupported={0}")
//     @MethodSource("unsupportedTypeProvider")
//     void getConverter_unsupportedTypes(Class<?> type) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<? extends Converter<?>> opt = config.getConverter(type);
//         assertFalse(opt.isPresent(), ("Converter for unsupported type " + type.getName()) + " should be empty");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_enumType_returnsEnumConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<Converter<EnumSample>> opt = config.getConverter(io.smallrye.config.EnumSample.class);
//         assertTrue(opt.isPresent(), "Enum converter should be present");
//         Converter<EnumSample> converter = opt.get();
//         assertEquals(EnumSample.FIRST, converter.convert("FIRST"));
//         assertEquals(EnumSample.SECOND, converter.convert("SECOND"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => collection={0}")
//     @MethodSource("collectionTypeProvider")
//     void getConverter_collectionTypes(Class<?> collectionClass) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<? extends Converter<?>> opt = config.getConverter(collectionClass);
//         assertTrue(opt.isPresent(), ("Converter for collection type " + collectionClass.getName()) + " should be present");
//         @SuppressWarnings("unchecked")
//         Converter<Collection<String>> converter = ((Converter<Collection<String>>) (opt.get()));
//         Collection<String> result = converter.convert("a,b,c");
//         assertEquals(Arrays.asList("a", "b", "c"), new ArrayList<>(result));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_customRegisteredConverter_isReturned() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withConverter(SmallRyeConfig_getConverter_Test.CustomType.class, 0, new CustomTypeConverter()).build();
//         Optional<Converter<CustomType>> opt = config.getConverter(SmallRyeConfig_getConverter_Test.CustomType.class);
//         assertTrue(opt.isPresent(), "Custom converter should be present");
//         Converter<CustomType> converter = opt.get();
//         CustomType value = converter.convert("custom");
//         assertEquals("custom", value.getValue());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_nullArgument_throwsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(NullPointerException.class, () -> config.getConverter(null));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_primitiveVoid_throwsIllegalArgumentException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(IllegalArgumentException.class, () -> config.getConverter(void.class));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_arrayType_throwsUnsupportedOperationException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(UnsupportedOperationException.class, () -> config.getConverter(String[].class));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void getConverter_faultyConverter_initializationFailurePropagates() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withConverter(SmallRyeConfig_getConverter_Test.FaultyTarget.class, 0, new FaultyConverter());
//         SmallRyeConfig config = builder.build();
//         assertThrows(RuntimeException.class, () -> config.getConverter(FaultyTarget.class));
//     }
}