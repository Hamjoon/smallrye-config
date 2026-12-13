package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_STest {

    // A simple class that is NOT a config‑mapping
    static class NonConfig {
    }

    // A config‑mapping interface – the loader should generate a concrete implementation for it
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigMappingClass() {
        // 1. When the type is not a config‑mapping, the loader may return the same class
        //    or a generated subclass. In both cases the returned type must be assignable
        //    to the original class.
        Class<?> resultNonConfig = ConfigMappingLoader.getConfigMappingClass(NonConfig.class);
        assertNotNull("Result for non‑config class must not be null", resultNonConfig);
        assertTrue("Result must be assignable to the original non‑config class",
                NonConfig.class.isAssignableFrom(resultNonConfig));

        // 2. When the type is a config‑mapping, the loader must return a generated
        //    implementation that implements the config‑mapping interface.
        Class<?> resultConfig = ConfigMappingLoader.getConfigMappingClass(MyConfig.class);
        assertNotNull("Generated class must not be null", resultConfig);
        assertNotSame("Generated class must be different from the interface", MyConfig.class, resultConfig);
        assertTrue("Generated class must implement the config‑mapping interface",
                MyConfig.class.isAssignableFrom(resultConfig));
    }
}
