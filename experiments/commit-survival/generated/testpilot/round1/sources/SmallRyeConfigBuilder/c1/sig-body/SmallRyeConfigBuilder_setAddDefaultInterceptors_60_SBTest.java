package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_SBTest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // Prepare a property set that contains a default value and a profile‑specific value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("%dev.my.prop", "devValue");

        // Build a config with the default interceptor chain (addDefaultInterceptors = true)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(new PropertiesConfigSourceProvider(props))
                .setProfile("dev")               // activate the "dev" profile
                .build();

        // With the default interceptors the profile‑specific value should win
        assertEquals("devValue", configWithDefaults.getValue("my.prop", String.class));

        // Build a config with the default interceptor chain disabled
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(new PropertiesConfigSourceProvider(props))
                .setProfile("dev")
                .setAddDefaultInterceptors(false) // disable the default interceptors
                .build();

        // Without the default interceptors the profile placeholder is not processed,
        // therefore the plain property value is returned
        assertEquals("default", configWithoutDefaults.getValue("my.prop", String.class));
    }
}
