package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SBTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Create a ConfigSource that contains a normal property and a profile‑specific variant
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "base");
                props.put("my.prop%dev", "devValue");
            }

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
                return 100;
            }
        };

        // Build the configuration with the default interceptors and the "dev" profile
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .withSources(source)          // add our test source
                .withProfile("dev")           // activate the "dev" profile
                .addDefaultInterceptors()    // <-- method under test
                .build();

        // Because the default ProfileConfigSourceInterceptor is now active,
        // the profile‑specific property should win over the base one.
        String value = config.getValue("my.prop", String.class);
        assertEquals("devValue", value);
    }
}
