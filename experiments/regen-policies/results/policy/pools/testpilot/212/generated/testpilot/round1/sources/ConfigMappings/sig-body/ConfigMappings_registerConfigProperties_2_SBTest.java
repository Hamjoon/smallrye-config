package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClass;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 * This test verifies that invoking the method with an empty set of {@link ConfigClass}
 * does not throw any exception (the method should simply return).
 */
public class ConfigMappings_registerConfigProperties_2_SBTest {

    @Test
    public void testRegisterConfigPropertiesEmptySet() {
        // Arrange: a mock SmallRyeConfig and an empty set of ConfigClass
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClass> emptyConfigClasses = Collections.emptySet();

        // Act & Assert: the method should complete without throwing any exception
        try {
            ConfigMappings.registerConfigProperties(mockConfig, emptyConfigClasses);
        } catch (Exception e) {
            fail("registerConfigProperties should not throw an exception for an empty set, but threw: " + e);
        }
    }
}
