package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassInternalName_10_STest {

    /**
     * Simple implementation of {@link ConfigMappingInterface} used to verify the default
     * {@code getClassInternalName()} implementation.
     */
    static class DummyConfig implements ConfigMappingInterface {
        // No additional members required.
    }

    @Test
    public void testGetClassInternalName() {
        // Arrange: create an instance of the dummy implementation.
        DummyConfig config = new DummyConfig();

        // Act: obtain the internal name via the method under test.
        String internalName = config.getClassInternalName();

        // Expected internal name is the fully‑qualified class name with dots replaced by '/'.
        String expected = DummyConfig.class.getName().replace('.', '/');

        // Assert: the method returns the expected value.
        assertEquals("The internal class name should match the JVM internal representation",
                expected, internalName);
    }
}
