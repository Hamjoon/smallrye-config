import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_Test {

    // Helper field used by testGenericParameterizedTypeIsHandledCorrectly()
    @SuppressWarnings("unused")
    private List<String> stringList;

    @Priority(50)
    class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(300)
    class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    @Priority(50)
//     class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(300)
//     class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    /**
     * Simple {@link Converter} implementation used for the tests.
     * The class is annotated with {@link Priority} so that the
     * {@code SmallRyeConfigBuilder.addConverter(Type, Converter, Map)} method
     * can obtain a non‑default priority value.
     */
    @Priority(200)
    static class MyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter without any @Priority annotation – should receive the default priority (100).
     */
    static class DummyConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with @Priority(200).
     */
    @Priority(200)
    static class PriorityConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with @Priority(300) – used to verify explicit priority overrides.
     */
    @Priority(300)
    static class PriorityAnnotatedConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with @Priority(100).
     */
    @Priority(100)
    static class PriorityConverter100 implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with @Priority(200).
     */
    @Priority(200)
    static class PriorityConverter200 implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    /**
     * Converter annotated with @Priority(350).
     */
    @Priority(350)
    static class PriorityConverter350 implements Converter<Object> {

        @Override
        public Object convert(String value) {
            return value;
        }
    }

    @Priority(50)
//     class LowPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Priority(300)
//     class HighPriorityConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

//     @Test
//     void addConverterAddsEntryWithCorrectPriority() {
//         // given
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = String.class;
//         Converter<String> converter = new MyStringConverter();
//         // when
//         SmallRyeConfigBuilder.addConverter(type, converter, converters);
//         // then
//         assertEquals(1, converters.size(), "The converters map should contain exactly one entry");
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertNotNull(stored, "The map must contain an entry for the supplied type");
//         // The inner class exposes the priority and the wrapped converter via public getters.
//         assertEquals(200, stored.getPriority(), "The priority should be taken from the @Priority annotation");
//         assertSame(converter, stored.getConverter(), "The stored converter must be the same instance that was supplied");
//     }

//     @Test
//     void addConverterOverridesExistingWhenHigherPriority() {
//         // given
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Integer.class;
//         // first converter with low priority
//         @Priority(50)
//         class LowPriorityConverter implements Converter<Integer> {
// 
//             @Override
//             public Integer convert(String value) {
//                 return Integer.valueOf(value);
//             }
//         }
//         Converter<Integer> low = new LowPriorityConverter();
//         SmallRyeConfigBuilder.addConverter(type, low, converters);
//         assertEquals(50, converters.get(type).getPriority());
//         // second converter with higher priority
//         @Priority(300)
//         class HighPriorityConverter implements Converter<Integer> {
// 
//             @Override
//             public Integer convert(String value) {
//                 return Integer.valueOf(value) + 1;
//             }
//         }
//         Converter<Integer> high = new HighPriorityConverter();
//         // when
//         SmallRyeConfigBuilder.addConverter(type, high, converters);
//         // then
//         assertEquals(1, converters.size(), "Only one entry should exist for the type");
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertNotNull(stored);
//         assertEquals(300, stored.getPriority(), "The higher‑priority converter should replace the previous one");
//         assertSame(high, stored.getConverter(), "The stored converter must be the high‑priority instance");
//     }

//     @Test
//     void addConverterWithoutPriorityUsesDefault() {
//         // given
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = String.class;
//         Converter<String> converter = new DummyConverter();
//         // when
//         SmallRyeConfigBuilder.addConverter(type, converter, converters);
//         // then
//         assertEquals(1, converters.size());
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertNotNull(stored);
//         // The default priority defined in SmallRyeConfigBuilder is 100
//         assertEquals(100, stored.getPriority(), "Converters without @Priority must get the default priority (100)");
//         assertSame(converter, stored.getConverter());
//     }

//     @Test
//     void addConverterWithPriorityAnnotation() {
//         // given
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Integer.class;
//         Converter<Integer> converter = new PriorityConverter();
//         // when
//         SmallRyeConfigBuilder.addConverter(type, converter, converters);
//         // then
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertNotNull(stored);
//         assertEquals(200, stored.getPriority(), "Priority should be read from @Priority(200)");
//         assertSame(converter, stored.getConverter());
//     }

//     @Test
//     void addConverterNullArgumentsThrowNPE() {
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = new HashMap<>();
//         Converter<Object> conv = new DummyConverter();
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(null, conv, map), "Null type must cause NPE");
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, null, map), "Null converter must cause NPE");
//         assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(Long.class, conv, null), "Null map must cause NPE");
//     }

