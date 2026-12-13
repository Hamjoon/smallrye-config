package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 * The test verifies that the method does not throw a {@link ConfigValidationException}
 * for both an empty and a non‑empty set of {@link ConfigMappings.ConfigClass}
 * instances.
 */
public class ConfigMappings_registerConfigMappings_1_SBTest {

    /**
     * A minimal dummy configuration mapping interface used only to provide a
     * non‑null {@code classType} for the mocked {@link ConfigMappings.ConfigClass}
     * instance.
     */
    private interface DummyConfig extends ConfigMappingInterface {
        // No methods – this is just a marker type.
    }

    @Test
    public void testRegisterConfigMappings() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // A mock SmallRyeConfig – the implementation is not exercised by the
        // method under test, it is only passed through.
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // An empty set – the method should simply return without invoking any
        // internal mapping logic.
        Set<ConfigMappings.ConfigClass> emptySet = Collections.emptySet();

        // A non‑empty set containing a mocked ConfigClass.  The concrete type of
        // ConfigClass is not important for this test; we only need a distinct
        // instance to make the set non‑empty.  The method under test validates
        // that the ConfigClass provides a non‑null class type, so we stub that
        // method to return a valid class.
        ConfigMappings.ConfigClass mockConfigClass = Mockito.mock(ConfigMappings.ConfigClass.class);
        Mockito.when(mockConfigClass.getClassType()).thenReturn(DummyConfig.class);
        Set<ConfigMappings.ConfigClass> nonEmptySet = new HashSet<>();
        nonEmptySet.add(mockConfigClass);

        // --------------------------------------------------------------------
        // Act & Assert – empty set
        // --------------------------------------------------------------------
        try {
            ConfigMappings.registerConfigMappings(mockConfig, emptySet);
        } catch (Exception e) {
            fail("registerConfigMappings threw an exception for an empty set: " + e);
        }

        // --------------------------------------------------------------------
        // Act & Assert – non‑empty set
        // --------------------------------------------------------------------
        try {
            ConfigMappings.registerConfigMappings(mockConfig, nonEmptySet);
        } catch (Exception e) {
            fail("registerConfigMappings threw an exception for a non‑empty set: " + e);
        }

        // If we reach this point the method behaved as expected.
        assertTrue("Method completed without throwing", true);
    }
}
