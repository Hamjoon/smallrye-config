package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#convert(String, Class)}.
 */
public class SmallRyeConfig_convert_39_SBTest {

    // a simple type with no built‑in converter
    static class MyClass {
        final String value;
        MyClass(String v) { this.value = v; }
    }

    @Test
    public void testConvert() {
        // Build a config that contains the default converters
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // add system properties / env vars (not used here)
                .addDiscoveredConverters()   // load all built‑in converters
                .build();

        // 1. Normal conversion – Integer
        Integer intResult = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // 2. Normal conversion – Boolean (case‑insensitive)
        Boolean boolResult = config.convert("TrUe", Boolean.class);
        assertTrue(boolResult);

        // 3. Null value should return null (no conversion attempted)
        assertNull(config.convert(null, String.class));

        // 4. Attempt to convert to a type without a registered converter – expect IllegalArgumentException
        try {
            config.convert("some", MyClass.class);
            fail("Expected IllegalArgumentException because no converter is registered for MyClass");
        } catch (IllegalArgumentException expected) {
            // verify the message mentions the target type
            assertThat(expected.getMessage(), Matchers.containsString(MyClass.class.getName()));
        }
    }
}
