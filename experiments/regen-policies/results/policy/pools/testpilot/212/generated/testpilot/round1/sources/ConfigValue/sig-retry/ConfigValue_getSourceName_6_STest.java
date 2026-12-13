package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigValue_getSourceName_6_STest {

    @Test
    public void testGetSourceName() {
        // Arrange: create a ConfigSource with a known name and ordinal
        ConfigSource configSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "mySource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build a ConfigValue using the ConfigSource
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSource(configSource)
                .build();

        // Act: retrieve the source name
        String sourceName = configValue.getSourceName();

        // Assert: the returned source name matches the one we set
        assertEquals("mySource", sourceName);
        assertNotNull("Source name should never be null", sourceName);
    }
}
