package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMappingClass_3_SBTest {

    @Test
    public void testGetConfigMappingClass() {
        // ----- 1. Non‑config‑mapping class: should be returned unchanged -----
        class PlainClass {}
        Class<?> plainResult = ConfigMappingLoader.getConfigMappingClass(PlainClass.class);
        assertSame("A non‑config‑mapping type must be returned unchanged", PlainClass.class, plainResult);

        // ----- 2. Config‑mapping interface: should return a generated implementation -----
        @ConfigMapping(prefix = "test")
        interface TestConfig {
            String value();
        }

        Class<?> mappingResult = ConfigMappingLoader.getConfigMappingClass(TestConfig.class);
        assertNotNull("The result for a config‑mapping interface must not be null", mappingResult);
        assertNotSame("A generated implementation class must differ from the interface", TestConfig.class, mappingResult);
        assertTrue("The generated class must implement the config‑mapping interface",
                TestConfig.class.isAssignableFrom(mappingResult));
    }
}
