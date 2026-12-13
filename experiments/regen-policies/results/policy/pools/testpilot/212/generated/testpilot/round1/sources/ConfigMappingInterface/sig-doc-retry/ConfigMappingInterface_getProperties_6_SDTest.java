package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_6_SDTest {

    // ----------------------------------------------------------------------
    // Helper mapping interfaces used for the test
    // ----------------------------------------------------------------------
    interface BaseConfig {
        String base();
    }

    @ConfigMapping(prefix = "my")
    interface MyConfig extends BaseConfig {
        String name();

        int port();
    }

    // A concrete class that implements the mapping interface and also
    // extends ConfigMappingInterface so that the default implementation of
    // getProperties() can be exercised.
    static class MyConfigImpl extends ConfigMappingInterface implements MyConfig {
        @Override
        public String name() {
            return null;
        }

        @Override
        public int port() {
            return 0;
        }

        @Override
        public String base() {
            return null;
        }
    }

    @Test
    public void testGetProperties() {
        ConfigMappingInterface cfg = new MyConfigImpl();

        // Invoke the method under test
        Property[] properties = cfg.getProperties();

        // Basic sanity checks
        assertNotNull("The returned Property array must not be null", properties);
        assertEquals("There should be exactly three properties (including inherited ones)",
                3, properties.length);

        // Verify that each expected property name is present
        boolean hasName = false;
        boolean hasPort = false;
        boolean hasBase = false;
        for (Property p : properties) {
            String propName = p.name(); // Property provides a name() accessor
            if ("name".equals(propName)) {
                hasName = true;
            } else if ("port".equals(propName)) {
                hasPort = true;
            } else if ("base".equals(propName)) {
                hasBase = true;
            }
        }

        assertTrue("Property 'name' should be present", hasName);
        assertTrue("Property 'port' should be present", hasPort);
        assertTrue("Property 'base' (inherited) should be present", hasBase);
    }
}
