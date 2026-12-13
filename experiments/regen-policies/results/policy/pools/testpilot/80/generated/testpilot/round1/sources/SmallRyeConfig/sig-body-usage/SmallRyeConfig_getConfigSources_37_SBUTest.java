package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_37_SBUTest {

    @Test
    public void testGetConfigSources() {
        // Prepare a simple in‑memory config source
        Map<String, String> data = new HashMap<>();
        data.put("my.prop", "myValue");
        PropertiesConfigSource testSource = new PropertiesConfigSource(data, "test-source", 500);

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the iterable of config sources
        Iterable<ConfigSource> sources = config.getConfigSources();

        // Verify that our custom source is present and behaves as expected
        boolean found = false;
        for (ConfigSource cs : sources) {
            if ("test-source".equals(cs.getName())) {
                found = true;
                assertEquals("Ordinal should match the one supplied", 500, cs.getOrdinal());
                assertEquals("Value should be retrieved from the custom source", "myValue", cs.getValue("my.prop"));
            }
        }
        assertTrue("Custom test source should be present in the config sources", found);
    }
}
