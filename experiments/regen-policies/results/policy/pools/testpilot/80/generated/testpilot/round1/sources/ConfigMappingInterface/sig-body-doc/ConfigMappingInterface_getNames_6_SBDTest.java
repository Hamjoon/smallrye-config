package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getNames_6_SBDTest {

    // A simple configuration mapping used only for the test.
    @ConfigMapping(prefix = "my")
    interface MyConfig extends ConfigMappingInterface {
        // The method name will be turned into a property name.
        String name();
    }

    @Test
    public void testGetNames() {
        // Create a minimal implementation – the body of the method is never used.
        MyConfig config = new MyConfig() {
            @Override
            public String name() {
                return null;
            }
        };

        // Invoke the default method that delegates to the static implementation.
        Map<String, Map<String, Set<String>>> names = config.getNames();

        // Basic sanity checks.
        assertNotNull("The returned map must not be null", names);
        assertTrue("The map must contain the configured prefix", names.containsKey("my"));

        Map<String, Set<String>> inner = names.get("my");
        assertNotNull("The inner map for prefix 'my' must not be null", inner);
        assertTrue("The inner map must contain the method name 'name'", inner.containsKey("name"));

        Set<String> propertyNames = inner.get("name");
        assertNotNull("The set of property names for method 'name' must not be null", propertyNames);
        assertTrue("The property set must contain the fully qualified property name",
                propertyNames.contains("my.name"));
    }
}
