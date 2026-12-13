package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Test for {@link ConfigMappingClass#getClassName()}.
 */
public class ConfigMappingClass_getClassName_3_STest {

    // Dummy configuration interface used for testing
    public interface DummyConfig {
        // no methods needed
    }

    @Test
    public void testGetClassName() throws Exception {
        // Obtain the (possibly non‑public) constructor that takes a Class argument
        Constructor<ConfigMappingClass> ctor = ConfigMappingClass.class.getDeclaredConstructor(Class.class);
        ctor.setAccessible(true);

        // Create an instance of ConfigMappingClass for the DummyConfig interface
        ConfigMappingClass mapping = ctor.newInstance(DummyConfig.class);

        // Verify that getClassName returns the fully‑qualified name of the supplied class
        String expected = DummyConfig.class.getName();
        String actual = mapping.getClassName();

        assertEquals("The class name returned by getClassName() should match the interface name",
                     expected, actual);
    }
}
