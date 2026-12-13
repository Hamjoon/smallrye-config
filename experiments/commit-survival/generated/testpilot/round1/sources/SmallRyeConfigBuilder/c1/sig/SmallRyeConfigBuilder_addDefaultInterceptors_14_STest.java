package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_14_STest {

    @Test
    public void testAddDefaultInterceptors() {
        // Prepare a simple property map with a profile‑specific entry
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "base");
        props.put("my.prop%dev", "devValue"); // profile‑specific value

        // Build the configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                // add the map as a config source
                .withSources(new PropertiesConfigSourceProvider(props).getConfigSources(null))
                // set the active profile to "dev"
                .setProfile("dev");

        // Verify the fluent return value of addDefaultInterceptors()
        SmallRyeConfigBuilder returned = builder.addDefaultInterceptors();
        assertSame("addDefaultInterceptors should return the same builder instance", builder, returned);

        // Build the config and check that the profile interceptor is active
        SmallRyeConfig config = builder.build();

        // The value should be resolved from the %dev profile entry
        String value = config.getValue("my.prop", String.class);
        assertEquals("devValue", value);
    }
}
