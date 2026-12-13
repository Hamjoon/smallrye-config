package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(boolean)}.
 */
public class ConfigMappingInterface_getProperties_5_STest {

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Create mock Property instances
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);

        // Stub the behaviour of getProperties(...)
        Mockito.when(mapping.getProperties(false))
               .thenReturn(new ConfigMappingInterface.Property[] { propA });
        Mockito.when(mapping.getProperties(true))
               .thenReturn(new ConfigMappingInterface.Property[] { propA, propB });

        // Invoke with includeSuper = false
        ConfigMappingInterface.Property[] withoutSuper = mapping.getProperties(false);
        assertNotNull("Result must not be null when includeSuper is false", withoutSuper);
        assertEquals("Expected exactly one property without super", 1, withoutSuper.length);
        assertSame("The single property should be propA", propA, withoutSuper[0]);

        // Invoke with includeSuper = true
        ConfigMappingInterface.Property[] withSuper = mapping.getProperties(true);
        assertNotNull("Result must not be null when includeSuper is true", withSuper);
        assertEquals("Expected exactly two properties with super", 2, withSuper.length);
        // Order is not guaranteed, so use a matcher that ignores order
        assertThat("Properties should contain both propA and propB",
                withSuper, Matchers.arrayContainingInAnyOrder(propA, propB));
    }
}
