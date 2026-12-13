package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getToStringMethod_8_SBTest {

    @Test
    public void testGetToStringMethod() {
        // Choose a concrete enum constant for the expected value
        ConfigMappingInterface.ToStringMethod expected = ConfigMappingInterface.ToStringMethod.DEFAULT;

        // Build a ConfigMappingInterface instance – most constructor arguments are not
        // relevant for the getToStringMethod() behaviour, so we can safely pass nulls or
        // empty collections.
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                /* configMapping */ null,
                /* configClass   */ Object.class,
                /* namingStrategy*/ ConfigMapping.NamingStrategy.KEBAB_CASE,
                /* toStringMethod*/ expected,
                /* properties    */ Collections.emptyList(),
                /* superInterfaces*/ Collections.emptyList(),
                /* parent        */ null);

        // Verify that the getter returns the value supplied to the constructor
        assertEquals("The toStringMethod returned by getToStringMethod() should match the one set in the constructor",
                expected, cmi.getToStringMethod());
    }
}
