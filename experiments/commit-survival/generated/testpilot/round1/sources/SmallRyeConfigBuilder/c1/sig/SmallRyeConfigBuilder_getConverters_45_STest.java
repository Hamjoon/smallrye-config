package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.spi.Converter;
import java.lang.reflect.Type;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getConverters_45_STest {

    // a simple custom type used for the custom‑converter part of the test
    static class MyType {
        // no fields needed
    }

    @Test
    public void testGetConverters() {
        // Build a fresh configuration builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // 1️⃣ Verify that the default converters are present
        Map<Type, ?> defaultConverters = builder.getConverters();
        assertNotNull("The converters map must not be null", defaultConverters);
        // SmallRye ships with a built‑in Integer converter
        assertTrue("Default converters should contain Integer.class",
                defaultConverters.containsKey(Integer.class));
        // And a String converter
        assertTrue("Default converters should contain String.class",
                defaultConverters.containsKey(String.class));

        // 2️⃣ Add a custom converter for MyType and verify it appears in the map
        Converter<MyType> myTypeConverter = value -> new MyType();
        // priority 100 is arbitrary – just needs to be a valid int
        builder.withConverter(MyType.class, 100, myTypeConverter);

        Map<Type, ?> afterAddConverters = builder.getConverters();
        assertNotNull("The converters map after adding must not be null", afterAddConverters);
        assertTrue("Custom converters should contain MyType.class after registration",
                afterAddConverters.containsKey(MyType.class));

        // The object stored in the map is a ConverterWithPriority; we only need to
        // ensure it is the same instance we supplied (or at least not null)
        Object stored = afterAddConverters.get(MyType.class);
        assertNotNull("Stored converter for MyType must not be null", stored);
        // The stored object implements the Converter interface, so we can cast safely
        assertTrue("Stored object should be a Converter", stored instanceof Converter);
        @SuppressWarnings("unchecked")
        Converter<MyType> retrieved = (Converter<MyType>) stored;
        // Verify that the retrieved converter behaves as expected
        MyType instance = retrieved.convert("any");
        assertNotNull("Converter should create a MyType instance", instance);
    }
}
