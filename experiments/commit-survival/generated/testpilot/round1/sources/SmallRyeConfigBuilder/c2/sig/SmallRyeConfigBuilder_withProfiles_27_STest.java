package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_27_STest {

    @Test
    public void testWithProfiles() {
        // 1. Verify that the profiles set on the builder are exposed by the built config
        List<String> profiles = Arrays.asList("dev", "test");
        SmallRyeConfig configWithProfiles = new SmallRyeConfigBuilder()
                .withProfiles(profiles)
                .build();
        assertEquals("Builder should expose the profiles that were set", profiles, configWithProfiles.getProfiles());

        // 2. Verify that profile‑specific properties are resolved correctly
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "default");
        props.put("my.prop%dev", "devValue");
        props.put("my.prop%test", "testValue");

        // a) No profile – should return the default value
        SmallRyeConfig configNoProfile = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props).getConfigSources(null))
                .build();
        assertEquals("default", configNoProfile.getValue("my.prop", String.class));

        // b) Single profile “dev” – should return the dev‑specific value
        SmallRyeConfig configDev = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props).getConfigSources(null))
                .withProfiles(Collections.singletonList("dev"))
                .build();
        assertEquals("devValue", configDev.getValue("my.prop", String.class));

        // c) Multiple profiles “dev”, “test” – the first matching profile wins (dev in this case)
        SmallRyeConfig configDevThenTest = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props).getConfigSources(null))
                .withProfiles(Arrays.asList("dev", "test"))
                .build();
        assertEquals("devValue", configDevThenTest.getValue("my.prop", String.class));

        // d) Multiple profiles “test”, “dev” – now the first matching profile is “test”
        SmallRyeConfig configTestThenDev = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(props).getConfigSources(null))
                .withProfiles(Arrays.asList("test", "dev"))
                .build();
        assertEquals("testValue", configTestThenDev.getValue("my.prop", String.class));
    }
}
