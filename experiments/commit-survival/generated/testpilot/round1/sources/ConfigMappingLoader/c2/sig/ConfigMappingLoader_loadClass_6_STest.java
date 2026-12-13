package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

public class ConfigMappingLoader_loadClass_6_STest {

    @Test
    public void testLoadClass() {
        // Arrange: mock metadata to return the fully‑qualified name of a known class
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");

        // Act: invoke the static loadClass method
        Class<?> loaded = ConfigMappingLoader.loadClass(Object.class, metadata);

        // Assert: the returned Class object should correspond to java.lang.String
        assertEquals(String.class, loaded);
    }
}
