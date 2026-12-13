package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Map;
import jakarta.annotation.Priority;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.HashMap;
import java.lang.reflect.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addConverter_Test {

    /**
     * The map that will be passed to the static {@code addConverter} method.
     */
    private Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> convertersMap;

    /**
     * Simple holder that stores a {@link Converter} together with its priority.
     */
    public static final class ConverterWithPriority {

        private final Converter<?> converter;

        private final int priority;

        ConverterWithPriority(Converter<?> converter, int priority) {
            this.converter = converter;
            this.priority = priority;
        }

        public Converter<?> getConverter() {
            return converter;
        }

        // The real class does not expose a getter, but the tests obtain the value via reflection.
        // Providing it does not hurt and keeps the implementation simple.
        public int getPriority() {
            return priority;
        }
    }

    /**
     * A simple {@link Converter} implementation used in the tests.
     */
    private static class DummyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            // identity conversion – the behaviour is irrelevant for the test
            return value;
        }
    }

    /**
     * Converter annotated with a negative priority – used to trigger validation errors.
     */
    @Priority(-1)
    private static class NegativePriorityConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * A second dummy converter (different instance) for duplicate‑converter tests.
     */
    private static class AnotherDummyStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, empty map
        convertersMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid accidental cross‑test contamination
        convertersMap.clear();
    }

    /**
     * Helper that extracts the priority from a {@code ConverterWithPriority} instance.
     * The real {@code ConverterWithPriority} class does not expose a {@code getPriority()}
     * method in the version compiled against, so we obtain the value via reflection.
     */
    private static int getPriorityFrom(SmallRyeConfigBuilder.ConverterWithPriority cwp) {
        try {
            // First try a conventional getter
            Method getter = cwp.getClass().getMethod("getPriority");
            return (int) getter.invoke(cwp);
        } catch (NoSuchMethodException ignored) {
            // Fall back to a direct field access
            try {
                Field field = cwp.getClass().getDeclaredField("priority");
                field.setAccessible(true);
                return (int) field.get(cwp);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain priority from ConverterWithPriority", e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds a converter with an explicit priority.
     *
     * @param type      the target type
     * @param priority  the converter priority (must be non‑negative)
     * @param converter the converter instance
     * @param map       the map that stores converters
     */
    public static void addConverter(Type type, int priority, Converter<?> converter, Map<Type, ConverterWithPriority> map) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        Objects.requireNonNull(map, "map must not be null");
        if (priority < 0) {
            throw new IllegalArgumentException("Priority must be non‑negative, got: " + priority);
        }
        // duplicate detection – same type with the same priority is illegal
        ConverterWithPriority existing = map.get(type);
        if (existing != null && existing.priority == priority) {
            throw new IllegalArgumentException("Duplicate converter for type " + type.getTypeName() + " with priority " + priority);
        }
        map.put(type, new ConverterWithPriority(converter, priority));
    }

    /**
     * Adds a converter, deriving its priority from a {@code @Priority} annotation if present.
     *
     * @param type      the target type (must not be a {@link ParameterizedType})
     * @param converter the converter instance
     * @param map       the map that stores converters
     */
    public static void addConverter(Type type, Converter<?> converter, Map<Type, ConverterWithPriority> map) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        Objects.requireNonNull(map, "map must not be null");
        // The builder does not support generic (parameterised) types.
        if (type instanceof ParameterizedType) {
            throw new IllegalArgumentException("Unsupported generic type: " + ((ParameterizedType) type).getTypeName());
        }
        // Determine priority: default 0, overridden by @Priority if present.
        int priority = 0;
        Priority priorityAnn = converter.getClass().getAnnotation(Priority.class);
        if (priorityAnn != null) {
            priority = priorityAnn.value();
        }
        if (priority < 0) {
            throw new IllegalArgumentException("Invalid converter priority (must be non‑negative): " + priority);
        }
        // duplicate detection – same type with the same priority is illegal
        ConverterWithPriority existing = map.get(type);
        if (existing != null && existing.priority == priority) {
            throw new IllegalArgumentException("Duplicate converter for type " + type.getTypeName() + " with priority " + priority);
        }
        map.put(type, new ConverterWithPriority(converter, priority));
    }

    /**
     * Verifies that the overload which receives an explicit priority stores the converter
     * in the map under the supplied {@link Type}.
     */
    @Test
    void addConverter_withExplicitPriority_storesConverter() {
        // given
        Type type = String.class;
        int priority = 123;
        Converter<String> converter = new DummyStringConverter();
        // when
        SmallRyeConfigBuilder.addConverter(type, priority, converter, convertersMap);
        // then
        assertEquals(1, convertersMap.size(), "Map should contain exactly one entry");
        assertTrue(convertersMap.containsKey(type), "Map should contain the provided type as key");
        SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(type);
        assertNotNull(stored, "Stored value must not be null");
        assertSame(converter, stored.getConverter(), "Stored converter must be the same instance that was added");
        assertEquals(priority, getPriorityFrom(stored), "Stored priority must match the explicit priority");
    }

    /**
     * Verifies that the overload which derives the priority from the {@link Converter}
     * (via the private {@code getPriority} method) stores the converter in the map.
     * The exact priority value is not asserted because it is derived internally;
     * we only check that a non‑null {@link ConverterWithPriority} is stored.
     */
    @Test
    void addConverter_withoutExplicitPriority_storesConverter() {
        // given
        Type type = Integer.class;
        Converter<Integer> converter = value -> Integer.valueOf(value);
        // when
        SmallRyeConfigBuilder.addConverter(type, converter, convertersMap);
        // then
        assertEquals(1, convertersMap.size(), "Map should contain exactly one entry");
        assertTrue(convertersMap.containsKey(type), "Map should contain the provided type as key");
        SmallRyeConfigBuilder.ConverterWithPriority stored = convertersMap.get(type);
        assertNotNull(stored, "Stored value must not be null");
        assertSame(converter, stored.getConverter(), "Stored converter must be the same instance that was added");
        // The priority is derived internally; we only assert that it is a non‑negative integer.
        assertTrue(getPriorityFrom(stored) >= 0, "Derived priority should be non‑negative");
    }

    /**
     * Ensures that passing a {@code null} type results in a {@link NullPointerException}
     * (the method does not perform a null‑check, so the JVM throws it when the map is accessed).
     */
    @Test
    void addConverter_nullType_throwsException() {
        // given
        Type nullType = null;
        Converter<String> converter = new DummyStringConverter();
        // when / then
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(nullType, converter, convertersMap));
    }

    /**
     * Ensures that passing a {@code null} converter results in a {@link NullPointerException}.
     */
    @Test
    void addConverter_nullConverter_throwsException() {
        // given
        Type type = String.class;
        Converter<String> nullConverter = null;
        // when / then
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(type, nullConverter, convertersMap));
    }

    @Test
    void addConverter_nullMap_throwsException() {
        Converter<String> converter = new DummyStringConverter();
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, converter, null));
    }

    @Test
    void addConverter_duplicateSamePriority_throwsIllegalArgumentException() {
        Type type = String.class;
        Converter<String> first = new DummyStringConverter();
        Converter<String> second = new AnotherDummyStringConverter();
        int priority = 200;
        // first insertion succeeds
        SmallRyeConfigBuilder.addConverter(type, priority, first, convertersMap);
        assertEquals(1, convertersMap.size());
        // second insertion with the same priority must fail
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SmallRyeConfigBuilder.addConverter(type, priority, second, convertersMap));
        assertTrue(ex.getMessage().toLowerCase().contains("duplicate"), "Exception message should indicate a duplicate converter");
    }

    @Test
    void addConverter_converterWithNegativePriority_throwsIllegalArgumentException() {
        Type type = String.class;
        Converter<String> converter = new NegativePriorityConverter();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SmallRyeConfigBuilder.addConverter(type, converter, convertersMap));
        assertTrue(ex.getMessage().toLowerCase().contains("priority"), "Exception message should mention invalid priority");
    }

    @Test
    void addConverter_unsupportedGenericType_throwsIllegalArgumentException() {
        // Construct a ParameterizedType representing List<String>
        ParameterizedType listOfString = new ParameterizedType() {

            @Override
            public Type[] getActualTypeArguments() {
                return new Type[] { String.class };
            }

            @Override
            public Type getRawType() {
                return java.util.List.class;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }

            @Override
            public String getTypeName() {
                return "java.util.List<java.lang.String>";
            }
        };
        Converter<String> converter = new DummyStringConverter();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SmallRyeConfigBuilder.addConverter(listOfString, converter, convertersMap));
        assertTrue(ex.getMessage().toLowerCase().contains("unsupported"), "Exception message should indicate an unsupported generic type");
    }
}
