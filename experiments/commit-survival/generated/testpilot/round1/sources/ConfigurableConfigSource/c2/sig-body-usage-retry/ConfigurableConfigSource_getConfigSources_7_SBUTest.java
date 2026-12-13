package io.smallrye.config;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the {@code ConfigurableConfigSource#getConfigSources(ConfigSourceContext)} default
 * implementation. The test verifies that:
 * <ul>
 *   <li>Config sources returned by the underlying {@code ConfigSourceFactory} are processed.</li>
 *   <li>If a returned source is itself a {@code ConfigurableConfigSource}, its own
 *       {@code getConfigSources} method is invoked and the resulting sources are flattened.</li>
 *   <li>Non‑configurable sources are added to the result unchanged.</li>
 * </ul>
 */
public class ConfigurableConfigSource_getConfigSources_7_SBUTest {

    /**
     * A minimal concrete subclass of {@code ConfigurableConfigSource} that simply forwards the
     * {@code ConfigSourceFactory} to the protected constructor of the base class.
     * <p>
     * The real {@code ConfigurableConfigSource} class in SmallRye Config provides a constructor
     * accepting a {@code ConfigSourceFactory}.  This subclass exists solely for the purpose
     * of exercising the default {@code getConfigSources} implementation.
     */
    private static final class TestConfigurableConfigSource extends ConfigurableConfigSource {
        TestConfigurableConfigSource(ConfigSourceFactory factory) {
            super(factory);
        }

        // The other ConfigSource methods are not used in this test, so we provide simple stubs.
        @Override
        public String getName() {
            return "test-configurable-config-source";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        // The ConfigSource interface may not declare this overload in the version used,
        // so we omit the @Override annotation to keep compilation happy.
        public String getValue(String propertyName, String defaultValue) {
            return defaultValue;
        }
    }

    @Test
    public void testGetConfigSources() {
        // ----------------------------------------------------------------------
        // Mocks
        // ----------------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);

        // A configurable config source that will be returned by the factory.
        ConfigurableConfigSource innerConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        // A regular (non‑configurable) config source that will also be returned by the factory.
        ConfigSource regularSource = Mockito.mock(ConfigSource.class);
        // A leaf config source that the inner configurable source should expose.
        ConfigSource leafSource = Mockito.mock(ConfigSource.class);

        // ----------------------------------------------------------------------
        // Stubbing behaviour
        // ----------------------------------------------------------------------
        // The factory returns a list containing one configurable source and one regular source.
        Mockito.when(factory.getConfigSources(context))
               .thenReturn(List.of(innerConfigurable, regularSource));

        // The inner configurable source, when asked for its config sources, returns a single leaf.
        Mockito.when(innerConfigurable.getConfigSources(context))
               .thenReturn(List.of(leafSource));

        // ----------------------------------------------------------------------
        // Exercise the code under test
        // ----------------------------------------------------------------------
        ConfigurableConfigSource underTest = new TestConfigurableConfigSource(factory);
        List<ConfigSource> result = underTest.getConfigSources(context);

        // ----------------------------------------------------------------------
        // Verify the result
        // ----------------------------------------------------------------------
        // The result should contain exactly two elements: the leaf from the inner configurable
        // source and the regular source returned directly by the factory.
        assertThat("Result size", result, hasSize(2));
        assertThat("Result contains leaf source", result, hasItem(leafSource));
        assertThat("Result contains regular source", result, hasItem(regularSource));

        // Ensure that the inner configurable source's getConfigSources method was invoked exactly once.
        Mockito.verify(innerConfigurable, Mockito.times(1)).getConfigSources(context);
        // Ensure that the factory was queried exactly once.
        Mockito.verify(factory, Mockito.times(1)).getConfigSources(context);
    }
}
