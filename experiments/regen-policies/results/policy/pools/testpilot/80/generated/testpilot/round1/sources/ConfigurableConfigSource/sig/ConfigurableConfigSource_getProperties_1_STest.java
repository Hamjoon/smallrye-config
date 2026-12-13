package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConfigurableConfigSource#getProperties()}.
 *
 * The default implementation of {@code getProperties()} in the
 * {@code ConfigurableConfigSource} interface is expected to return an
 * empty, non‑null map when the concrete implementation does not override it.
 */
public class ConfigurableConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        // Create a minimal ConfigurableConfigSource that does NOT override getProperties().
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                // No values are provided for this test source.
                return null;
            }
        };

        // Invoke the method under test.
        Map<String, String> properties = source.getProperties();

        // Verify that the returned map is non‑null and empty, as per the default contract.
        assertNotNull("The properties map should never be null", properties);
        assertTrue("The default properties map should be empty", properties.isEmpty());
    }
}
