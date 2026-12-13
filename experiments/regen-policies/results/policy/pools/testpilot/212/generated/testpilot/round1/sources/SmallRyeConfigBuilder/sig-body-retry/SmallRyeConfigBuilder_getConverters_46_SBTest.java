package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Map;
import java.lang.reflect.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getConverters_46_SBTest {

    // A simple custom converter for Integer that doubles the parsed value.
    static class DoubleIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) * 2;
        }
    }

    @Test
    public void testGetConverters() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The map should be non‑null even before we add anything
        Map<Type, ?> initialMap = builder.getConverters();
        assertNotNull("Initial converters map must not be null", initialMap);

        // Remember the initial size so we can verify that our addition really changes it
        int initialSize = initialMap.size();

        // Register a custom converter for Integer with a high priority
        builder.withConverter(Integer.class, 200, new DoubleIntegerConverter());

        // Retrieve the converters map again
        Map<Type, ?> converters = builder.getConverters();

        // The map must still be non‑null
        assertNotNull("Converters map after registration must not be null", converters);

        // The map size must have increased by at least one (the custom converter)
        assertTrue("Converters map size should increase after adding a converter",
                converters.size() > initialSize);

        // The map must contain an entry for Integer.class
        assertTrue("Converters map should contain Integer.class as a key",
                converters.containsKey(Integer.class));

        // The stored object should be a ConverterWithPriority (internal class) that wraps our converter.
        // We cannot reference the internal type directly, but we can at least verify that the
        // toString of the stored object mentions our converter class, which indicates it was stored.
        Object wrapper = converters.get(Integer.class);
        assertNotNull("Wrapper for Integer converter must not be null", wrapper);
        assertTrue("Wrapper should contain our DoubleIntegerConverter",
                wrapper.toString().contains(DoubleIntegerConverter.class.getSimpleName()));
    }
}
