package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceFactory...)}.
 */
public class SmallRyeConfigBuilder_withSources_21_SBTest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("test.key", "value");
            }

            @Override
            public String getValue(String propertyName) {
                return "test.key".equals(propertyName) ? "value" : null;
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton("test.key");
            }
        };

        // Mock a ConfigSourceFactory that returns the above ConfigSource
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factory.getConfigSources(Mockito.any(ConfigSourceContext.class)))
               .thenReturn(Collections.singletonList(testSource));

        // Build a SmallRyeConfig using the factory via withSources(...)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(factory);
        SmallRyeConfig config = builder.build();

        // Verify that the property supplied by the ConfigSource is visible in the config
        assertEquals("value", config.getValue("test.key", String.class));
    }
}
