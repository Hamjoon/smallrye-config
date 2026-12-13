package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_STest {

    @Test
    public void testGetConfigSources() {
        // Create a minimal ConfigurableConfigSource implementation
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Map<String, String> getProperties() {
                return java.util.Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }
        };

        // Mock the ConfigSourceContext – the default implementation does not use it,
        // but we provide a mock to verify that the method works with any context.
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);

        // Invoke the default method
        List<ConfigSource> result = source.getConfigSources(mockContext);

        // Verify that the result is a singleton list containing the source itself
        assertThat("Result list should contain exactly one element", result, hasSize(1));
        assertThat("The element should be the same instance as the source", result.get(0), sameInstance(source));
    }
}
