package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_SBTest {

    @Test
    public void testGetConfigMappingClass() {
        // For a type that is not a configuration mapping (e.g., java.lang.String),
        // ConfigMappingClass.getConfigurationClass should return null,
        // and the loader must return the original type unchanged.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(String.class);
        assertSame("The returned class should be the original type when no mapping exists", String.class, result);
    }
}
