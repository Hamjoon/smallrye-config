package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceProvider)}.
 */
public class SmallRyeConfigBuilder_withSources_23_STest {

    @Test
    public void testWithSources() {
        // Create a simple ConfigSource that supplies a single property
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("test.key", "value");
            }};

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
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Mock a ConfigSourceProvider that returns the above source
        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
               .thenReturn(Collections.singletonList(testSource));

        // Build the configuration using the provider
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(provider);
        SmallRyeConfig config = builder.build();

        // Verify that the property supplied by the provider is visible in the config
        assertThat(config.getValue("test.key", String.class), is("value"));

        // Also verify that the provider was indeed consulted
        Mockito.verify(provider).getConfigSources(Mockito.any(ClassLoader.class));
    }
}
