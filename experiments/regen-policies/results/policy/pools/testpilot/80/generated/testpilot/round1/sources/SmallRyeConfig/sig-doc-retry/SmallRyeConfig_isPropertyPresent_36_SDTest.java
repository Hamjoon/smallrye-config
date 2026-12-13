package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_36_SDTest {

    @Test
    public void testIsPropertyPresent() {
        // Create a simple ConfigSource that contains a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.unmodifiableMap(
                    new HashMap<String, String>() {{
                        put("my.prop", "someValue");
                    }});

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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it is consulted first
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Property that exists in the source should be reported as present
        assertTrue("Existing property should be reported as present",
                config.isPropertyPresent("my.prop"));

        // Property that does not exist should be reported as absent
        assertFalse("Non‑existing property should be reported as absent",
                config.isPropertyPresent("missing.prop"));
    }
}
