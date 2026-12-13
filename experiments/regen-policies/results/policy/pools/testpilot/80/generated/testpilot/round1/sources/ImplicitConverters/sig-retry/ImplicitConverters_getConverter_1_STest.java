package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitConverters_getConverter_1_STest {

    @Test
    public void testGetConverter() {
        // Known implicit conversion – java.time.Duration
        Converter<Duration> durationConverter = ImplicitConverters.getConverter(Duration.class);
        assertNotNull("Converter for Duration should not be null", durationConverter);
        Duration parsed = durationConverter.convert("PT15M"); // ISO‑8601 format
        assertEquals("Converter should correctly parse the duration string", Duration.ofMinutes(15), parsed);

        // Unknown type – String (no implicit converter defined)
        Converter<String> stringConverter = ImplicitConverters.getConverter(String.class);
        assertNull("Converter for String should be null because no implicit converter exists", stringConverter);
    }
}
