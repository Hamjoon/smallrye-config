package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import java.lang.reflect.Type;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_getConverters_45_SBTest {

    @Test
    public void testGetConverters() {
        // Create a new builder – it should be initialized with the default converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the converters map
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = builder.getConverters();

        // The map must never be null
        assertNotNull("Converters map should not be null", converters);

        // The default Integer converter must be present
        assertThat("Converters should contain a mapping for Integer.class",
                converters.keySet(), Matchers.hasItem(Integer.class));

        // Retrieve the Integer converter entry
        SmallRyeConfigBuilder.ConverterWithPriority intEntry = converters.get(Integer.class);
        assertNotNull("Converter entry for Integer.class should not be null", intEntry);

        // The entry implements Converter, so we can use it to convert a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> intConverter = (Converter<Integer>) intEntry;

        Integer converted = intConverter.convert("123");
        assertEquals("Converter should correctly convert \"123\" to Integer 123",
                Integer.valueOf(123), converted);
    }
}
