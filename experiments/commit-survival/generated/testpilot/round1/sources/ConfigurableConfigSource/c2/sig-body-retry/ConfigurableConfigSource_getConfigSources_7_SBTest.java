package io.smallrye.config;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.collection.IsIterableContainingInAnyOrder.containsInAnyOrder;

/**
 * Tests the {@code ConfigurableConfigSource#getConfigSources(ConfigSourceContext)} method.
 * The test verifies that the method correctly expands nested {@code ConfigurableConfigSource}
 * instances returned by the underlying {@code ConfigSourceFactory}.
 */
public class ConfigurableConfigSource_getConfigSources_7_SBTest {

    /**
     * A minimal concrete subclass of {@code ConfigurableConfigSource} that allows us to inject a
     * {@code ConfigSourceFactory}. The real {@code ConfigurableConfigSource} class in SmallRye
     * already provides the {@code getConfigSources} implementation we want to test.
     */
    private static class TestConfigurableConfigSource extends ConfigurableConfigSource {
        private final ConfigSourceFactory factory;

        TestConfigurableConfigSource(ConfigSourceFactory factory) {
            super(factory);               // call the protected constructor of the parent
            this.factory = factory;
        }

        @Override
        public ConfigSourceFactory getFactory() {
            return factory;
        }

        // The other abstract methods of ConfigSource are not used in this test.
        @Override
        public String getName() {
            return "test-configurable";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getValue(String propertyName, String defaultValue) {
            return defaultValue;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Mock the context – it is not used directly by the method under test.
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // Mock a simple (non‑configurable) ConfigSource that should be returned as‑is.
        ConfigSource simpleSource = Mockito.mock(ConfigSource.class);
        Mockito.when(simpleSource.getName()).thenReturn("simple-source");

        // Mock an inner ConfigurableConfigSource that itself expands to another ConfigSource.
        ConfigurableConfigSource innerConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        ConfigSource innerSimple = Mockito.mock(ConfigSource.class);
        Mockito.when(innerSimple.getName()).thenReturn("inner-simple");
        // When the inner configurable is asked for its config sources, return a list with innerSimple.
        Mockito.when(innerConfigurable.getConfigSources(context))
               .thenReturn(new ArrayList<ConfigSource>() {{
                   add(innerSimple);
               }});

        // Mock the factory that the outer ConfigurableConfigSource will use.
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        // The factory returns a list containing the simple source and the inner configurable.
        List<ConfigSource> factoryResult = new ArrayList<>();
        factoryResult.add(simpleSource);
        factoryResult.add(innerConfigurable);
        Mockito.when(factory.getConfigSources(context)).thenReturn(factoryResult);

        // Create the outer ConfigurableConfigSource with the mocked factory.
        TestConfigurableConfigSource outer = new TestConfigurableConfigSource(factory);

        // Invoke the method under test.
        List<ConfigSource> result = outer.getConfigSources(context);

        // Verify that the result contains the simple source and the source produced by the inner configurable,
        // but not the inner configurable itself.
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(simpleSource, innerSimple));

        // Additional sanity checks: the factory should have been called exactly once.
        Mockito.verify(factory, Mockito.times(1)).getConfigSources(context);
        // The inner configurable should have been asked for its config sources exactly once.
        Mockito.verify(innerConfigurable, Mockito.times(1)).getConfigSources(context);
    }
}
