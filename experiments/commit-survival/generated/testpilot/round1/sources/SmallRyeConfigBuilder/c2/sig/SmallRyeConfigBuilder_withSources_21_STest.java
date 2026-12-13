package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_21_STest {

    @Test
    public void testWithSources() {
        // Create a ConfigSourceFactory that supplies a single ConfigSource with a known property
        ConfigSourceFactory testFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader, Map<String, String> map) {
                ConfigSource testSource = new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Collections.singletonMap("my.prop", "myValue");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return getProperties().get(propertyName);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        // Use a high ordinal to ensure it is picked up
                        return 500;
                    }
                };
                return Collections.singleton(testSource);
            }
        };

        // Build a SmallRyeConfig using the factory via withSources(...)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(testFactory);
        SmallRyeConfig config = builder.build();

        // Verify that the property supplied by the factory is available in the resulting config
        assertEquals("myValue", config.getValue("my.prop", String.class));

        // Also verify that the ConfigSource contributed by the factory is present in the config's sources
        boolean found = false;
        for (ConfigSource source : config.getConfigSources()) {
            if ("test-source".equals(source.getName())) {
                found = true;
                // sanity‑check the source's ordinal and value
                assertEquals(500, source.getOrdinal());
                assertEquals("myValue", source.getValue("my.prop"));
            }
        }
        assertTrue("The test ConfigSource should be present in the config", found);
    }
}
