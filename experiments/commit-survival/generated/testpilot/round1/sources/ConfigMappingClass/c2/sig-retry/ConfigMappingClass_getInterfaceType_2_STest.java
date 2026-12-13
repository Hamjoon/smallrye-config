package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingClass#getInterfaceType()}.
 */
public class ConfigMappingClass_getInterfaceType_2_STest {

    // A simple config‑mapping interface used for the test
    public interface MyConfigMapping {
        // no methods needed
    }

    @Test
    public void testGetInterfaceType() {
        // Use the public factory method to obtain a ConfigMappingClass instance.
        // This avoids the need to mock internal infrastructure and works with the
        // actual implementation provided by SmallRye Config.
        ConfigMappingClass mappingClass = ConfigMappingClass.of(MyConfigMapping.class);

        // Verify that getInterfaceType returns the exact interface class we supplied
        Class<?> result = mappingClass.getInterfaceType();
        assertSame(
                "The interface type returned by getInterfaceType() should be MyConfigMapping.class",
                MyConfigMapping.class,
                result);
    }
}
