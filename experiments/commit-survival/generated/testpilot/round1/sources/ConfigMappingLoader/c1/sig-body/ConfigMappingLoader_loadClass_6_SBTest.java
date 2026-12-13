package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingMetadata;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)}.
 * <p>
 * The test verifies the happy‑path where the target class is already present in the
 * {@link ClassLoader} of the parent type and is assignable to the parent. In this
 * situation the loader must simply return the already loaded class without trying
 * to define a new one.
 */
public class ConfigMappingLoader_loadClass_6_SBTest {

    /** Simple parent interface used for the test. */
    public interface Parent {}

    /** Concrete implementation that implements {@link Parent}. */
    public static class DummyImpl implements Parent {}

    @Test
    public void testLoadClass() {
        // ------------------------------------------------------------
        // Arrange – mock the ConfigMappingMetadata to describe DummyImpl
        // ------------------------------------------------------------
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn(DummyImpl.class.getName());
        // The byte array is not used when the class is already loadable,
        // but the method signature requires a non‑null value.
        Mockito.when(metadata.getClassBytes()).thenReturn(new byte[0]);

        // ------------------------------------------------------------
        // Act – invoke the loader
        // ------------------------------------------------------------
        Class<?> result = ConfigMappingLoader.loadClass(Parent.class, metadata);

        // ------------------------------------------------------------
        // Assert – the returned class must be DummyImpl and be assignable
        // ------------------------------------------------------------
        assertNotNull("Resulting class must not be null", result);
        assertEquals("Returned class should be DummyImpl", DummyImpl.class, result);
        assertTrue("Returned class must be assignable to Parent", Parent.class.isAssignableFrom(result));
    }
}
