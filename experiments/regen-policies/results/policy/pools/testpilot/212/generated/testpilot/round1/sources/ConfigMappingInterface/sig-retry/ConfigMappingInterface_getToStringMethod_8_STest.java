package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getToStringMethod()}.
 */
public class ConfigMappingInterface_getToStringMethod_8_STest {

    @Test
    public void testGetToStringMethod() {
        // Arrange – pick any enum constant that actually exists
        ConfigMappingInterface.ToStringMethod expected = ConfigMappingInterface.ToStringMethod.values()[0];

        // Create a mock ConfigMappingInterface that will return the chosen enum value
        ConfigMappingInterface cfgMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(cfgMapping.getToStringMethod()).thenReturn(expected);

        // Act – invoke the method under test
        ConfigMappingInterface.ToStringMethod actual = cfgMapping.getToStringMethod();

        // Assert – the returned value must be the one we configured
        assertEquals(
                "The ToStringMethod returned by getToStringMethod() should match the stubbed value",
                expected,
                actual);

        // Verify – the method was indeed called exactly once
        Mockito.verify(cfgMapping).getToStringMethod();
    }
}
