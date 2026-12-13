package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConverter_40_SBTest {

    // a simple custom type that has no built‑in converter
    private static class MyClass {
    }

    @Test
    public void testGetConverter() {
        // Build a config that registers a converter for Integer only
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withConverter(Integer.class, 100, (String s) -> Integer.valueOf(s))
                .build();

        // The Integer converter must be present and functional
        Optional<Converter<Integer>> intConverter = config.getConverter(Integer.class);
        assertTrue("Integer converter should be present", intConverter.isPresent());
        assertEquals("Converter should correctly parse the string", Integer.valueOf(42), intConverter.get().convert("42"));

        // No converter has been registered for MyClass, so the result must be empty
        Optional<Converter<MyClass>> myConverter = config.getConverter(MyClass.class);
        assertFalse("MyClass converter should be absent", myConverter.isPresent());
    }
}
