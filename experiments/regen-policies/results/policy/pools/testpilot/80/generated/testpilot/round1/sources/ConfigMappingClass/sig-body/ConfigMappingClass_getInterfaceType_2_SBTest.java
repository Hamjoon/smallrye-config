package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingClass#getInterfaceType()}.
 */
public class ConfigMappingClass_getInterfaceType_2_SBTest {

    // a simple config interface used for the test
    public interface MyConfig {
        // no methods needed
    }

    @Test
    public void testGetInterfaceType() {
        // ConfigMappingClass expects the interface type and a (possibly null) context.
        // Passing null for the context is sufficient for this unit‑test.
        ConfigMappingClass configMapping = new ConfigMappingClass(MyConfig.class, null);

        Class<?> interfaceType = configMapping.getInterfaceType();

        // basic sanity checks
        assertNotNull("The returned interface type must not be null", interfaceType);
        assertEquals("The returned type must be the one supplied to the constructor",
                MyConfig.class, interfaceType);

        // Hamcrest style assertion for exact instance identity
        assertThat(interfaceType, Matchers.sameInstance(MyConfig.class));
    }
}
