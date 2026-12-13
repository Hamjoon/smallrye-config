package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test verifies that the method returns the properties defined on the instance
 * when there are no super‑interface properties to merge, and that the returned
 * array contains exactly the properties that were set via reflection.
 */
public class ConfigMappingInterface_getProperties_5_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create a mock ConfigMappingInterface that calls real methods
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Create two mock Property objects
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("alpha");
        Mockito.when(propB.getMemberName()).thenReturn("beta");

        // The 'properties' field in ConfigMappingInterface is static, so we must set it on the class,
        // not on the mock instance.
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        // Preserve the original value so we can restore it after the test
        Object original = propertiesField.get(null);
        try {
            propertiesField.set(null, new ConfigMappingInterface.Property[] { propA, propB });

            // Invoke the method under test
            ConfigMappingInterface.Property[] result = config.getProperties();

            // Verify the result contains exactly the two properties we injected
            assertNotNull("Result must not be null", result);
            assertEquals("Result array length must be 2", 2, result.length);
            assertThat("Result must contain both properties", result,
                    Matchers.arrayContainingInAnyOrder(propA, propB));

            // Additionally, verify that the member names are as expected (order‑independent)
            Set<String> names = new HashSet<>();
            for (ConfigMappingInterface.Property p : result) {
                names.add(p.getMemberName());
            }
            assertTrue("Result must contain member name 'alpha'", names.contains("alpha"));
            assertTrue("Result must contain member name 'beta'", names.contains("beta"));
        } finally {
            // Restore the original static field value to avoid side‑effects on other tests
            propertiesField.set(null, original);
        }
    }
}
