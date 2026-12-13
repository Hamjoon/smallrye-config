package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.Assert.*;

public class ConfigurableConfigSource_getConfigSources_7_SBTest {

    /**
     * Verifies that {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)} correctly
     * expands nested {@link ConfigurableConfigSource} instances returned by its factory and
     * includes ordinary {@link ConfigSource}s unchanged.
     */
    @Test
    public void testGetConfigSources() {
        // ----- Mocks for the surrounding infrastructure -----
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);

        // ----- Regular (non‑configurable) ConfigSource -----
        ConfigSource regularSource = Mockito.mock(ConfigSource.class);
        Mockito.when(regularSource.getName()).thenReturn("regular");
        Mockito.when(regularSource.getOrdinal()).thenReturn(100);
        Mockito.when(regularSource.getValue(Mockito.anyString())).thenReturn(null);
        Mockito.when(regularSource.getProperties()).thenReturn(Collections.emptyMap());

        // ----- Inner ConfigSource that will be returned by the nested ConfigurableConfigSource -----
        ConfigSource innerSource = Mockito.mock(ConfigSource.class);
        Mockito.when(innerSource.getName()).thenReturn("inner");
        Mockito.when(innerSource.getOrdinal()).thenReturn(200);
        Mockito.when(innerSource.getValue(Mockito.anyString())).thenReturn(null);
        Mockito.when(innerSource.getProperties()).thenReturn(Collections.emptyMap());

        // ----- Nested ConfigurableConfigSource (the one that the factory returns) -----
        ConfigurableConfigSource nestedConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        // When the nested configurable is asked for its config sources, it returns a list containing innerSource
        Mockito.when(nestedConfigurable.getConfigSources(context))
                .thenReturn(Collections.singletonList(innerSource));

        // ----- Factory behaviour: returns the nested configurable and the regular source -----
        List<ConfigSource> factorySources = new ArrayList<>();
        factorySources.add(nestedConfigurable);
        factorySources.add(regularSource);
        Mockito.when(factory.getConfigSources(context)).thenReturn(factorySources);

        // ----- Instance under test: a concrete ConfigurableConfigSource that delegates to the mocked factory -----
        TestConfigurableConfigSource underTest = new TestConfigurableConfigSource(factory);

        // ----- Execute the method under test -----
        List<ConfigSource> result = underTest.getConfigSources(context);

        // ----- Verify the result contains the inner source (expanded from the nested configurable)
        //       and the regular source, preserving the order they were added by the implementation.
        assertEquals(2, result.size());
        assertThat(result, containsInAnyOrder(innerSource, regularSource));

        // ----- Ensure the factory was consulted exactly once -----
        Mockito.verify(factory, Mockito.times(1)).getConfigSources(context);
        // ----- Ensure the nested configurable's getConfigSources was invoked -----
        Mockito.verify(nestedConfigurable, Mockito.times(1)).getConfigSources(context);
    }

    /**
     * Minimal concrete implementation of {@link ConfigurableConfigSource} that supplies a
     * {@link ConfigSourceFactory}. All other {@link ConfigSource} methods return dummy values
     * sufficient for the test.
     */
    private static class TestConfigurableConfigSource implements ConfigurableConfigSource {
        private final ConfigSourceFactory factory;

        TestConfigurableConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
        }

        // ----- ConfigurableConfigSource contract -----
        @Override
        public ConfigSourceFactory getFactory() {
            return factory;
        }

        // ----- ConfigSource contract (dummy implementations) -----
        @Override
        public String getName() {
            return "test-configurable";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }
}
