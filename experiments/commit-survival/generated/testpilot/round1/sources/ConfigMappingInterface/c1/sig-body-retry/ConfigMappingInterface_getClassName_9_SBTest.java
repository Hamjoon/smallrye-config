package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link ConfigMappingInterface#getClassName()}.
 *
 * <p>The original test tried to instantiate {@code ConfigMappingInterface} with a no‑arg
 * constructor, which does not exist.  In the current SmallRye Config implementation the
 * class has a package‑private constructor that takes the class name as a {@code String}
 * argument.  The test now uses that constructor via reflection, avoiding the need to
 * manipulate the private {@code className} field directly.</p>
 */
public class ConfigMappingInterface_getClassName_9_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // The expected class name that will be passed to the constructor
        String expectedClassName = "com.example.MyConfig";

        // Obtain the (package‑private) constructor that accepts a single String argument
        Constructor<ConfigMappingInterface> ctor =
                ConfigMappingInterface.class.getDeclaredConstructor(String.class);
        ctor.setAccessible(true); // allow access to the non‑public constructor

        // Create the instance using the constructor that sets the internal 'className' field
        ConfigMappingInterface mappingInterface = ctor.newInstance(expectedClassName);

        // Call the method under test
        String actualClassName = mappingInterface.getClassName();

        // Verify that the returned value matches the one supplied to the constructor
        assertEquals("The class name returned by getClassName() should match the constructor argument",
                expectedClassName, actualClassName);
    }
}
