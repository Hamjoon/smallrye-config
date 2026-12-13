package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_SBTest {

    /**
     * Simple concrete implementation of {@link ConfigMappingInterface}
     * that only provides a class name. All other methods are left as
     * default (or are not required for this test).
     */
    private static class TestMapping implements ConfigMappingInterface {
        @Override
        public String getClassName() {
            return "com.example.MyConfig";
        }
    }

    @Test
    public void testGetClassInternalName() {
        // Use the concrete implementation instead of a mock
        ConfigMappingInterface mapping = new TestMapping();

        // Invoke the method under test
        String internalName = mapping.getClassInternalName();

        // Verify that the dot‑separated name is correctly converted to internal form
        assertEquals("com/example/MyConfig", internalName);
    }
}
