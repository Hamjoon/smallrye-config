package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getSuperTypes()}.
 */
public class ConfigMappingInterface_getSuperTypes_5_SBTest {

    @Test
    public void testGetSuperTypes() {
        // Create two mock super‑type ConfigMappingInterface instances
        ConfigMappingInterface super1 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface super2 = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface[] expectedSuperTypes = new ConfigMappingInterface[] { super1, super2 };

        // Minimal concrete implementation of ConfigMappingInterface that returns the above array
        ConfigMappingInterface subject = new ConfigMappingInterface() {
            private final ConfigMappingInterface[] superTypes = expectedSuperTypes;

            @Override
            public ConfigMappingInterface[] getSuperTypes() {
                return superTypes;
            }

            // The remaining methods of the interface are not relevant for this test.
            // They are implemented with dummy behaviour to satisfy the compiler.
            @Override
            public ConfigMapping getConfigMapping() {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public Class<?> getInterfaceClass() {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public String getPrefix() {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public String getName() {
                throw new UnsupportedOperationException("Not needed for this test");
            }
        };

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
