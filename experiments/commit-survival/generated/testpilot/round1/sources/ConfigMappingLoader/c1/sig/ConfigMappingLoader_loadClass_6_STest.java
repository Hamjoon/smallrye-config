package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingLoader_loadClass_6_STest {

    // a dummy implementation class that the loader should be able to load
    public static class DummyImpl {
    }

    @Test
    public void testLoadClass() {
        // Arrange – create a mock ConfigMappingMetadata that returns the name of DummyImpl
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn(DummyImpl.class.getName());

        // Act – ask the loader to load the class
        Class<?> loaded = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_6_STest.class, metadata);

        // Assert – the returned class must be exactly DummyImpl
        assertThat(loaded, is(DummyImpl.class));
    }
}
