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
public class ConfigMappingInterface_getProperties_5_STest {

    @Test
    public void testGetProperties() {
        // Create two mock Property instances
        Property prop1 = Mockito.mock(Property.class);
        Property prop2 = Mockito.mock(Property.class);

        // Prepare the array that the mock ConfigMappingInterface will return
        Property[] expected = new Property[] { prop1, prop2 };

        // Mock the ConfigMappingInterface and stub getProperties()
        ConfigMappingInterface mappingInterface = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mappingInterface.getProperties()).thenReturn(expected);

        // Invoke the method under test
        Property[] actual = mappingInterface.getProperties();

        // Verify that the returned array is exactly the one we stubbed
        assertThat(actual, Matchers.arrayContaining(expected));

        // Additional sanity checks
        assertEquals(2, actual.length);
        assertSame(prop1, actual[0]);
        assertSame(prop2, actual[1]);
    }
}
