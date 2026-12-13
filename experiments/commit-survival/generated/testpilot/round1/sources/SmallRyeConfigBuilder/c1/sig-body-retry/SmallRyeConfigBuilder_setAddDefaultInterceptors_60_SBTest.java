package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_SBTest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // Prepare a property set that contains a default value and a profile‑specific value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("%dev.my.prop", "devValue");

        // Convert the Map to a Properties instance – this is what PropertiesConfigSource expects
        Properties properties = new Properties();
        properties.putAll(props);

        // Build a config with the default interceptor chain (addDefaultInterceptors = true)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .addConfigSource(new PropertiesConfigSource(properties, 100, "test"))
                .setProfile("dev")               // activate the "dev" profile
                .build();

        // With the default interceptors the profile‑specific value should win
        assertEquals("devValue", configWithDefaults.getValue("my.prop", String.class));

        // Build a config with the default interceptor chain disabled
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .addConfigSource(new PropertiesConfigSource(properties, 100, "test"))
                .setProfile("dev")
                .setAddDefaultInterceptors(false) // disable the default interceptors
                .build();

        // Without the default interceptors the profile placeholder is not processed,
        // therefore the plain property value is returned
        assertEquals("default", configWithoutDefaults.getValue("my.prop", String.class));
    }
}
