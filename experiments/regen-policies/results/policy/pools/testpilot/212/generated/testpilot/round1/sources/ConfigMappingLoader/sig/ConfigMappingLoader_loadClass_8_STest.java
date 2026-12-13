package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config._private.ConfigMessages;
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
        // Arrange: mock metadata to return a known class name that can be loaded.
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");

        // Act: invoke the static method under test.
        Class<?> loadedClass = ConfigMappingLoader.loadClass(ConfigMappingLoader_loadClass_8_STest.class, metadata);

        // Assert: the returned class should be java.lang.String.
        assertEquals("The loaded class should be java.lang.String", String.class, loadedClass);
    }
}
