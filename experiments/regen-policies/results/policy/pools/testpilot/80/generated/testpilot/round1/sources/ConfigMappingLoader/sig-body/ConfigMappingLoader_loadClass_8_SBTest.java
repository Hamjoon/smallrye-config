package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 * This test verifies the fast‑path where the target class is already present in the
 * parent class‑loader and is assignable to the requested parent type.
 */
public class ConfigMappingLoader_loadClass_8_SBTest {

    @Test
    public void testLoadClass() {
        // Arrange: a parent type that String implements (Serializable)
        Class<?> parent = java.io.Serializable.class;

        // Mock ConfigMappingMetadata to return the fully‑qualified name of java.lang.String.
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");
        // The byte array is irrelevant for this path because the class will be found.
        Mockito.when(metadata.getClassBytes()).thenReturn(new byte[0]);

        // Act: invoke the loader.
        Class<?> result = ConfigMappingLoader.loadClass(parent, metadata);

        // Assert: the returned class should be java.lang.String and be assignable to the parent.
        assertThat(result, is(String.class));
        assertTrue(parent.isAssignableFrom(result));
    }
}
