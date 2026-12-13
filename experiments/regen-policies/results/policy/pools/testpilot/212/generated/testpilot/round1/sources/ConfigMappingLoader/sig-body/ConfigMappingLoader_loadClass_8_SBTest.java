package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 * This test verifies the fast‑path where the target class is already present
 * in the parent’s class loader and is assignable to the parent type.
 */
public class ConfigMappingLoader_loadClass_8_SBTest {

    // Simple parent interface used for the test
    public interface ParentInterface {}

    // Concrete implementation that will be discovered by the loader
    public static class ParentImpl implements ParentInterface {}

    @Test
    public void testLoadClass() {
        // Arrange – mock metadata to point to the already‑available implementation class
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn(ParentImpl.class.getName());
        // class bytes are not needed for this path; returning null is fine
        Mockito.when(metadata.getClassBytes()).thenReturn(null);

        // Act – invoke the static loader method
        Class<?> result = ConfigMappingLoader.loadClass(ParentInterface.class, metadata);

        // Assert – the returned class must be the concrete implementation
        assertNotNull("Resulting class should not be null", result);
        assertEquals("Loader should return the already loaded implementation class",
                ParentImpl.class, result);
        // Additionally verify that the returned class is assignable to the parent type
        assertTrue("Returned class must be assignable to the parent interface",
                ParentInterface.class.isAssignableFrom(result));
    }
}
