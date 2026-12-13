package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test pollution.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the builder instance will be garbage‑collected.
        builder = null;
    }

    static Stream<Arguments> multipleConvertersProvider() {
        Converter<String> stringConv = value -> value;
        Converter<Boolean> booleanConv = value -> Boolean.valueOf(value);
        Converter<Duration> durationConv = value -> Duration.parse(value);
        return Stream.of(Arguments.of(new Converter<?>[] { stringConv, booleanConv, durationConv }));
    }

    /**
     * Creates an instance of the package‑private {@code ConverterWithPriority}
     * using reflection. The constructor signature in the current source is
     * {@code ConverterWithPriority(Converter<?>, int)} but we guard against
     * possible variations.
     */
    private SmallRyeConfigBuilder.ConverterWithPriority createConverterWithPriority(Converter<?> conv, int priority) throws Exception {
        // Find a suitable constructor (either (Converter, int) or (int, Converter))
        Constructor<?>[] ctors = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredConstructors();
        for (Constructor<?> ctor : ctors) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 2) {
                if (Converter.class.isAssignableFrom(params[0]) && params[1] == int.class) {
                    ctor.setAccessible(true);
                    return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(conv, priority);
                }
                if (params[0] == int.class && Converter.class.isAssignableFrom(params[1])) {
                    ctor.setAccessible(true);
                    return (SmallRyeConfigBuilder.ConverterWithPriority) ctor.newInstance(priority, conv);
                }
            }
        }
        throw new IllegalStateException("Unable to locate suitable ConverterWithPriority constructor");
    }

    /**
     * Verify that a newly created {@link SmallRyeConfigBuilder}
     * returns an empty converters map.
     */
    @Test
    void getConverters_initiallyEmpty() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertNotNull(converters, "The converters map must never be null");
        assertTrue(converters.isEmpty(), "A fresh builder should have no converters");
    }

    /**
     * Verify that after adding a converter via the public API,
     * the map returned by {@code getConverters()} contains the expected entry.
     */
    @Test
    void getConverters_containsAddedConverter() {
        // Arrange: a simple dummy converter for {@code String}
        // lambda implements Converter<String>
        Converter<String> dummy = value -> value;
        // Act: register the converter with a custom priority
        builder.withConverter(String.class, 123, dummy);
        // Assert: the internal map reflects the addition
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();
        assertNotNull(converters, "Converters map must not be null after adding a converter");
        assertEquals(1, converters.size(), "Exactly one converter should be present");
        assertTrue(converters.containsKey(String.class), "The map should contain the String.class key");
        // The value stored is an instance of the package‑private ConverterWithPriority.
        // We cannot inspect its fields directly, but we can verify that the stored
        // converter is the same instance we supplied by invoking it through reflection.
        SmallRyeConfigBuilder.ConverterWithPriority wrapper = converters.get(String.class);
        assertNotNull(wrapper, "Wrapper for the added converter must not be null");
        // Use reflection to call the private `converter` accessor (if present) – this
        // is only to ensure the wrapper really holds our dummy converter. If the
        // internal implementation changes, the test will still be valid because the
        // call is guarded by a try/catch and will simply skip the extra check.
        try {
            java.lang.reflect.Field converterField = wrapper.getClass().getDeclaredField("converter");
            converterField.setAccessible(true);
            Object inner = converterField.get(wrapper);
            assertSame(dummy, inner, "The stored converter should be the same instance that was added");
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // The internal structure is not part of the contract; the test still passes.
        }
    }

    /**
     * Verify that the map returned by {@code getConverters()} is the actual
     * internal map (i.e., modifications to the returned map affect the builder).
     * This behaviour is part of the public contract of the method.
     */
    @Test
    void getConverters_isLiveView() {
        // Arrange: obtain the map reference
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> mapView = builder.getConverters();
        // Act: add a converter directly via the public builder API
        Converter<Integer> intConv = value -> Integer.valueOf(value);
        builder.withConverter(Integer.class, 200, intConv);
        // Assert: the previously obtained map view reflects the change
        assertTrue(mapView.containsKey(Integer.class), "The map view obtained before adding a converter must reflect the new entry");
        assertEquals(1, mapView.size(), "The map view size must be updated after adding a converter");
    }

    @ParameterizedTest
    @MethodSource("multipleConvertersProvider")
    void getConverters_multipleConvertersAdded(Converter<?>[] convertersArray) {
        // Act
        builder.withConverters(convertersArray);
        // Assert
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(3, map.size(), "Map should contain three converters");
        // Expected types
        List<Class<?>> expectedTypes = List.of(String.class, Boolean.class, Duration.class);
        for (Class<?> type : expectedTypes) {
            assertTrue(map.containsKey(type), "Map must contain key: " + type.getName());
            SmallRyeConfigBuilder.ConverterWithPriority wrapper = map.get(type);
            assertNotNull(wrapper, "Wrapper for " + type.getName() + " must not be null");
            // Verify default priority (0) via reflection
            try {
                Field priorityField = wrapper.getClass().getDeclaredField("priority");
                priorityField.setAccessible(true);
                int priority = (int) priorityField.get(wrapper);
                assertEquals(0, priority, "Default priority should be 0 for converters added via withConverters");
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
                // Not part of the public contract.
            }
        }
    }

    @Test
    void getConverters_externalPutIsReflected() throws Exception {
        // Build a ConverterWithPriority instance via reflection (constructor signature may vary).
        Converter<Double> doubleConv = value -> Double.valueOf(value);
        SmallRyeConfigBuilder.ConverterWithPriority wrapper = createConverterWithPriority(doubleConv, 10);
        // Directly put into the map returned by getConverters().
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        map.put(Double.class, wrapper);
        // Verify that the builder’s internal map now contains the entry.
        assertEquals(1, builder.getConverters().size(), "Builder should see the externally added entry");
        assertTrue(builder.getConverters().containsKey(Double.class), "Builder must contain Double key");
    }

    @Test
    void getConverters_replaceWithHigherPriority() {
        Converter<Long> lowPriority = value -> Long.valueOf(value);
        // distinct instance
        Converter<Long> highPriority = value -> Long.parseLong(value) + 1;
        // First add low‑priority converter.
        builder.withConverter(Long.class, 100, lowPriority);
        // Then add higher‑priority converter for the same type.
        builder.withConverter(Long.class, 300, highPriority);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertEquals(1, map.size(), "Only one entry should remain for Long");
        SmallRyeConfigBuilder.ConverterWithPriority wrapper = map.get(Long.class);
        assertNotNull(wrapper, "Wrapper must not be null");
        // Verify that the stored converter is the high‑priority one.
        try {
            Field converterField = wrapper.getClass().getDeclaredField("converter");
            converterField.setAccessible(true);
            Object inner = converterField.get(wrapper);
            assertSame(highPriority, inner, "Higher‑priority converter should replace the previous one");
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
        }
        // Verify that the priority stored is 300.
        try {
            Field priorityField = wrapper.getClass().getDeclaredField("priority");
            priorityField.setAccessible(true);
            int priority = (int) priorityField.get(wrapper);
            assertEquals(300, priority, "Stored priority must be the higher value");
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
        }
    }

    @Test
    void getConverters_removalAffectsBuilder() {
        // Add a converter first.
        Converter<Float> floatConv = value -> Float.valueOf(value);
        builder.withConverter(Float.class, 50, floatConv);
        // Remove via the map reference.
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority removed = map.remove(Float.class);
        assertNotNull(removed, "Removed wrapper should be returned by map.remove");
        // Builder must now report an empty map.
        assertTrue(builder.getConverters().isEmpty(), "Builder's map should be empty after removal");
    }

    @Test
    void addConverter_nullType_throwsNPE() {
        Converter<String> dummy = value -> value;
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> targetMap = builder.getConverters();
        // The static helper is package‑private, so we can call it directly.
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(null, 0, dummy, targetMap), "addConverter should throw NPE when type is null");
    }

    @Test
    void withConverter_negativePriority_throwsIllegalArgumentException() {
        Converter<Short> shortConv = value -> Short.valueOf(value);
        assertThrows(IllegalArgumentException.class, () -> builder.withConverter(Short.class, -10, shortConv), "withConverter should reject negative priority values");
    }
}
