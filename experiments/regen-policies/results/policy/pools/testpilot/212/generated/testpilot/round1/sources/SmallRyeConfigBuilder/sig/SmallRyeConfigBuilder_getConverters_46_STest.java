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
        // Create a fresh builder – it registers the built‑in converters automatically
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // 1. Verify that the default converters are present (e.g., Integer and Boolean)
        Map<Type, ConverterWithPriority> initialConverters = builder.getConverters();
        assertNotNull("Initial converters map must not be null", initialConverters);
        assertThat("Default converters should contain Integer.class",
                initialConverters.keySet(), hasItem((Type) Integer.class));
        assertThat("Default converters should contain Boolean.class",
                initialConverters.keySet(), hasItem((Type) Boolean.class));

        // 2. Register a custom converter for MyClass with a specific priority
        Converter<MyClass> myClassConverter = s -> new MyClass(s);
        int customPriority = 200;
        builder.withConverter(MyClass.class, customPriority, myClassConverter);

        // 3. Retrieve the converters again and verify that the custom one is present
        Map<Type, ConverterWithPriority> afterAddConverters = builder.getConverters();
        assertNotNull("Converters map after adding custom converter must not be null", afterAddConverters);
        assertThat("Custom converters should contain MyClass.class",
                afterAddConverters.keySet(), hasItem((Type) MyClass.class));

        // 4. (Optional) Verify that the stored ConverterWithPriority has the expected priority.
        // The priority field is package‑private; we access it via reflection to keep the test robust.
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
