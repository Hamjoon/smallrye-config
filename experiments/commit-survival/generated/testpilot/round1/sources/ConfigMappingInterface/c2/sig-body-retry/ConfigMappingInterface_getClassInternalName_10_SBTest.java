package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_SBTest {

    @Test
    public void testGetClassInternalName() {
        // Provide a concrete implementation that returns a known class name
        ConfigMappingInterface cfg = new ConfigMappingInterface() {
            @Override
            public String getClassName() {
                return "com.example.MyConfig";
            }
        };

        // Invoke the method under test
        String internalName = cfg.getClassInternalName();

        // Verify that the '.' characters are correctly replaced with '/'
        assertEquals("com/example/MyConfig", internalName);
    }
}
