package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultInterceptors_66_SBTest {

    @Test
    public void testSetAddDefaultInterceptors() {
        // a config source that contains a profile‑specific property
        final Map<String, String> props = Collections.singletonMap("my.prop%dev", "profileValue");
        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // -----------------------------------------------------------------
        // 1. Builder with default interceptors (addDefaultInterceptors = true)
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .withSources(source)               // add our test source
                .withProfile("dev");               // activate the "dev" profile

        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        // The profile interceptor should resolve "my.prop%dev" to "my.prop"
        assertEquals("profileValue", configWithDefaults.getValue("my.prop", String.class));

        // -----------------------------------------------------------------
        // 2. Builder with default interceptors disabled
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithoutDefaults = new SmallRyeConfigBuilder()
                .withSources(source)
                .withProfile("dev")
                .setAddDefaultInterceptors(false); // disable default interceptors

        SmallRyeConfig configWithoutDefaults = builderWithoutDefaults.build();

        // Without the profile interceptor the property cannot be resolved
        try {
            configWithoutDefaults.getValue("my.prop", String.class);
            fail("Expected NoSuchElementException because default interceptors are disabled");
        } catch (NoSuchElementException expected) {
            // expected – the property is not found
        }
    }
}
