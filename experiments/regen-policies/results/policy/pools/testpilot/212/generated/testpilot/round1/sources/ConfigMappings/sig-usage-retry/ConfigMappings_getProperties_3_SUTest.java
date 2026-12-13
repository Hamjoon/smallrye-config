package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link ConfigMappings#getProperties(ConfigClass)}.
 */
public class ConfigMappings_getProperties_3_SUTest {

    // A very small mapping interface used only for the test.
    @ConfigMapping(prefix = "dummy")
    public interface DummyConfig extends ConfigMapping {
        String foo();

        int bar();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Load the ConfigClass representation of the mapping interface
        ConfigClass configClass = ConfigMappingLoader.getConfigClass(DummyConfig.class);
        assertNotNull("ConfigClass should not be null", configClass);

        // Retrieve the properties map
        Map<String, Object> properties = ConfigMappings.getProperties(configClass);
        assertNotNull("Properties map should not be null", properties);

        // The mapping defines two properties: dummy.foo and dummy.bar
        assertThat("Exactly two properties are expected",
                properties.keySet(),
                Matchers.containsInAnyOrder("dummy.foo", "dummy.bar"));

        // Verify the type information of each property using reflection
        Object fooProp = properties.get("dummy.foo");
        Object barProp = properties.get("dummy.bar");

        assertNotNull("Property for dummy.foo should exist", fooProp);
        assertNotNull("Property for dummy.bar should exist", barProp);

        Method getType = fooProp.getClass().getMethod("getType");

        Class<?> fooType = (Class<?>) getType.invoke(fooProp);
        Class<?> barType = (Class<?>) getType.invoke(barProp);

        assertEquals("Type of dummy.foo should be String", String.class, fooType);
        assertEquals("Type of dummy.bar should be int", int.class, barType);
    }
}
