package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfigBuilder#withDefaultValue(String, String)}.
 */
public class SmallRyeConfigBuilder_withDefaultValue_32_STest {

    @Test
    public void testWithDefaultValue() {
        // 1️⃣ Verify that a default value is returned when the property is not supplied by any other source.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "default-value");
        SmallRyeConfig config = builder.build();

        assertEquals("default-value", config.getValue("my.prop", String.class));

        // 2️⃣ Verify that a later‑added ConfigSource overrides the default value.
        ConfigSource overridingSource = new ConfigSource() {
            @Override
            public String getName() {
                return "overriding-source";
            }

            @Override
            public int getOrdinal() {
                // Higher than the default source ordinal (100) to ensure it wins.
                return 200;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "overridden-value");
            }

            @Override
            public String getValue(String name) {
                return getProperties().get(name);
            }
        };

        SmallRyeConfigBuilder builderWithOverride = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "default-value")
                .withSources(overridingSource);
        SmallRyeConfig configWithOverride = builderWithOverride.build();

        assertEquals("overridden-value", configWithOverride.getValue("my.prop", String.class));
    }
}
