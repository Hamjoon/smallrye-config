package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_isBeanStyleGetters_11_SBTest {

    // Interface with beanStyleGetters = true
    @ConfigMapping(beanStyleGetters = true)
    interface BeanStyleTrue {
        String getValue();
    }

    // Interface with beanStyleGetters = false (explicit)
    @ConfigMapping(beanStyleGetters = false)
    interface BeanStyleFalse {
        String getValue();
    }

    // Interface without @ConfigMapping annotation
    interface NoAnnotation {
        String getValue();
    }

    @Test
    public void testIsBeanStyleGetters() {
        // When the annotation is present and beanStyleGetters = true
        ConfigMappingInterface cmiTrue = new ConfigMappingInterface(BeanStyleTrue.class);
        assertTrue("Expected beanStyleGetters to be true for BeanStyleTrue", cmiTrue.isBeanStyleGetters());

        // When the annotation is present but beanStyleGetters = false
        ConfigMappingInterface cmiFalse = new ConfigMappingInterface(BeanStyleFalse.class);
        assertFalse("Expected beanStyleGetters to be false for BeanStyleFalse", cmiFalse.isBeanStyleGetters());

        // When the annotation is absent
        ConfigMappingInterface cmiNoAnno = new ConfigMappingInterface(NoAnnotation.class);
        assertFalse("Expected beanStyleGetters to be false when @ConfigMapping is missing", cmiNoAnno.isBeanStyleGetters());
    }
}
