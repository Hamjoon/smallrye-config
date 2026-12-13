package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withSources_23_SBTest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that provides a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("test.key", "testValue");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it is considered
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Mock a ConfigSourceProvider that returns the above source
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Collections.singletonList(testSource));

        // Build the configuration using the builder and the mocked provider
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(provider);
        SmallRyeConfig config = builder.build();

        // Verify that the provider was consulted
        verify(provider, atLeastOnce()).getConfigSources(any(ClassLoader.class));

        // The property supplied by the custom source must be visible in the built config
        String value = config.getValue("test.key", String.class);
        assertEquals("testValue", value);
    }
}
