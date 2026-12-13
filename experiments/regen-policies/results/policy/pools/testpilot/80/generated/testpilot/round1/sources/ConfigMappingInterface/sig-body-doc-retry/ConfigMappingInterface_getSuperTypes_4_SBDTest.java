package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContaining;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 *
 * <p>
 * The original test tried to instantiate {@code ConfigMappingInterface} using a two‑argument
 * constructor that no longer exists in recent versions of SmallRye Config.  The current
 * implementation adds a third {@code ConfigMapping} argument.  This fixed test reflects that
 * change: it obtains the three‑argument constructor, passes {@code null} for the
 * {@code ConfigMapping} (which is acceptable for the purpose of this unit test), and then
 * verifies that {@code getSuperTypes()} returns the expected array.
 * </p>
 */
public class ConfigMappingInterface_getSuperTypes_4_SBDTest {

    // Simple hierarchy used only for the purpose of the test.
    static class ParentInterface {}
    static class ChildInterface extends ParentInterface {}

    @Test
    public void testGetSuperTypes() throws Exception {
        // Obtain the (non‑public) three‑argument constructor of ConfigMappingInterface:
        //   ConfigMappingInterface(Class<?> type,
        //                          ConfigMappingInterface[] superTypes,
        //                          ConfigMapping configMapping)
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class
                .getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, ConfigMapping.class);
        ctor.setAccessible(true);

        // Create a ConfigMappingInterface representing the parent.
        ConfigMappingInterface parent = ctor.newInstance(ParentInterface.class,
                                                          new ConfigMappingInterface[0],
                                                          null);

        // Create a ConfigMappingInterface representing the child, with the parent as its sole super type.
        ConfigMappingInterface child = ctor.newInstance(ChildInterface.class,
                                                         new ConfigMappingInterface[] { parent },
                                                         null);

        // Invoke the method under test.
        ConfigMappingInterface[] superTypes = child.getSuperTypes();

        // Verify the result.
        assertNotNull("Super types array must not be null", superTypes);
        assertEquals("There should be exactly one super type", 1, superTypes.length);
        assertThat("Super types array should contain the parent instance", superTypes,
                arrayContaining(parent));
    }
}
