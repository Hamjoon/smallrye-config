package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_isBeanStyleGetters_11_STest {

    // Simple config mapping interfaces used for the test
    interface BeanStyle {
        String getFoo();
    }

    interface PropertyStyle {
        String foo();
    }

    @Test
    public void testIsBeanStyleGetters() {
        // The naming strategy does not influence bean‑style detection, any value works.
        ConfigMapping.NamingStrategy strategy = ConfigMapping.NamingStrategy.KEBAB_CASE;

        ConfigMappingInterface beanMapping = new ConfigMappingInterface(BeanStyle.class, strategy);
        ConfigMappingInterface propertyMapping = new ConfigMappingInterface(PropertyStyle.class, strategy);

        assertTrue("Bean‑style getter should be detected", beanMapping.isBeanStyleGetters());
        assertFalse("Non‑bean‑style getter should not be detected", propertyMapping.isBeanStyleGetters());
    }
}
