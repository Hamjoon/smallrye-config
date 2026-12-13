package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertNotNull;

/**
 * Tests the {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)} method.
 */
public class ConfigurableConfigSource_getConfigSources_7_SUTest {

    /**
     * A minimal concrete implementation of {@link ConfigurableConfigSource} that returns a single
     * {@link ConfigSource} when a specific configuration property is present in the {@link ConfigSourceContext}.
     */
    static class TestConfigurableConfigSource implements ConfigurableConfigSource {

        private static final String KEY = "test.key";

        @Override
        public List<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            ConfigValue value = context.getValue(KEY);
            if (value != null && value.getValue() != null) {
                // In a real implementation this would create a proper ConfigSource.
                // For the test we simply return a mock ConfigSource.
                ConfigSource mockSource = Mockito.mock(ConfigSource.class);
                return Collections.singletonList(mockSource);
            }
            return Collections.emptyList();
        }

        // ----------------------------------------------------------------------
        // The remaining methods are required by the ConfigSource interface.
        // They are implemented with trivial stubs because they are not relevant
        // for the behaviour under test.
        // ----------------------------------------------------------------------
        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getName() {
            return "TestConfigurableConfigSource";
        }

        @Override
        public String getValue(final String propertyName) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetConfigSources() {
        // ------------------------------------------------------------------
        // Scenario 1: the context contains a non‑null ConfigValue → a ConfigSource is returned.
        // ------------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue presentValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.getValue("test.key")).thenReturn(presentValue);
        Mockito.when(presentValue.getValue()).thenReturn("someValue");

        TestConfigurableConfigSource sut = new TestConfigurableConfigSource();
        List<ConfigSource> result = sut.getConfigSources(context);

        assertThat("Expected exactly one ConfigSource when the key is present", result, hasSize(1));
        assertNotNull("The ConfigSource instance should not be null", result.get(0));

        // ------------------------------------------------------------------
        // Scenario 2: the context returns null for the key → an empty list is returned.
        // ------------------------------------------------------------------
        Mockito.when(context.getValue("test.key")).thenReturn(null);
        List<ConfigSource> emptyResult = sut.getConfigSources(context);
        assertThat("Expected an empty list when the key is absent", emptyResult, empty());
    }
}
