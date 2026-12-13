package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link ConfigMappingClass#getClassName()}.
 */
public class ConfigMappingClass_getClassName_3_STest {

    // Dummy configuration interface used for testing
    public interface DummyConfig {
        // no methods needed
    }

    @Test
    public void testGetClassName() {
        // Use the public factory method to obtain a ConfigMappingClass instance
        ConfigMappingClass mapping = ConfigMappingClass.of(DummyConfig.class);

        // Verify that getClassName returns the fully‑qualified name of the supplied class
        String expected = DummyConfig.class.getName();
        String actual = mapping.getClassName();

        assertEquals("The class name returned by getClassName() should match the interface name",
                     expected, actual);
    }
}
