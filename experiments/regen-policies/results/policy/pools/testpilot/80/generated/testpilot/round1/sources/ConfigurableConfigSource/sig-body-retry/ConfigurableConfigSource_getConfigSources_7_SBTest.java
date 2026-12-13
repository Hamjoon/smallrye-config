package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests the default implementation of {@link ConfigurableConfigSource#getConfigSources(ConfigSourceContext)}.
 * The method should:
 * <ul>
 *   <li>delegate to the underlying {@code factory} to obtain the initial list of config sources,</li>
 *   <li>replace any {@link ConfigurableConfigSource} entries with the result of their own {@code getConfigSources} call,</li>
 *   <li>preserve non‑configurable sources unchanged.</li>
 * </ul>
 */
public class ConfigurableConfigSource_getConfigSources_7_SBTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create all collaborators and stub their behaviour
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // a plain (non‑configurable) config source
        ConfigSource simpleSource = Mockito.mock(ConfigSource.class);

        // a nested configurable config source that will expand to an inner source
        ConfigurableConfigSource nestedConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        ConfigSource innerSimple = Mockito.mock(ConfigSource.class);
        Mockito.when(nestedConfigurable.getConfigSources(context))
               .thenReturn(Collections.singletonList(innerSimple));

        // the factory that the ConfigurableConfigSource under test will use
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factory.getConfigSources(context))
               .thenReturn(Arrays.asList(simpleSource, nestedConfigurable));

        // -----------------------------------------------------------------
        // Create a concrete instance of ConfigurableConfigSource.
        // The abstract methods of ConfigSource are implemented trivially.
        // -----------------------------------------------------------------
        ConfigurableConfigSource underTest = new ConfigurableConfigSource() {
            @Override public String getName() { return "test-source"; }
            @Override public int getOrdinal() { return 0; }
            @Override public Set<String> getPropertyNames() { return Collections.emptySet(); }
            @Override public String getValue(String propertyName) { return null; }
        };

        // Inject the mocked factory into the private field 'factory' via reflection
        java.lang.reflect.Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(underTest, factory);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        List<ConfigSource> result = underTest.getConfigSources(context);

        // -----------------------------------------------------------------
        // Assert – verify the composition of the returned list
        // -----------------------------------------------------------------
        // The list must contain the simple source and the inner source,
        // but must NOT contain the nested ConfigurableConfigSource itself.
        assertThat(result, Matchers.containsInAnyOrder(simpleSource, innerSimple));
        assertEquals("Result list should contain exactly two elements", 2, result.size());

        // Verify interactions with collaborators
        Mockito.verify(factory).getConfigSources(context);
        Mockito.verify(nestedConfigurable).getConfigSources(context);
        // No further interactions are expected
        Mockito.verifyNoMoreInteractions(factory, nestedConfigurable, simpleSource, innerSimple);
    }
}
