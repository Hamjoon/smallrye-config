package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 */
public class ConfigMappingLoader_loadClass_8_STest {

    @Test
    public void testLoadClass() {
        // Arrange: create a mock metadata that supplies all values used by the loader.
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        // The class we want to load.
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");
        // Provide a non‑null class loader (the test class’s loader works fine).
        Mockito.when(metadata.getClassLoader()).thenReturn(this.getClass().getClassLoader());
        // The remaining methods are not relevant for this test but must return non‑null
        // values that the loader can safely handle.
        Mockito.when(metadata.getPrefix()).thenReturn("");
        Mockito.when(metadata.getNamingStrategy()).thenReturn(null);
        Mockito.when(metadata.getNamingStrategyClassName()).thenReturn(null);
        Mockito.when(metadata.getNamingStrategyClassLoader()).thenReturn(null);

        // Act: invoke the static method under test.
        Class<?> loadedClass = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_8_STest.class, metadata);

        // Assert: the returned class should be java.lang.String.
        assertEquals("The loaded class should be java.lang.String", String.class, loadedClass);
    }
}
