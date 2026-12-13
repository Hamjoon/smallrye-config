package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Fixed test for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 *
 * <p>The original test used the test class itself as the caller which caused
 * {@code ConfigMappingLoader} to look for the class bytes in the wrong location,
 * resulting in a {@code NullPointerException}. Using the concrete implementation
 * class as the caller ensures that the correct class loader and resource path are
 * used.</p>
 */
public class ConfigMappingLoader_loadClass_6_STest {

    /** A simple dummy implementation class that the loader should be able to load. */
    public static class DummyImpl {
    }

    @Test
    public void testLoadClass() {
        // Arrange – create a mock ConfigMappingMetadata that returns the name of DummyImpl
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn(DummyImpl.class.getName());

        // Act – ask the loader to load the class, using DummyImpl as the caller
        Class<?> loaded = ConfigMappingLoader.loadClass(DummyImpl.class, metadata);

        // Assert – the returned class must be exactly DummyImpl
        assertThat(loaded, is(DummyImpl.class));
    }
}
