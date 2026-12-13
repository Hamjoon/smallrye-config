package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getConverters_45_SBTest {

    @Test
    public void testGetConverters() throws Exception {
        // Create a fresh builder and make sure the built‑in converters are loaded.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                // the built‑in converters are discovered via the ServiceLoader,
                // so we have to trigger that discovery explicitly.
                .addDiscoveredConverters();

        // -----------------------------------------------------------------
        // 1. Verify that the builder already contains some default converters
        // -----------------------------------------------------------------
        Map<Type, ?> initialConverters = builder.getConverters();
        assertNotNull("Converters map should never be null", initialConverters);
        // Integer is a standard built‑in converter; its presence proves defaults are loaded
        assertTrue("Default converters should contain Integer.class",
                initialConverters.containsKey(Integer.class));

        // -----------------------------------------------------------------
        // 2. Register a custom converter and verify it appears in the map
        // -----------------------------------------------------------------
        // a simple user‑defined type
        class MyType {
            final String value;
            MyType(String v) { this.value = v; }
        }

        // a converter for MyType
        Converter<MyType> myConverter = (String s) -> new MyType(s);

        // register the converter with priority 0 (the API used by SmallRyeConfigBuilder)
        builder.withConverter(MyType.class, 0, myConverter);

        // fetch the map again and check the custom entry
        Map<Type, ?> afterConverters = builder.getConverters();
        assertTrue("Custom converters should be added to the map",
                afterConverters.containsKey(MyType.class));

        // -----------------------------------------------------------------
        // 3. Ensure the stored object actually performs conversion
        // -----------------------------------------------------------------
        Object stored = afterConverters.get(MyType.class);
        assertNotNull("Stored converter instance must not be null", stored);

        // The stored object implements org.eclipse.microprofile.config.spi.Converter,
        // but its concrete type is package‑private. Use reflection to invoke convert().
        Method convertMethod = stored.getClass().getMethod("convert", String.class);
        Object result = convertMethod.invoke(stored, "test-value");

        assertTrue("Result of conversion should be a MyType instance", result instanceof MyType);
        assertEquals("Converter should return the original string as the value",
                "test-value", ((MyType) result).value);
    }
}
