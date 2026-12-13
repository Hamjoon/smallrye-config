package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class SmallRyeConfigBuilder_withProfile_26_STest {

    @Test
    public void testWithProfile() {
        // Prepare a set of properties that contain a default value and a profile‑specific value
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("my.prop%test", "profile");

        // Build the configuration, adding the properties source and selecting the profile "test"
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props))
                .withProfile("test")
                .build();

        // The profile‑specific value should win over the default one
        assertEquals("profile", config.getValue("my.prop", String.class));

        // The builder should expose the selected profile via SmallRyeConfig#getProfile()
        assertEquals("test", config.getProfile());
    }
}
