package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverSources_7_STest {

    @Test
    public void testDiscoverSources() {
        // Create a simple ConfigSource that returns a known property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Map.of("test.key", "testValue");
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                // Ordinal higher than default sources to make it easy to locate
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };

        // Build a SmallRyeConfigBuilder and register the test source
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(testSource);

        // Discover the sources that the builder would use
        List<ConfigSource> discovered = builder.discoverSources();

        // Verify that the discovered list is not empty
        assertFalse("Discovered sources should not be empty", discovered.isEmpty());

        // Verify that our test source is present in the discovered list
        assertTrue("Discovered sources should contain the test source",
                discovered.contains(testSource));

        // Additionally, verify that the source can be retrieved by its name
        boolean foundByName = discovered.stream()
                .anyMatch(cs -> "TestConfigSource".equals(cs.getName()));
        assertTrue("A source with name 'TestConfigSource' should be present", foundByName);
    }
}
