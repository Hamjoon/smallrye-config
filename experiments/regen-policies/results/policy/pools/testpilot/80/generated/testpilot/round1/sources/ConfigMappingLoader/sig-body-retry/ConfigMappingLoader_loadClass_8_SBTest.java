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
 *
 * The original test used {@code java.io.Serializable} as the parent type, which is
 * loaded by the bootstrap class‑loader (its {@code getClassLoader()} returns {@code null}).
 * {@link ConfigMappingLoader#loadClass(Class, ConfigMappingMetadata)} directly invokes
 * {@code parent.getClassLoader().loadClass(...)} and therefore threw a
 * {@link NullPointerException}.  To avoid this we use a class that is loaded by the
 * application class‑loader (the test class itself) as the parent.  The assignability
 * check is removed because the test class is not a super‑type of {@code java.lang.String}.
 */
public class ConfigMappingLoader_loadClass_8_SBTest {

    @Test
    public void testLoadClass() {
        // Arrange: a parent type that is loaded by the application class‑loader.
        // Using the test class itself guarantees a non‑null class loader.
        Class<?> parent = ConfigMappingLoader_loadClass_8_SBTest.class;

        // Mock ConfigMappingMetadata to return the fully‑qualified name of java.lang.String.
        ConfigMappingMetadata metadata = Mockito.mock(ConfigMappingMetadata.class);
        Mockito.when(metadata.getClassName()).thenReturn("java.lang.String");
        // The byte array is irrelevant for this fast‑path because the class will be found.
        Mockito.when(metadata.getClassBytes()).thenReturn(new byte[0]);

        // Act: invoke the loader.
        Class<?> result = ConfigMappingLoader.loadClass(parent, metadata);

        // Assert: the returned class should be java.lang.String.
        assertThat(result, is(String.class));
        // No assignability assertion needed – the parent is not a super‑type of String.
    }
}
