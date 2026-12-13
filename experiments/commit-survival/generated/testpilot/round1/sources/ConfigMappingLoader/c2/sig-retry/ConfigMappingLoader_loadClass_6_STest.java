package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 *
 * The original test used {@code Object.class} as the reference class. Since
 * {@code Object} is loaded by the bootstrap class loader, {@code
 * Object.class.getClassLoader()} returns {@code null}, causing a
 * {@link NullPointerException} when the loader attempts to call
 * {@code loadClass(String)} on it.
 *
 * By using a class that is loaded by the application class loader (e.g.
 * {@code ConfigMappingLoader.class}), we guarantee a non‑null class loader and
 * the method can successfully load the target class.
 */
public class ConfigMappingLoader_loadClass_6_STest {

    @Test
    public void testLoadClass() {
        // Arrange: mock metadata to return the fully‑qualified name of a known class
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");

        // Act: invoke the static loadClass method using a class with a non‑null class loader
        Class<?> loaded = ConfigMappingLoader.loadClass(ConfigMappingLoader.class, metadata);

        // Assert: the returned Class object should correspond to java.lang.String
        assertEquals(String.class, loaded);
    }
}
