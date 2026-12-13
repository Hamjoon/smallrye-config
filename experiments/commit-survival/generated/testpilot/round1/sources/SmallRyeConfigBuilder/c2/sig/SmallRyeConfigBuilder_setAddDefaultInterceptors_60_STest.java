package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDefaultInterceptors(boolean)}.
 *
 * The default interceptor chain contains {@link ProfileConfigSourceInterceptor},
 * which enables the %profile syntax. When default interceptors are disabled,
 * the profile handling should be absent.
 */
public class SmallRyeConfigBuilder_setAddDefaultInterceptors_60_STest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // Prepare a simple property set that contains a base value and a profile‑specific value.
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "base");
        props.put("%dev.my.prop", "dev");
        props.put("smallrye.config.profile", "dev"); // activate the "dev" profile

        // -----------------------------------------------------------------
        // 1) Builder with default interceptors (the default behaviour)
        // -----------------------------------------------------------------
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(new PropertiesConfigSourceProvider(props))
                // setAddDefaultInterceptors(true) is the default, but we call it explicitly for clarity
                .setAddDefaultInterceptors(true)
                .build();

        // Because the ProfileConfigSourceInterceptor is present, the %dev value should win.
        String valueWithDefaults = configWithDefaults.getValue("my.prop", String.class);
        assertEquals("When default interceptors are enabled the profile value should be used",
                "dev", valueWithDefaults);

        // -----------------------------------------------------------------
        // 2) Builder with default interceptors disabled
        // -----------------------------------------------------------------
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .addConfigSourceProvider(new PropertiesConfigSourceProvider(props))
                .setAddDefaultInterceptors(false) // disable the built‑in interceptors
                .build();

        // Without the ProfileConfigSourceInterceptor the %dev entry is ignored,
        // therefore the plain property value is returned.
        String valueWithoutDefaults = configWithoutDefaults.getValue("my.prop", String.class);
        assertEquals("When default interceptors are disabled the base value should be used",
                "base", valueWithoutDefaults);
    }
}
