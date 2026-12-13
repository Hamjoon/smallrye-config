package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_SUTest {

    @Test
    public void testGetProperties() throws Exception {
        // ------------------------------------------------------------
        // A tiny config‑mapping interface used only for this test.
        // ------------------------------------------------------------
        interface TestConfig {
            String foo();                     // abstract – should become a property
            int bar();                         // abstract – should become a property
            default String baz() { return "baz"; } // default – must be ignored
            static String staticMethod() { return "static"; } // static – must be ignored
        }

        // Obtain only the methods declared directly on the interface.
        Method[] declaredMethods = TestConfig.class.getDeclaredMethods();

        // Call the method under test.  The whole range of methods is examined.
        ConfigMappingInterface.Property[] properties =
                ConfigMappingInterface.getProperties(declaredMethods, 0, declaredMethods.length);

        // ------------------------------------------------------------
        // Verify that only the two abstract accessor methods are present.
        // ------------------------------------------------------------
        assertEquals("Only abstract accessor methods should be turned into properties", 2, properties.length);

        // The Property class does not expose its Method via a public API, so we reach in
        // via reflection to obtain the underlying Method instance.
        java.lang.reflect.Field methodField = ConfigMappingInterface.Property.class.getDeclaredField("method");
        methodField.setAccessible(true);

        Set<String> propertyMethodNames = new HashSet<>();
        for (ConfigMappingInterface.Property p : properties) {
            Method m = (Method) methodField.get(p);
            propertyMethodNames.add(m.getName());
        }

        // Expected method names
        assertTrue("Property for method foo() should be present", propertyMethodNames.contains("foo"));
        assertTrue("Property for method bar() should be present", propertyMethodNames.contains("bar"));

        // Ensure default and static methods are not turned into properties
        assertFalse("Default method baz() must not be a property", propertyMethodNames.contains("baz"));
        assertFalse("Static method staticMethod() must not be a property", propertyMethodNames.contains("staticMethod"));
    }
}
