package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigMappingLoader_loadClass_8_STest {

    @Test
    public void testLoadClass() {
        // Arrange: mock metadata to return the fully‑qualified name of a known class
        ConfigMappingMetadata metadata = mock(ConfigMappingMetadata.class);
        when(metadata.getClassName()).thenReturn("java.lang.String");

        // Act: invoke the static method under test
        Class<?> result = ConfigMappingLoader.loadClass(ConfigMappingLoader.class, metadata);

        // Assert: the returned Class object should be java.lang.String
        assertEquals(String.class, result);
    }
}
