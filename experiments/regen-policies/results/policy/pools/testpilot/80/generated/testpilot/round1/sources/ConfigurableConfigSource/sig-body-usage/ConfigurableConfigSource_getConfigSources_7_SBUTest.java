package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

public class ConfigurableConfigSource_getConfigSources_7_SBUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Mocks
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        ConfigurableConfigSource outer = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        ConfigurableConfigSource inner = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);
        ConfigSource leaf1 = Mockito.mock(ConfigSource.class);
        ConfigSource leaf2 = Mockito.mock(ConfigSource.class);

        // Set the private 'factory' field of the outer ConfigurableConfigSource
        Field factoryField = outer.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(outer, factory);

        // Stub the factory to return an inner ConfigurableConfigSource and a leaf ConfigSource
        Mockito.when(factory.getConfigSources(context)).thenReturn(List.of(inner, leaf1));

        // Stub the inner ConfigurableConfigSource to return its own leaf
        Mockito.when(inner.getConfigSources(context)).thenReturn(List.of(leaf2));

        // Invoke the method under test
        List<ConfigSource> result = outer.getConfigSources(context);

        // Verify the flattened result: leaf2 (from inner) followed by leaf1
        assertEquals(2, result.size());
        assertThat(result, contains(leaf2, leaf1));
    }
}
