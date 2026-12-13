package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_40_SBTest {

    @Test
    public void testGetConfigSources() {
        // Create a simple custom ConfigSource
        ConfigSource mySource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.key", "myValue");
            }

            @Override
            public String getValue(String key) {
                return "my.key".equals(key) ? "myValue" : null;
            }

            @Override
            public String getName() {
                return "myTestSource";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }
        };

        // Build a SmallRyeConfig that includes the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(mySource)
                .build();

        // Retrieve the iterable of ConfigSources
        Iterable<ConfigSource> sources = config.getConfigSources();

        // Verify that the custom source is present and behaves as expected
        boolean found = false;
        for (ConfigSource cs : sources) {
            if ("myTestSource".equals(cs.getName())) {
                found = true;
                assertEquals(500, cs.getOrdinal());
                assertEquals("myValue", cs.getValue("my.key"));
                break;
            }
        }
        assertTrue("Custom config source should be present in getConfigSources()", found);
    }
}
