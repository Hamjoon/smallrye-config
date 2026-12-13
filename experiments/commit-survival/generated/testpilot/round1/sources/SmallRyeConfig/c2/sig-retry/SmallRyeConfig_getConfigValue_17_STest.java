package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_17_STest {

    @Test
    public void testGetConfigValue() {
        // ----- arrange -------------------------------------------------------
        // Create a simple ConfigSource that contains a single property.
        final String PROP_NAME = "my.prop";
        final String PROP_VALUE = "myValue";
        final String SOURCE_NAME = "my-test-source";
        final int SOURCE_ORDINAL = 500;

        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap(PROP_NAME, PROP_VALUE);

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return SOURCE_NAME;
            }

            @Override
            public int getOrdinal() {
                return SOURCE_ORDINAL;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig that only contains our test source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // use the current builder API
                .build();

        // ----- act -----------------------------------------------------------
        ConfigValue cv = config.getConfigValue(PROP_NAME);
        ConfigValue missing = config.getConfigValue("does.not.exist");

        // ----- assert --------------------------------------------------------
        // Verify the present property
        assertNotNull("ConfigValue should not be null for an existing property", cv);
        assertEquals("Property name must match", PROP_NAME, cv.getName());
        assertEquals("Property value must match", PROP_VALUE, cv.getValue());
        assertEquals("Raw value must match", PROP_VALUE, cv.getRawValue());
        assertEquals("Source name must match", SOURCE_NAME, cv.getSourceName());
        assertEquals("Source ordinal must match", SOURCE_ORDINAL, cv.getSourceOrdinal());

        // Verify that a missing property yields null
        assertNull("ConfigValue should be null for a missing property", missing);
    }
}
