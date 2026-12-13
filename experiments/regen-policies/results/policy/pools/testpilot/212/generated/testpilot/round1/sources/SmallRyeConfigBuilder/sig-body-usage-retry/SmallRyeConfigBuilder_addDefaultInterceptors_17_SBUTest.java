package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests that {@link SmallRyeConfigBuilder#addDefaultInterceptors()} actually registers the
 * {@link ProfileConfigSourceInterceptor} (the most visible default interceptor). The test builds
 * two configurations – one without the default interceptors and one with them – and checks that
 * a profile‑specific property is resolved only when the interceptor is present.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SBUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // ---- Config sources -------------------------------------------------
        // Source that contains a profile‑specific property and a generic fallback.
        Map<String, String> props = new HashMap<>();
        props.put("my.prop%dev", "devValue");   // profile specific
        props.put("my.prop", "defaultValue");   // generic fallback
        // The constructor takes the map and a name (ordinal defaults to 100).
        PropertiesConfigSource mainSource = new PropertiesConfigSource(props, "main");

        // Source that defines the active profile (smallrye.profile = dev)
        Map<String, String> profile = new HashMap<>();
        profile.put("smallrye.profile", "dev");
        PropertiesConfigSource profileSource = new PropertiesConfigSource(profile, "profile");

        // ---- Configuration without default interceptors --------------------
        SmallRyeConfig configWithout = new SmallRyeConfigBuilder()
                .addConfigSource(mainSource)
                .addConfigSource(profileSource)
                .build();

        String valueWithout = configWithout.getOptionalValue("my.prop", String.class).orElse(null);
        // Without the profile interceptor the %dev suffix is ignored, so the generic value is used.
        assertEquals("defaultValue", valueWithout);

        // ---- Configuration with default interceptors -----------------------
        SmallRyeConfig configWith = new SmallRyeConfigBuilder()
                .addConfigSource(mainSource)
                .addConfigSource(profileSource)
                .addDefaultInterceptors()          // <-- the method under test
                .build();

        String valueWith = configWith.getOptionalValue("my.prop", String.class).orElse(null);
        // The profile interceptor should resolve the %dev property.
        assertEquals("devValue", valueWith);
    }
}
