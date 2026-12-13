package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(ConfigSourceProvider)}.
 */
public class SmallRyeConfigBuilder_withSources_23_STest {

    @Test
    public void testWithSources() {
        // --- Arrange ---------------------------------------------------------
        // Create a simple ConfigSource that provides a single property.
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "value");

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
                // Use a high ordinal to ensure it wins over defaults.
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Mock a ConfigSourceProvider that returns the above source.
        @SuppressWarnings("unchecked")
        ConfigSourceProvider provider = Mockito.mock(ConfigSourceProvider.class);
        Mockito.when(provider.getConfigSources(Mockito.any(ClassLoader.class)))
               .thenReturn(List.of(testSource));

        // --- Act -------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(provider)
                .build();

        // --- Assert ----------------------------------------------------------
        // The property supplied by the provider must be visible.
        assertThat(config.getValue("my.prop", String.class), is("value"));

        // Verify that the provider was consulted exactly once.
        Mockito.verify(provider, Mockito.times(1))
               .getConfigSources(Mockito.any(ClassLoader.class));
    }
}
