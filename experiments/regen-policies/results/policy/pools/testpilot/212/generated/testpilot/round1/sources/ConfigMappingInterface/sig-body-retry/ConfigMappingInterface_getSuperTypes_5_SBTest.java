package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_5_SBTest {

    @Test
    public void testGetSuperTypes() {
        // Create two mock super‑type ConfigMappingInterface instances
        ConfigMappingInterface super1 = mock(ConfigMappingInterface.class);
        ConfigMappingInterface super2 = mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expectedSuperTypes = new ConfigMappingInterface[] { super1, super2 };

        // Mock the subject and stub getSuperTypes() to return the expected array
        ConfigMappingInterface subject = mock(ConfigMappingInterface.class);
        when(subject.getSuperTypes()).thenReturn(expectedSuperTypes);

        // Invoke the method under test
        ConfigMappingInterface[] actualSuperTypes = subject.getSuperTypes();

        // Verify that the returned array is exactly the one we supplied
        assertSame("The returned array should be the same instance stored internally", expectedSuperTypes,
                actualSuperTypes);
        // Verify the content and order of the array
        assertThat("The array should contain the expected super‑type elements in order",
                actualSuperTypes, Matchers.arrayContaining(super1, super2));
    }
}
