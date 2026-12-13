package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_24_STest {

    /**
     * Simple {@link ConfigSourceFactory} that supplies a single {@link ConfigSource}
     * exposing the property {@code test.key=testValue}.
     */
    static class TestConfigSourceFactory implements ConfigSourceFactory {
        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            ConfigSource source = new ConfigSource() {
                private final Map<String, String> props = Collections.singletonMap("test.key", "testValue");

                @Override
                public Map<String, String> getProperties() {
                    return props;
                }

                @Override
                public String getValue(final String propertyName) {
                    return props.get(propertyName);
                }

                @Override
                public String getName() {
                    return "TestConfigSource";
                }

                @Override
                public int getOrdinal() {
                    // Ensure it is picked up (default ordinal is 100)
                    return 200;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return props.keySet();
                }
            };
            return Collections.singletonList(source);
        }
    }

    @Test
    public void testWithSources() {
        // Build a SmallRyeConfig using the custom ConfigSourceFactory
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new TestConfigSourceFactory())
                .build();

        // Verify that the property supplied by the factory is available
        String value = config.getValue("test.key", String.class);
        assertEquals("testValue", value);
    }
}
