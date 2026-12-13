package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_5_SBDTest {

    /**
     * A minimal concrete implementation of {@link ConfigMappingInterface} that
     * exposes a {@code properties} field used by the default {@code getProperties()}
     * implementation.
     */
    static class DummyConfig implements ConfigMappingInterface {
        // The field name and type match the expectations of the default method.
        Property[] properties;

        DummyConfig(Property... props) {
            this.properties = props;
        }

        // The interface does not declare any other abstract methods that need
        // implementation for this test, so the class is otherwise empty.
    }

    @Test
    public void testGetProperties() {
        // Create two mock Property instances with distinct member names.
        Property p1 = Mockito.mock(Property.class);
        Mockito.when(p1.getMemberName()).thenReturn("first");
        Property p2 = Mockito.mock(Property.class);
        Mockito.when(p2.getMemberName()).thenReturn("second");

        // Instantiate the dummy config with the two properties.
        DummyConfig config = new DummyConfig(p1, p2);

        // Invoke the method under test.
        Property[] result = config.getProperties();

        // Basic sanity checks.
        assertNotNull("Resulting array must not be null", result);
        assertEquals("Resulting array must contain exactly two elements", 2, result.length);

        // Verify that both mock properties are present (order is not guaranteed).
        assertThat(java.util.Arrays.asList(result), Matchers.containsInAnyOrder(p1, p2));
    }
}
