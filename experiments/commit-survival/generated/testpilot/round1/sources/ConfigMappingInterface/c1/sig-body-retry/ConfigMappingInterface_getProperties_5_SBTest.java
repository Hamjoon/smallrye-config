package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties(boolean)}.
 * The test verifies both branches of the method:
 * <ul>
 *   <li>When {@code includeSuper} is {@code false}, the method should simply delegate to {@code getProperties()}.</li>
 *   <li>When {@code includeSuper} is {@code true} and there is no super‑interface, the result should be identical
 *       to the properties returned by {@code getProperties()} (the method creates a new array, so we compare the
 *       contents).</li>
 * </ul>
 */
public class ConfigMappingInterface_getProperties_5_SBTest {

    @Test
    public void testGetProperties() {
        // ----- arrange ---------------------------------------------------------
        // Create two mock Property instances that will be returned by the concrete getProperties().
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property[] ownProperties = new ConfigMappingInterface.Property[] { propA, propB };

        // Mock a super‑interface that reports no properties.
        ConfigMappingInterface superMapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(superMapping.getProperties()).thenReturn(new ConfigMappingInterface.Property[0]);
        // The super‑interface itself has no further super‑interface.
        Mockito.when(superMapping.getSuperInterface()).thenReturn(null);
        // Its getProperties(true) must also return an empty array (real default method will do that,
        // but we stub it explicitly to avoid any recursion issues).
        Mockito.when(superMapping.getProperties(true)).thenReturn(new ConfigMappingInterface.Property[0]);

        // Create a mock of ConfigMappingInterface that calls real default methods.
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);
        // Stub the no‑arg getProperties() method to return the array defined above.
        Mockito.when(mapping.getProperties()).thenReturn(ownProperties);
        // Stub getSuperInterface() to return the empty‑property super‑interface.
        Mockito.when(mapping.getSuperInterface()).thenReturn(superMapping);

        // ----- act -------------------------------------------------------------
        // 1. includeSuper = false – should delegate directly to the stubbed getProperties().
        ConfigMappingInterface.Property[] resultWithoutSuper = mapping.getProperties(false);
        // 2. includeSuper = true – there is a super interface but it contributes no properties,
        //    so the default implementation should return a new array containing only the own properties.
        ConfigMappingInterface.Property[] resultWithSuper = mapping.getProperties(true);

        // ----- assert -----------------------------------------------------------
        // For the false case the default method simply returns the array from getProperties(),
        // therefore the same reference should be observed.
        assertSame(
                "When includeSuper is false the returned array must be the exact one from getProperties()",
                ownProperties,
                resultWithoutSuper);

        // For the true case the default method creates a new array, so we compare the contents.
        assertEquals(
                "Array length must match the number of own properties",
                ownProperties.length,
                resultWithSuper.length);
        assertArrayEquals(
                "Array contents must be identical to the own properties",
                ownProperties,
                resultWithSuper);
    }
}
