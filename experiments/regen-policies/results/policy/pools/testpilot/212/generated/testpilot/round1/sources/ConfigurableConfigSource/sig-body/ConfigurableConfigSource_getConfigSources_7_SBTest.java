package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@code ConfigurableConfigSource#getConfigSources(ConfigSourceContext)} default implementation.
 * The test verifies that:
 * <ul>
 *   <li>Non‑configurable {@code ConfigSource} instances are added directly to the result.</li>
 *   <li>When a {@code ConfigSource} is itself {@code ConfigurableConfigSource},
 *       its own {@code getConfigSources} result is flattened into the final list.</li>
 * </ul>
 */
public class ConfigurableConfigSource_getConfigSources_7_SBTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // Mocks required for the test
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        ConfigSource simpleSource = Mockito.mock(ConfigSource.class);
        ConfigurableConfigSource nestedConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        ConfigSource innerSimple = Mockito.mock(ConfigSource.class);

        // -----------------------------------------------------------------
        // Arrange the factory to return a mixture of a plain ConfigSource
        // and a ConfigurableConfigSource
        // -----------------------------------------------------------------
        Mockito.when(factory.getConfigSources(context))
               .thenReturn(Arrays.asList(simpleSource, nestedConfigurable));

        // The nested ConfigurableConfigSource should expand to its own list
        Mockito.when(nestedConfigurable.getConfigSources(context))
               .thenReturn(Collections.singletonList(innerSimple));

        // -----------------------------------------------------------------
        // Create a concrete instance of ConfigurableConfigSource whose
        // 'factory' field is injected via reflection.
        // -----------------------------------------------------------------
        ConfigurableConfigSource underTest = new ConfigurableConfigSource() {
            @Override public String getName() { return "test-source"; }
            @Override public int getOrdinal() { return 0; }
            @Override public String getValue(String propertyName) { return null; }
            @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        };

        // Inject the mocked factory into the private 'factory' field
        java.lang.reflect.Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(underTest, factory);

        // -----------------------------------------------------------------
        // Act: invoke the method under test
        // -----------------------------------------------------------------
        List<ConfigSource> result = underTest.getConfigSources(context);

        // -----------------------------------------------------------------
        // Assert: the result should contain the plain source and the
        // inner source from the nested configurable source, in order.
        // -----------------------------------------------------------------
        assertEquals("Result list size", 2, result.size());
        assertThat("Result list content and order",
                result,
                Matchers.contains(simpleSource, innerSimple));
    }
}
