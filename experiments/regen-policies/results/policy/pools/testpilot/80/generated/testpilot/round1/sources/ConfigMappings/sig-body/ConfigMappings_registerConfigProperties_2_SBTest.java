package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_SBTest {

    @Test
    public void testRegisterConfigProperties() {
        // Create a mock SmallRyeConfig – the method under test should not interact with it
        // when the supplied set of ConfigClassWithPrefix is empty.
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // Empty set – the method should simply return without doing anything.
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Invoke the method under test – it must not throw any exception.
        try {
            ConfigMappings.registerConfigProperties(mockConfig, emptySet);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception for an empty set: " + e);
        }

        // Verify that the mock config was not touched at all.
        Mockito.verifyZeroInteractions(mockConfig);

        // -----------------------------------------------------------------
        // Now test the non‑empty path.  We use a real SmallRyeConfigBuilder
        // to obtain a concrete SmallRyeConfig instance and a simple
        // ConfigClassWithPrefix implementation.  The purpose of this part
        // of the test is to ensure that the method does not fail when a
        // non‑empty set is supplied – the internal call to mapConfiguration
        // is exercised, but we do not need to assert its side‑effects here.
        // -----------------------------------------------------------------
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder()
                .withSources(new org.eclipse.microprofile.config.spi.ConfigSource() {
                    @Override
                    public java.util.Map<String, String> getProperties() {
                        return java.util.Collections.singletonMap("dummy.prop", "dummy");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return "dummy".equals(propertyName) ? "dummy" : null;
                    }

                    @Override
                    public String getName() {
                        return "dummy-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // Minimal implementation of ConfigClassWithPrefix – only the constructor
        // and the two accessor methods are required for the test.
        ConfigClassWithPrefix dummyClass = new ConfigClassWithPrefix(TestConfig.class, "test");

        Set<ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        nonEmptySet.add(dummyClass);

        // The call should complete without throwing an exception.
        try {
            ConfigMappings.registerConfigProperties(realConfig, nonEmptySet);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception for a non‑empty set: " + e);
        }
    }

    // A very small config‑mapping interface used only to create a ConfigClassWithPrefix instance.
    // The actual mapping details are irrelevant for this test – we only need a concrete class.
    @org.eclipse.microprofile.config.inject.ConfigMapping(prefix = "test")
    interface TestConfig {
        // No methods are required; the presence of the interface is sufficient.
    }
}
