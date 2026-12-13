package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withDefaultValue_29_STest {

    @Test
    public void testWithDefaultValue() {
        // -----------------------------------------------------------------
        // 1) Only a default value is supplied – the config should return it.
        // -----------------------------------------------------------------
        SmallRyeConfig configWithOnlyDefault = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "default")
                .build();

        assertEquals("default", configWithOnlyDefault.getValue("my.prop", String.class));

        // -----------------------------------------------------------------
        // 2) A higher‑ordinal config source provides the same property.
        //    The default must be overridden by that source.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "override");

        ConfigSource overridingSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                // higher than the default source (which has ordinal 100)
                return 300;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "overridingSource";
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig configWithOverride = new SmallRyeConfigBuilder()
                .withSources(overridingSource)
                .withDefaultValue("my.prop", "default")
                .build();

        assertEquals("override", configWithOverride.getValue("my.prop", String.class));
    }
}
