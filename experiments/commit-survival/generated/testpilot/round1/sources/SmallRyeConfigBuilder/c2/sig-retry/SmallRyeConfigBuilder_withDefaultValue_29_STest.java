package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withDefaultValue_29_STest {

    @Test
    public void testWithDefaultValue() {
        final String key = "my.test.prop";

        // 1. No explicit source – the default value should be used
        SmallRyeConfig configWithOnlyDefault = new SmallRyeConfigBuilder()
                .withDefaultValue(key, "default")
                .build();

        assertEquals("default", configWithOnlyDefault.getValue(key, String.class));

        // 2. A source with a higher ordinal provides the same key – it must win over the default
        ConfigSource overridingSource = new ConfigSource() {
            @Override
            public String getName() {
                return "overriding-source";
            }

            @Override
            public int getOrdinal() {
                // higher than the default source ordinal (which is 100)
                return 500;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, "override");
            }

            @Override
            public String getValue(String name) {
                return getProperties().get(name);
            }

            @Override
            public Iterable<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        SmallRyeConfig configWithOverride = new SmallRyeConfigBuilder()
                .withSources(overridingSource)
                .withDefaultValue(key, "default")
                .build();

        assertEquals("override", configWithOverride.getValue(key, String.class));
    }
}
