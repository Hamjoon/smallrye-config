package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_withSources_18_STest {

    @Test
    public void testWithSources() {
        // First config source with lower ordinal
        ConfigSource lowOrdinalSource = new ConfigSource() {
            @Override
            public String getName() {
                return "lowOrdinal";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                Map<String, String> map = new HashMap<>();
                map.put("common.key", "lowValue");
                map.put("low.only", "onlyLow");
                return map;
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }
        };

        // Second config source with higher ordinal that overrides the common key
        ConfigSource highOrdinalSource = new ConfigSource() {
            @Override
            public String getName() {
                return "highOrdinal";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Map<String, String> getProperties() {
                Map<String, String> map = new HashMap<>();
                map.put("common.key", "highValue");
                map.put("high.only", "onlyHigh");
                return map;
            }

            @Override
            public String getValue(String key) {
                return getProperties().get(key);
            }
        };

        // Build the configuration with the two sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(lowOrdinalSource, highOrdinalSource)
                .build();

        // Verify that values from both sources are present
        assertEquals("onlyLow", config.getValue("low.only", String.class));
        assertEquals("onlyHigh", config.getValue("high.only", String.class));

        // Verify that the higher‑ordinal source overrides the lower‑ordinal one
        assertEquals("highValue", config.getValue("common.key", String.class));
    }
}
