package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test creates a minimal concrete instance of {@code ConfigMappingInterface}
 * using its package‑private constructor, supplies an empty {@code Property[]} array,
 * and verifies that the method returns a non‑null, empty array without throwing any exception.
 */
public class ConfigMappingInterface_getProperties_5_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain the (package‑private) constructor of ConfigMappingInterface.
        //    The signature is:
        //        ConfigMappingInterface(Class<?> configClass,
        //                               ConfigMappingInterface[] parentMappings,
        //                               Property[] properties)
        // --------------------------------------------------------------------
        Constructor<ConfigMappingInterface> ctor =
                ConfigMappingInterface.class.getDeclaredConstructor(
                        Class.class,
                        ConfigMappingInterface[].class,
                        ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);

        // --------------------------------------------------------------------
        // 2. Create an instance with an empty Property[] array.
        //    - configClass: any class (Object.class is fine)
        //    - parentMappings: empty array (no parent mappings)
        //    - properties: empty Property[] array
        // --------------------------------------------------------------------
        ConfigMappingInterface configMapping = ctor.newInstance(
                Object.class,
                new ConfigMappingInterface[0],
                new ConfigMappingInterface.Property[0]);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        ConfigMappingInterface.Property[] result = configMapping.getProperties();

        // --------------------------------------------------------------------
        // 4. Verify the contract: the result must be non‑null and contain no elements.
        // --------------------------------------------------------------------
        assertNotNull("The returned Property array must not be null", result);
        assertEquals("The returned Property array must be empty", 0, result.length);
    }
}
