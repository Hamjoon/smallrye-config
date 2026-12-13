package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties(boolean)}.
 *
 * The test verifies both execution paths:
 * <ul>
 *   <li>When {@code includeSuper} is {@code false}, the method should delegate to {@code getProperties()}.</li>
 *   <li>When {@code includeSuper} is {@code true}, the method should merge super‑properties (which are empty for a plain mock)
 *       with the properties returned by {@code getProperties()}.</li>
 * </ul>
 */
public class ConfigMappingInterface_getProperties_5_SBUTest {

    @Test
    public void testGetProperties() {
        // Create a mock of the interface that calls real default methods.
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Mock a Property instance that will be returned by getProperties().
        ConfigMappingInterface.Property mockProperty = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] singlePropertyArray = new ConfigMappingInterface.Property[] { mockProperty };

        // Stub the no‑arg getProperties() method to return the single‑element array.
        Mockito.when(config.getProperties()).thenReturn(singlePropertyArray);
        // Stub the super‑properties method to return an empty array (the default implementation may return null).
        Mockito.when(config.getSuperProperties()).thenReturn(new ConfigMappingInterface.Property[0]);

        // -----------------------------------------------------------------
        // 1. includeSuper = false  → should return exactly what getProperties() returns.
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property[] resultWithoutSuper = config.getProperties(false);
        assertNotNull("Result must not be null", resultWithoutSuper);
        assertEquals("Array length must be 1", 1, resultWithoutSuper.length);
        assertSame("Returned property must be the stubbed one", mockProperty, resultWithoutSuper[0]);

        // -----------------------------------------------------------------
        // 2. includeSuper = true  → with no super‑properties the method should still
        //    return the same single property.
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property[] resultWithSuper = config.getProperties(true);
        assertNotNull("Result must not be null", resultWithSuper);
        assertEquals("Array length must be 1", 1, resultWithSuper.length);
        assertSame("Returned property must be the stubbed one", mockProperty, resultWithSuper[0]);
    }
}
