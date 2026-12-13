package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getPropertiesSources_16_STest {

    /**
     * Subclass that exposes the protected {@code getPropertiesSources()} method for testing.
     */
    private static class TestBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> getPropertiesSourcesPublic() {
            return super.getPropertiesSources();
        }
    }

    @Test
    public void testGetPropertiesSources() {
        // Create a builder instance
        TestBuilder builder = new TestBuilder();

        // Define a simple custom ConfigSource
        ConfigSource customSource = new ConfigSource() {
            @Override
            public String getName() {
                return "custom-source";
            }

            @Override
            public int getOrdinal() {
                return 500;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.key", "myValue");
            }
        };

        // Register the custom source
        builder.addConfigSource(customSource);

        // Retrieve the list of property sources via the exposed method
        List<ConfigSource> sources = builder.getPropertiesSourcesPublic();

        // The list must contain the custom source we added
        assertTrue("Custom ConfigSource should be present in the properties sources list",
                sources.contains(customSource));

        // The list should not be empty (default sources such as system properties are added automatically)
        assertFalse("Properties sources list should not be empty", sources.isEmpty());

        // Verify that the custom source appears exactly once
        long occurrences = sources.stream()
                .filter(cs -> cs == customSource)
                .count();
        assertEquals("Custom ConfigSource should appear exactly once", 1L, occurrences);
    }
}
