package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassInternalName_10_STest {

    @Test
    public void testGetClassInternalName() {
        // A simple concrete subclass of ConfigMappingInterface.
        // The implementation of getClassInternalName() should return the
        // internal name of the concrete class (i.e. the binary name with '/' separators).
        class Dummy extends ConfigMappingInterface {
            // No additional members needed.
        }

        Dummy dummy = new Dummy();

        // Expected internal name: binary name with '.' replaced by '/'.
        String expected = Dummy.class.getName().replace('.', '/');

        // Verify that the method returns the expected value.
        assertEquals(
                "The internal class name should match the binary name with '/' separators",
                expected,
                dummy.getClassInternalName()
        );
    }
}
