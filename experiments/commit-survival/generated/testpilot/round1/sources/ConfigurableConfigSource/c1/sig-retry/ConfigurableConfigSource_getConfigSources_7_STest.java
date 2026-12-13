package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_STest {

    @Test
    public void testGetConfigSources() {
        // a dummy factory required by the ConfigurableConfigSource constructor
        ConfigSourceFactory dummyFactory = new ConfigSourceFactory() {
            @Override
            public ConfigSource getConfigSource(ConfigSourceContext context) {
                return null;
            }
        };

        // minimal concrete implementation of ConfigurableConfigSource
        ConfigurableConfigSource source = new ConfigurableConfigSource(dummyFactory) {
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

        // mock the context – the default implementation does not use it
        ConfigSourceContext mockContext = Mockito.mock(ConfigSourceContext.class);

        // invoke the default method
        List<ConfigSource> result = source.getConfigSources(mockContext);

        // verify that the result is a singleton list containing the source itself
        assertThat("Result list should contain exactly one element", result, hasSize(1));
        assertThat("The element should be the same instance as the source", result.get(0), sameInstance(source));
    }
}
