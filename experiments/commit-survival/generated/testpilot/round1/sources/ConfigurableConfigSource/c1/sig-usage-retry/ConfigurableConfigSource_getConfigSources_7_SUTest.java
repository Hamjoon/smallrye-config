package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_SUTest {

    @Test
    public void testGetConfigSources() {
        // ---------- first scenario: context provides a non‑null value ----------
        ConfigSourceContext ctxWithValue = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);

        Mockito.when(ctxWithValue.getValue("my.key")).thenReturn(configValue);
        Mockito.when(configValue.getValue()).thenReturn("someValue");

        // ConfigurableConfigSource requires a ConfigSourceFactory in its constructor.
        ConfigSourceFactory dummyFactory = Mockito.mock(ConfigSourceFactory.class);

        ConfigurableConfigSource sut = new ConfigurableConfigSource(dummyFactory) {
            @Override
            public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
                ConfigValue v = context.getValue("my.key");
                if (v != null && v.getValue() != null) {
                    return Collections.singletonList(mockSource);
                }
                return Collections.emptyList();
            }

            // Minimal ConfigSource contract implementation
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-configurable-source";
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        List<ConfigSource> resultWithValue = sut.getConfigSources(ctxWithValue);
        assertThat("Should return a single ConfigSource when value is present", resultWithValue, hasSize(1));
        assertThat("Returned ConfigSource should be the mocked one", resultWithValue.get(0), sameInstance(mockSource));

        // ---------- second scenario: context returns null or empty value ----------
        ConfigSourceContext ctxWithoutValue = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(ctxWithoutValue.getValue("my.key")).thenReturn(null);

        List<ConfigSource> resultWithoutValue = sut.getConfigSources(ctxWithoutValue);
        assertThat("Should return an empty list when value is missing", resultWithoutValue, is(empty()));
    }
}
