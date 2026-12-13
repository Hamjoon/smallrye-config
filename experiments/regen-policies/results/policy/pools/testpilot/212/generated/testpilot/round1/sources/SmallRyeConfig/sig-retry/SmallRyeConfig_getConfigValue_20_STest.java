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

public class SmallRyeConfig_getConfigValue_20_STest {

    @Test
    public void testGetConfigValue() {
        // ----- arrange -------------------------------------------------------
        // a simple ConfigSource that provides a single property
        final String propName = "my.prop";
        final String propValue = "myValue";
        final String sourceName = "my-test-source";
        final int sourceOrdinal = 500;

        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap(propName, propValue);

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return sourceName;
            }

            @Override
            public int getOrdinal() {
                return sourceOrdinal;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // build a SmallRyeConfig that only contains the above source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ----- act -----------------------------------------------------------
        ConfigValue cvPresent = config.getConfigValue(propName);
        ConfigValue cvMissing = config.getConfigValue("does.not.exist");

        // ----- assert --------------------------------------------------------
        // present property
        assertNotNull("ConfigValue should not be null for an existing property", cvPresent);
        assertEquals("Property name must match", propName, cvPresent.getName());
        assertEquals("Property value must match", propValue, cvPresent.getValue());
        assertEquals("Source name must match", sourceName, cvPresent.getSourceName());
        assertEquals("Source ordinal must match", sourceOrdinal, cvPresent.getSourceOrdinal());

        // missing property
        assertNull("ConfigValue must be null for a missing property", cvMissing);
    }
}
