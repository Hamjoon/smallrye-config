package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Test for {@link ConfigMappings#getProperties(ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getProperties_3_SUTest {

    // A simple config‑mapping interface used only for the test.
    interface MyConfig extends ConfigMappingInterface {
        String foo();          // property name will be derived from the method name
    }

    @Test
    public void testGetProperties() {
        // Build the ConfigClassWithPrefix that the API expects.
        ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test.
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);

        // Basic sanity checks.
        assertNotNull("The returned map must not be null", properties);
        assertThat("The map must contain at least one entry", properties.keySet(), Matchers.hasItem("my.foo"));

        // Verify that the property metadata object is present and of the expected type.
        Property fooProperty = properties.get("my.foo");
        assertNotNull("Property metadata for 'my.foo' must be present", fooProperty);
    }
}
