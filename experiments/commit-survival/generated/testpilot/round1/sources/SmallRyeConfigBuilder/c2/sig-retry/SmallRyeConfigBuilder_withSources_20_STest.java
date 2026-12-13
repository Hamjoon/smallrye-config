package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigBuilder_withSources_20_STest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that supplies a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "myValue");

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Mock a ConfigSourceProvider that returns the above source
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any(ClassLoader.class)))
                .thenReturn(Collections.singletonList(testSource));

        // Build the configuration using the provider
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(provider)
                .build();

        // Verify that the provider was consulted
        verify(provider, times(1)).getConfigSources(any(ClassLoader.class));

        // The property supplied by the test source must be visible in the config
        assertEquals("myValue", config.getValue("my.prop", String.class));

        // Also verify that the config contains the test source (by name)
        assertTrue(StreamSupport.stream(config.getConfigSources().spliterator(), false)
                .anyMatch(cs -> "test-source".equals(cs.getName())));
    }
}
