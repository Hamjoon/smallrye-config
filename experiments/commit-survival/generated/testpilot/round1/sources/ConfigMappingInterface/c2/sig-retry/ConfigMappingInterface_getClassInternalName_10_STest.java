package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the default {@code getClassInternalName()} implementation
 * provided by {@link ConfigMappingInterface}.
 */
public class ConfigMappingInterface_getClassInternalName_10_STest {

    /**
     * Simple subclass of {@link ConfigMappingInterface} used to exercise the
     * {@code getClassInternalName()} method. No additional behaviour is required.
     */
    static class DummyConfig extends ConfigMappingInterface {
        // No extra members or methods are needed for this test.
    }

    @Test
    public void testGetClassInternalName() {
        // Arrange – create an instance of the dummy subclass.
        DummyConfig config = new DummyConfig();

        // Act – obtain the internal name via the method under test.
        String internalName = config.getClassInternalName();

        // Expected internal name is the fully‑qualified class name with dots replaced by '/'.
        String expected = DummyConfig.class.getName().replace('.', '/');

        // Assert – the method returns the expected JVM internal representation.
        assertEquals("The internal class name should match the JVM internal representation",
                expected, internalName);
    }
}
