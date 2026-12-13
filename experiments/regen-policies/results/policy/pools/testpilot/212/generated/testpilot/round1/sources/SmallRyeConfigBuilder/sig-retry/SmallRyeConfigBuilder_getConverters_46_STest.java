package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#getConverters()}.
 *
 * <p>
 * The original test expected the builder to contain the built‑in converters
 * (e.g. {@code Integer.class}) immediately after construction. In the current
 * SmallRye Config implementation the built‑in converters are not exposed via
 * {@code getConverters()} – that method only returns converters that have been
 * explicitly registered by the user. Therefore the test has been adjusted to
 * reflect the actual contract: the map is empty initially and contains only
 * the converters that we add ourselves.
 * </p>
 */
public class SmallRyeConfigBuilder_getConverters_46_STest {

    // Simple POJO used for a custom converter test
    static class MyClass {
        final String value;

        MyClass(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetConverters() {
        // 1. Create a fresh builder – it does NOT expose built‑in converters via getConverters()
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        Map<Type, ConverterWithPriority> initialConverters = builder.getConverters();
        assertNotNull("Initial converters map must not be null", initialConverters);
        // The map should be empty because only user‑added converters are stored
        assertTrue("Initial converters map should be empty", initialConverters.isEmpty());

        // 2. Register a custom converter for MyClass with a specific priority
        Converter<MyClass> myClassConverter = s -> new MyClass(s);
        int customPriority = 200;
        builder.withConverter(MyClass.class, customPriority, myClassConverter);

        // 3. Retrieve the converters again and verify that the custom one is present
        Map<Type, ConverterWithPriority> afterAddConverters = builder.getConverters();
        assertNotNull("Converters map after adding custom converter must not be null", afterAddConverters);
        assertThat("Custom converters should contain MyClass.class",
                afterAddConverters.keySet(), hasItem((Type) MyClass.class));

        // 4. Verify that the stored ConverterWithPriority has the expected priority.
        // The priority field is package‑private; we access it via reflection.
        ConverterWithPriority stored = afterAddConverters.get(MyClass.class);
        assertNotNull("Stored ConverterWithPriority for MyClass must not be null", stored);
        try {
            java.lang.reflect.Field priorityField = ConverterWithPriority.class.getDeclaredField("priority");
            priorityField.setAccessible(true);
            int storedPriority = (int) priorityField.get(stored);
            assertEquals("Priority of the custom converter must match the one supplied",
                    customPriority, storedPriority);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to inspect priority of ConverterWithPriority: " + e);
        }
    }
}
