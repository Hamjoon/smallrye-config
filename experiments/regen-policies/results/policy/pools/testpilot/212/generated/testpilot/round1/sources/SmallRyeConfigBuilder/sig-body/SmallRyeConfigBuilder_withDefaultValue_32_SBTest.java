package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withDefaultValue(String, String)}.
 */
public class SmallRyeConfigBuilder_withDefaultValue_32_SBTest {

    @Test
    public void testWithDefaultValue() {
        // -----------------------------------------------------------------
        // 1. Verify that a default value is returned when no other source
        //    provides the property.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.test.key", "defaultValue");

        SmallRyeConfig config = builder.build();

        String valueFromDefault = config.getValue("my.test.key", String.class);
        assertEquals("defaultValue", valueFromDefault);

        // -----------------------------------------------------------------
        // 2. Verify that a real config source overrides the default value.
        // -----------------------------------------------------------------
        Map<String, String> map = new HashMap<>();
        map.put("my.test.key", "realValue");

        SmallRyeConfigBuilder overridingBuilder = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(map, "test-source"))
                .withDefaultValue("my.test.key", "defaultValue");

        SmallRyeConfig overridingConfig = overridingBuilder.build();

        String valueFromSource = overridingConfig.getValue("my.test.key", String.class);
        assertEquals("realValue", valueFromSource);
    }
}
