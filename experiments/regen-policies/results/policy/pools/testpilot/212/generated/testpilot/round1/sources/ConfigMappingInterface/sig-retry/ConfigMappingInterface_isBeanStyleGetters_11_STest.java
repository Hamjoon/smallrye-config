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

        // The constructor of ConfigMappingInterface expects the interface class,
        // an array of parent ConfigMappingInterface objects and an array of Property objects.
        // For this test we do not need any parents or explicit properties, so we pass empty arrays.
        ConfigMappingInterface beanMapping = new ConfigMappingInterface(
                BeanStyle.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        ConfigMappingInterface propertyMapping = new ConfigMappingInterface(
                PropertyStyle.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        // The naming strategy is not used by isBeanStyleGetters(), but we keep it to show
        // that the test is independent of the strategy.
        assertTrue("Bean‑style getter should be detected", beanMapping.isBeanStyleGetters());
        assertFalse("Non‑bean‑style getter should not be detected", propertyMapping.isBeanStyleGetters());
    }
}
