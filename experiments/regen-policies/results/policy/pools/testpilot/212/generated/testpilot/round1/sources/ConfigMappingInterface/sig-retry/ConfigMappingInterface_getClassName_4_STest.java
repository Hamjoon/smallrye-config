package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_4_STest {

    /**
     * Verifies that the default implementation of {@code ConfigMappingInterface#getClassName()}
     * returns the fully‑qualified name of the concrete class that extends the base class.
     */
    @Test
    public void testGetClassName() {
        // A minimal concrete implementation of the base class.
        class DummyMapping extends ConfigMappingInterface {
            // No additional members are required for this test.
        }

        ConfigMappingInterface mapping = new DummyMapping();

        // The method under test should return the runtime class name of the instance.
        String expected = DummyMapping.class.getName();
        String actual = mapping.getClassName();

        assertEquals(
                "The class name returned by getClassName() should match the concrete implementation's name",
                expected,
                actual);
    }
}