//     @Test
//     void priorityReplacementHigherReplacesExisting() {
//         // given a map with a lower‑priority entry
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Double.class;
//         converters.put(type, new SmallRyeConfigBuilder.ConverterWithPriority(new PriorityConverter100(), 100));
//         // when a higher‑priority converter is added
//         Converter<Double> higher = new PriorityConverter200();
//         SmallRyeConfigBuilder.addConverter(type, higher, converters);
//         // then the map entry is replaced
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertEquals(200, stored.getPriority());
//         assertSame(higher, stored.getConverter());
//     }

//     @Test
//     void priorityReplacementLowerDoesNotReplaceExisting() {
//         // given a map with a higher‑priority entry
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Float.class;
//         converters.put(type, new SmallRyeConfigBuilder.ConverterWithPriority(new PriorityConverter200(), 200));
//         // when a lower‑priority converter is added
//         Converter<Float> lower = new PriorityConverter100();
//         SmallRyeConfigBuilder.addConverter(type, lower, converters);
//         // then the original entry stays unchanged
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertEquals(200, stored.getPriority());
//         assertNotSame(lower, stored.getConverter());
//     }

//     @Test
//     void overloadExplicitPriorityIsRespected() {
//         // given
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Short.class;
//         Converter<Short> converter = new DummyConverter();
//         // when using the three‑argument overload with explicit priority 250
//         SmallRyeConfigBuilder.addConverter(type, 250, converter, converters);
//         // then
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertNotNull(stored);
//         assertEquals(250, stored.getPriority(), "Explicit priority should be stored");
//         assertSame(converter, stored.getConverter());
//     }

//     @Test
//     void explicitPriorityOverridesAnnotation() {
//         // given a converter annotated with @Priority(300)
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Character.class;
//         Converter<Character> converter = new PriorityAnnotatedConverter();
//         // when the overload supplies priority 400
//         SmallRyeConfigBuilder.addConverter(type, 400, converter, converters);
//         // then the stored priority is 400, not the annotation value
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertEquals(400, stored.getPriority(), "Explicit argument must win over @Priority");
//         assertSame(converter, stored.getConverter());
//     }

//     @Test
//     void equalPriorityDoesNotReplaceExisting() {
//         // given a map with an entry of priority 200
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Long.class;
//         Converter<Long> original = new PriorityConverter200();
//         converters.put(type, new SmallRyeConfigBuilder.ConverterWithPriority(original, 200));
//         // when we add another converter with the same priority
//         Converter<Long> newConv = new PriorityConverter200();
//         SmallRyeConfigBuilder.addConverter(type, newConv, converters);
//         // then the original entry stays (no replacement)
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertEquals(200, stored.getPriority());
//         assertSame(original, stored.getConverter(), "When priorities are equal the existing entry must be kept");
//     }

//     @Test
//     void genericParameterizedTypeIsHandledCorrectly() throws NoSuchFieldException {
//         // Obtain a ParameterizedType representing List<String>
//         Field field = this.getClass().getDeclaredField("stringList");
//         Type paramType = field.getGenericType();
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Converter<List<String>> converter = new DummyConverter();
//         SmallRyeConfigBuilder.addConverter(paramType, converter, converters);
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(paramType);
//         assertNotNull(stored);
//         assertEquals(100, stored.getPriority(), "Default priority should be used for generic types");
//         assertSame(converter, stored.getConverter());
//     }

//     @Test
//     void overloadHigherPriorityReplacesExisting() {
//         // given a map with a lower‑priority entry (100)
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();
//         Type type = Short.class;
//         converters.put(type, new SmallRyeConfigBuilder.ConverterWithPriority(new PriorityConverter100(), 100));
//         // when adding a higher‑priority converter via overload (350)
//         Converter<Short> higher = new PriorityConverter350();
//         SmallRyeConfigBuilder.addConverter(type, 350, higher, converters);
//         // then the entry is replaced
//         SmallRyeConfigBuilder.ConverterWithPriority stored = converters.get(type);
//         assertEquals(350, stored.getPriority());
//         assertSame(higher, stored.getConverter());
//     }

//     @Test
//     void immutableMapThrowsUnsupportedOperationException() {
//         // Unmodifiable map case
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, new DummyConverter(), unmodifiable), "Adding to an unmodifiable map must throw UOE");
//         // Custom immutable map that throws on put()
//         Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> customImmutable = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Type, SmallRyeConfigBuilder.ConverterWithPriority>> entrySet() {
//                 return Collections.emptySet();
//             }
// 
//             @Override
//             public SmallRyeConfigBuilder.ConverterWithPriority put(Type key, SmallRyeConfigBuilder.ConverterWithPriority value) {
//                 throw new UnsupportedOperationException("custom immutable map");
//             }
//         };
//         assertThrows(UnsupportedOperationException.class, () -> SmallRyeConfigBuilder.addConverter(Integer.class, new DummyConverter(), customImmutable), "Custom immutable map must propagate the exception");
//     }
}