package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSource_getConfigSources_7_SBUTest {

    @Test
    public void testGetConfigSources() throws Exception {
        // Mocks for the context and the simple config sources
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigSource simpleSource = Mockito.mock(ConfigSource.class);
        ConfigSource innerSimpleSource = Mockito.mock(ConfigSource.class);

        // Mock for a nested ConfigurableConfigSource that returns the inner simple source
        ConfigurableConfigSource nestedConfigurable = Mockito.mock(ConfigurableConfigSource.class);
        Mockito.when(nestedConfigurable.getConfigSources(context))
                .thenReturn(Collections.singletonList(innerSimpleSource));

        // Mock factory that returns a list containing a plain ConfigSource and the nested ConfigurableConfigSource
        ConfigSourceFactory factory = Mockito.mock(ConfigSourceFactory.class);
        Mockito.when(factory.getConfigSources(context))
                .thenReturn(Arrays.asList(simpleSource, nestedConfigurable));

        // Create a spy of ConfigurableConfigSource that will invoke the real default method.
        ConfigurableConfigSource subject = Mockito.mock(ConfigurableConfigSource.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked factory into the subject via reflection (the field name used in the source is 'factory')
        Field factoryField = subject.getClass().getDeclaredField("factory");
        factoryField.setAccessible(true);
        factoryField.set(subject, factory);

        // Execute the method under test
        List<ConfigSource> result = subject.getConfigSources(context);

        // Verify the result contains both simple sources, in the correct order
        assertThat(result, hasSize(2));
        assertThat(result, contains(simpleSource, innerSimpleSource));

        // Verify interactions
        Mockito.verify(factory).getConfigSources(context);
        Mockito.verify(nestedConfigurable).getConfigSources(context);
        Mockito.verifyNoMoreInteractions(factory, nestedConfigurable);
    }
}
