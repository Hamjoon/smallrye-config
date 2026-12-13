package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_26_STest {

    @Test
    public void testWithProfile() {
        // Prepare a config source that contains a default value and a profile‑specific value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("my.prop%dev", "devValue"); // value that should be visible when profile = "dev"

        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal so that this source wins over any defaults
                return 275;
            }
        };

        // Build the configuration with the profile "dev"
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withProfile("dev")
                .build();

        // The profile‑specific value must be returned
        assertEquals("devValue", config.getValue("my.prop", String.class));

        // Verify that the profile is correctly stored in the config instance
        assertEquals("dev", config.getProfile());
    }
}
