package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)}.
 */
public class ConfigurableConfigSource_getConfigSources_7_SBUTest {

    /**
     * Verifies that the default {@code getConfigSources} method correctly flattens nested
     * {@link ConfigurableConfigSource}s and includes regular {@link ConfigSource}s.
     */
    @Test
    public void testGetConfigSources() {
        // Mock context – not used directly in this test
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // ---- Create a mock ConfigurableConfigSource that will be returned by the factory ----
        ConfigurableConfigSource innerConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        ConfigSource inner1 = Mockito.mock(ConfigSource.class);
        ConfigSource inner2 = Mockito.mock(ConfigSource.class);
        // When the inner configurable is asked for its config sources, return two mocks
        Mockito.when(innerConfigurable.getConfigSources(context))
               .thenReturn(List.of(inner1, inner2));

        // ---- Create a regular (non‑configurable) ConfigSource ----
        ConfigSource regularSource = Mockito.mock(ConfigSource.class);

        // ---- Mock the factory to return a list containing the inner configurable and the regular source ----
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factory.getConfigSources(context))
               .thenReturn(List.of(innerConfigurable, regularSource));

        // ---- Concrete implementation that supplies the mocked factory to the default method ----
        class TestConfigurableConfigSource implements ConfigurableConfigSource {
            // field name must match the one used in the default method implementation
            private final ConfigSourceFactory factory = ConfigurableConfigSource_getConfigSources_7_SBUTest.this.factory;

            // Constructor receives the factory (captured from the outer test class)
            TestConfigurableConfigSource(ConfigSourceFactory factory) {
                ConfigurableConfigSource_getConfigSources_7_SBUTest.this.factory = factory;
            }

            // Minimal ConfigSource contract implementation
            @Override public String getName() { return "test-source"; }
            @Override public int getOrdinal() { return 0; }
            @Override public ConfigValue getValue(String key) { return null; }
        }

        // Because the default method accesses a field named 'factory', we need to set it.
        // We'll use a simple holder field in the outer test class.
        this.factory = factory; // assign to the holder before creating the instance
        TestConfigurableConfigSource subject = new TestConfigurableConfigSource(factory);

        // ---- Invoke the method under test ----
        List<ConfigSource> result = subject.getConfigSources(context);

        // ---- Verify the flattened result ----
        assertThat("Result should contain three config sources", result, hasSize(3));
        // The order is the same as produced by the default method: inner sources first, then regular
        assertThat(result, contains(inner1, inner2, regularSource));
    }

    // Helper field used to bridge the factory into the inner test class (required because the default method expects a field named 'factory')
    private ConfigSourceFactory factory;
}
