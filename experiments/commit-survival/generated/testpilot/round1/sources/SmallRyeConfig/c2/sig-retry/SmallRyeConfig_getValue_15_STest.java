package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Converter)}.
 */
public class SmallRyeConfig_getValue_15_STest {

    @Test
    public void testGetValue() {
        // Create a simple ConfigSource that provides two properties.
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "123");
            private final Map<String, String> extra = Collections.singletonMap("flag", "true");

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                // Merge the two maps for simplicity.
                return Collections.unmodifiableMap(
                        new java.util.HashMap<String, String>() {{
                            putAll(props);
                            putAll(extra);
                        }});
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify integer conversion.
        int intValue = config.getValue("my.prop", Converters.INTEGER);
        assertEquals("The integer value should be 123", 123, intValue);

        // 2. Verify boolean conversion.
        boolean boolValue = config.getValue("flag", Converters.BOOLEAN);
        assertTrue("The boolean value should be true", boolValue);

        // 3. Verify that a missing property results in NoSuchElementException.
        try {
            config.getValue("missing.prop", Converters.STRING);
            fail("Expected NoSuchElementException for a missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
