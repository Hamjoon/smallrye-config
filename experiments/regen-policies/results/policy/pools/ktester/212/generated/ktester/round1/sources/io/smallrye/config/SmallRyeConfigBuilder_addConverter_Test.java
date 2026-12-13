import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_Test {

    /**
     * Map that will receive the converters during each test.
     */
//     private Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> convertersMap;

    @Priority(100)
    class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(500)
    class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    @Priority(100)
//     class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(500)
//     class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    @Priority(250)
    static class StringUpperCaseConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value == null ? null : value.toUpperCase();
        }
    }

    /**
     * Simple converter without any @Priority annotation – should use the default.
     */
    static class SimpleStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter with explicit @Priority(250).
     */
    @Priority(250)
    static class AnnotatedIntConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Low‑priority converter (priority = 50).
     */
    @Priority(50)
    static class LowPriorityLongConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    /**
     * High‑priority converter (priority = 300).
     */
    @Priority(300)
    static class HighPriorityLongConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value) + 1;
        }
    }

    /**
     * Existing converter used to pre‑populate the map (priority = 100).
     */
    @Priority(100)
    static class ExistingLongConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    /**
     * Converter with the same priority as the existing one (200).
     */
    @Priority(200)
    static class SamePriorityLongConverter implements Converter<Long> {

        @Override
        public Long convert(String value) {
            return Long.valueOf(value) * 2;
        }
    }

    @Priority(100)
//     class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(500)
//     class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        convertersMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        convertersMap.clear();
    }

    /**
     * Retrieves the priority stored inside a {@code ConverterWithPriority} instance
     * via reflection.
     */
//     private int getPriority(SmallRyeConfigBuilder.ConverterWithPriority cwp) {
//         try {
//             Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
//             f.setAccessible(true);
//             return (int) f.get(cwp);
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Unable to read priority via reflection", e);
//         }
//     }

    /**
     * Creates a {@code ConverterWithPriority} instance using the private constructor.
     */
//     private SmallRyeConfigBuilder.ConverterWithPriority createCWP(Converter<?> converter, int priority) {
//         try {
//             Constructor<?> ctor = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredConstructor(Converter.class, int.class);
//             ctor.setAccessible(true);
//             return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(converter, priority);
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Unable to instantiate ConverterWithPriority via reflection", e);
//         }
//     }

    /**
     * Verifies that a converter is added to the map with the priority taken from the
     * {@code @Priority} annotation.
     */
//     @Test
//     void addConverter_withAnnotatedPriority_addsEntryWithCorrectPriority() {
//         // GIVEN
//         Type targetType = String.class;
//         Converter<String> converter = new StringUpperCaseConverter();
//         // WHEN
//         SmallRyeConfigBuilder.addConverter(targetType, converter, convertersMap);
//         // THEN
//         assertEquals(1, convertersMap.size(), "Map should contain exactly one entry");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = convertersMap.get(targetType);
//         assertNotNull(entry, "Entry for the target type must be present");
//         assertSame(converter, entry.getConverter(), "Stored converter must be the one we supplied");
//         assertEquals(250, getPriority(entry), "Priority should match the @Priority value defined on the converter");
//     }

    /**
     * When a converter for the same type already exists, the implementation should keep the
     * one with the higher priority. This test adds a low‑priority converter first and then a
     * higher‑priority one and verifies that the map ends up containing the higher‑priority
     * converter.
     */
//     @Test
//     void addConverter_whenExistingEntryHasLowerPriority_isReplacedByHigherPriority() {
//         // GIVEN
//         Type targetType = Integer.class;
//         @Priority(100)
//         class LowPriorityConverter implements Converter<Integer> {
// 
//             @Override
//             public Integer convert(String value) {
//                 return Integer.valueOf(value);
//             }
//         }
//         @Priority(500)
//         class HighPriorityConverter implements Converter<Integer> {
// 
//             @Override
//             public Integer convert(String value) {
//                 return Integer.valueOf(value) + 1;
//             }
//         }
//         Converter<Integer> low = new LowPriorityConverter();
//         Converter<Integer> high = new HighPriorityConverter();
//         // First add the low‑priority converter
//         SmallRyeConfigBuilder.addConverter(targetType, low, convertersMap);
//         assertEquals(100, getPriority(convertersMap.get(targetType)), "Initial entry should have the low priority");
//         // WHEN – add a higher‑priority converter for the same type
//         SmallRyeConfigBuilder.addConverter(targetType, high, convertersMap);
//         // THEN – the map must now contain the high‑priority converter
//         assertEquals(1, convertersMap.size(), "Map must still contain a single entry");
//         SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(targetType);
//         assertSame(high, stored.getConverter(), "Converter with the higher priority should replace the previous one");
//         assertEquals(500, getPriority(stored), "Stored priority must be that of the higher‑priority converter");
//     }

    /**
     * Adds a converter when the map is empty; the priority is taken from {@code getPriority},
     * which falls back to {@link ConfigSourceInterceptorFactory#DEFAULT_PRIORITY} when the
     * converter has no {@code @Priority} annotation.
     */
