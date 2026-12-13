package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_4_SBDTest {

    // Simple hierarchy used only for the purpose of the test.
    static class ParentInterface {}
    static class ChildInterface extends ParentInterface {}

    @Test
    public void testGetSuperTypes() throws Exception {
        // Obtain the (non‑public) constructor of ConfigMappingInterface.
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMappingInterface[].class);
        ctor.setAccessible(true);

        // Create a ConfigMappingInterface representing the parent.
        ConfigMappingInterface parent = ctor.newInstance(ParentInterface.class, new ConfigMappingInterface[0]);

        // Create a ConfigMappingInterface representing the child, with the parent as its sole super type.
        ConfigMappingInterface child = ctor.newInstance(ChildInterface.class, new ConfigMappingInterface[]{parent});

        // Invoke the method under test.
        ConfigMappingInterface[] superTypes = child.getSuperTypes();

        // Verify the result.
        assertNotNull("Super types array must not be null", superTypes);
        assertEquals("There should be exactly one super type", 1, superTypes.length);
        assertThat("Super types array should contain the parent instance", superTypes,
                Matchers.arrayContaining(parent));
    }
}
