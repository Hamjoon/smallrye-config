package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_SBTest {

    @Test
    public void testGetConfigMappingClass() {
        // A simple class without any SmallRye ConfigMapping annotations.
        class NoMapping {}

        // The loader should simply return the original class when no mapping is present.
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(NoMapping.class);
        assertSame("When no ConfigMapping is present, the original class should be returned",
                NoMapping.class, result);
    }
}
