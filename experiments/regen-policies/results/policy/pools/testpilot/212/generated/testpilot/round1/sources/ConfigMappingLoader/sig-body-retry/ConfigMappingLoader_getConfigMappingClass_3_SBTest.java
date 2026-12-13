package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_SBTest {

    /**
     * Dummy class used only for the purpose of this test.
     * It is not a configuration mapping and, unlike {@code java.lang.String},
     * it is loaded by the application class loader (which is never {@code null}).
     */
    private static class Dummy {}

    @Test
    public void testGetConfigMappingClass() {
        // For a type that is not a configuration mapping (e.g., the Dummy class defined above),
        // ConfigMappingLoader.getConfigMappingClass should return the original type unchanged.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Dummy.class);
        assertSame(
                "The returned class should be the original type when no mapping exists",
                Dummy.class,
                result);
    }
}
