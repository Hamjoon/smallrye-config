package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#hasNamingStrategy()}.
 */
public class ConfigMappingInterface_hasNamingStrategy_6_SBTest {

    // Dummy interfaces for the test
    @ConfigMapping
    interface AnnotatedInterface {}

    interface NonAnnotatedInterface {}

    @Test
    public void testHasNamingStrategy() throws Exception {
        // Create a mock that calls real methods
        ConfigMappingInterface cmi = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the interface type
        Field interfaceTypeField = ConfigMappingInterface.class.getDeclaredField("interfaceType");
        interfaceTypeField.setAccessible(true);

        // Scenario 1: the interface is annotated with @ConfigMapping → should be true
        interfaceTypeField.set(cmi, AnnotatedInterface.class);
        assertTrue("hasNamingStrategy() should return true when @ConfigMapping is present",
                cmi.hasNamingStrategy());

        // Scenario 2: the interface is NOT annotated → should be false
        interfaceTypeField.set(cmi, NonAnnotatedInterface.class);
        assertFalse("hasNamingStrategy() should return false when @ConfigMapping is absent",
                cmi.hasNamingStrategy());
    }
}