//     @Test
//     void addConverter_withoutAnnotatedPriority_usesDefaultPriority() {
//         // GIVEN
//         Type targetType = String.class;
//         Converter<String> converter = new SimpleStringConverter();
//         // WHEN
//         SmallRyeConfigBuilder.addConverter(targetType, converter, convertersMap);
//         // THEN
//         assertEquals(1, convertersMap.size(), "Map should contain exactly one entry");
//         SmallRyeConfigBuilder.ConverterWithPriority entry = convertersMap.get(targetType);
//         assertNotNull(entry, "Entry for the target type must be present");
//         assertSame(converter, entry.getConverter(), "Stored converter must be the one we supplied");
//         assertEquals(ConfigSourceInterceptorFactory.DEFAULT_PRIORITY, getPriority(entry), "Priority should be the default when the converter lacks @Priority");
//     }

    /**
     * Adds a converter that carries a {@code @Priority} annotation; the derived priority
     * (250) is stored together with the converter.
     */
//     @Test
//     void addConverter_withAnnotatedPriority_storesAnnotatedPriority() {
//         // GIVEN
//         Type targetType = Integer.class;
//         Converter<Integer> converter = new AnnotatedIntConverter();
//         // WHEN
//         SmallRyeConfigBuilder.addConverter(targetType, converter, convertersMap);
//         // THEN
//         SmallRyeConfigBuilder.ConverterWithPriority entry = convertersMap.get(targetType);
//         assertNotNull(entry);
//         assertEquals(250, getPriority(entry), "Priority should match the @Priority value defined on the converter");
//     }

//     @Test
//     void addConverter_whenExistingHasHigherPriority_isIgnored() {
//         // GIVEN: map already contains a converter with priority 100
//         Type targetType = Long.class;
//         convertersMap.put(targetType, createCWP(new ExistingLongConverter(), 100));
//         // WHEN: attempt to add a lower‑priority converter (50)
//         SmallRyeConfigBuilder.addConverter(targetType, new LowPriorityLongConverter(), convertersMap);
//         // THEN: map unchanged
//         assertEquals(1, convertersMap.size());
//         SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(targetType);
//         assertTrue(stored.getConverter() instanceof ExistingLongConverter, "Existing higher‑priority converter must remain");
//         assertEquals(100, getPriority(stored));
//     }

//     @Test
//     void addConverter_whenExistingHasLowerPriority_isReplaced() {
//         // GIVEN: map already contains a converter with priority 100
//         Type targetType = Long.class;
//         convertersMap.put(targetType, createCWP(new ExistingLongConverter(), 100));
//         // WHEN: add a higher‑priority converter (300)
//         SmallRyeConfigBuilder.addConverter(targetType, new HighPriorityLongConverter(), convertersMap);
//         // THEN: entry replaced
//         assertEquals(1, convertersMap.size());
//         SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(targetType);
//         assertTrue(stored.getConverter() instanceof HighPriorityLongConverter, "Higher‑priority converter should replace the existing one");
//         assertEquals(300, getPriority(stored));
//     }

//     @Test
//     void addConverter_whenSamePriority_replacesExisting() {
//         // GIVEN: map already contains a converter with priority 200
//         Type targetType = Long.class;
//         convertersMap.put(targetType, createCWP(new ExistingLongConverter(), 200));
//         // WHEN: add another converter with the same priority (200)
//         SmallRyeConfigBuilder.addConverter(targetType, new SamePriorityLongConverter(), convertersMap);
//         // THEN: new converter replaces the old one
//         assertEquals(1, convertersMap.size());
//         SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(targetType);
//         assertTrue(stored.getConverter() instanceof SamePriorityLongConverter, "Converter with the same priority should replace the previous one");
//         assertEquals(200, getPriority(stored));
//     }

//     @Test
//     void addConverter_nullType_throwsException() {
//         Converter<String> converter = new SimpleStringConverter();
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(null, converter, convertersMap));
//     }

//     @Test
//     void addConverter_nullConverter_throwsException() {
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, null, convertersMap));
//     }

//     @Test
//     void addConverter_nullMap_throwsException() {
//         Converter<String> converter = new SimpleStringConverter();
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, converter, null));
//     }

//     @Test
//     void addConverter_nonClassType_throwsIllegalArgumentException() {
//         // Create a ParameterizedType representing List<String>
//         Type parameterizedType = new ArrayList<String>() {
//         }.getClass().getGenericSuperclass();
//         Converter<String> converter = new SimpleStringConverter();
//         assertThrows(IllegalArgumentException.class, () -> SmallRyeConfigBuilder.addConverter(parameterizedType, converter, convertersMap));
//     }

//     @Test
//     void addConverter_negativePriority_throwsIllegalArgumentException() {
//         Type targetType = String.class;
//         Converter<String> converter = new SimpleStringConverter();
//         // The overload with an explicit priority exists in SmallRyeConfigBuilder; we invoke it via reflection
//         assertThrows(IllegalArgumentException.class, () -> {
//             Method m = SmallRyeConfigBuilder.class.getDeclaredMethod("addConverter", Type.class, int.class, Converter.class, Map.class);
//             m.setAccessible(true);
//             m.invoke(null, targetType, -10, converter, convertersMap);
//         });
//     }

//     @Test
//     void addConverter_toUnmodifiableMap_throwsUnsupportedOperationException() {
//         Type targetType = String.class;
//         Converter<String> converter = new SimpleStringConverter();
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(targetType, converter, unmodifiable));
//     }
}