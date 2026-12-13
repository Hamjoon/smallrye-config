package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Minimal stub of the {@code Converter} functional interface that the
 * {@link SmallRyeConfigBuilder#addConverter(Type, int, Converter, Map)} method expects.
 * This is required only for the test compilation when the real
 * {@code io.smallrye.config.Converter} class is not present on the class‑path.
 */
@FunctionalInterface
interface Converter<T> {
    T convert(String value);
}

/**
 * Test class that verifies the behaviour of {@link SmallRyeConfigBuilder#addConverter}
 * with respect to priority handling.
 */
public class SmallRyeConfigBuilder_addConverter_43_SBTest {

    @Test
    public void testAddConverter() {
        // Prepare a map that will hold the converters
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> converters = new HashMap<>();

        // The type we are registering converters for
        Type type = String.class;

        // Three distinct converters (they just append a different suffix)
        Converter<String> conv1 = s -> s + "1";
        Converter<String> conv2 = s -> s + "2";
        Converter<String> conv3 = s -> s + "3";

        // 1️⃣ First addition – map is empty, should store conv1 with priority 100
        SmallRyeConfigBuilder.addConverter(type, 100, conv1, converters);
        assertEquals("Map should contain exactly one entry after first add", 1, converters.size());
        SmallRyeConfigBuilder.ConverterWithPriority entry = converters.get(type);
        assertNotNull("Entry must not be null after first add", entry);
        assertSame("Stored converter must be conv1", conv1, entry.converter);
        assertEquals("Stored priority must be 100", 100, entry.priority);

        // 2️⃣ Second addition – higher priority (200) should replace the existing one
        SmallRyeConfigBuilder.addConverter(type, 200, conv2, converters);
        assertEquals("Map size must stay 1 after replacement", 1, converters.size());
        entry = converters.get(type);
        assertNotNull("Entry must not be null after second add", entry);
        assertSame("Stored converter must be conv2 (higher priority)", conv2, entry.converter);
        assertEquals("Stored priority must be 200", 200, entry.priority);

        // 3️⃣ Third addition – lower priority (150) must NOT replace the current converter
        SmallRyeConfigBuilder.addConverter(type, 150, conv3, converters);
        assertEquals("Map size must stay 1 after ignored lower‑priority add", 1, converters.size());
        entry = converters.get(type);
        assertNotNull("Entry must not be null after third add", entry);
        assertSame("Stored converter must still be conv2 (higher priority retained)", conv2, entry.converter);
        assertEquals("Stored priority must still be 200", 200, entry.priority);
    }
}
