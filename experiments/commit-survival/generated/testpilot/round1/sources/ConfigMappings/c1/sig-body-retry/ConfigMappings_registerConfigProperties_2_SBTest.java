package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_SBTest {

    /**
     * A simple placeholder class used only to satisfy the {@code ConfigClassWithPrefix}
     * constructor / stubs. It does not need any configuration annotations for this test.
     */
    private static class DummyConfig {
    }

    @Test
    public void testRegisterConfigProperties() {
        // Arrange – a mocked SmallRyeConfig (no behaviour required)
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // 1️⃣ Empty set – the method should simply return without throwing
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();
        try {
            ConfigMappings.registerConfigProperties(config, emptySet);
        } catch (Exception e) {
            fail("registerConfigProperties threw an exception for an empty set: " + e);
        }

        // 2️⃣ Non‑empty set – the method should still complete without throwing.
        // We cannot use a plain mock for ConfigClassWithPrefix because the implementation
        // of {@code registerConfigProperties} accesses methods that must return non‑null
        // values (e.g. {@code getPath()} and {@code getConfigClass()}). Therefore we
        // create a mock and stub the required methods.
        ConfigMappings.ConfigClassWithPrefix dummy = Mockito.mock(ConfigMappings.ConfigClassWithPrefix.class);
        Mockito.when(dummy.getPath()).thenReturn("dummy");                     // non‑null path
        Mockito.when(dummy.getConfigClass()).thenReturn(DummyConfig.class);   // a valid class
        // Some implementations also call {@code getPrefix()}, so we stub it as well.
        Mockito.when(dummy.getPrefix()).thenReturn("dummy");

        Set<ConfigMappings.ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        nonEmptySet.add(dummy);

        try {
            ConfigMappings.registerConfigProperties(config, nonEmptySet);
        } catch (Exception e) {
            fail("registerConfigProperties threw an exception for a non‑empty set: " + e);
        }

        // Verify that the config mock was not interacted with – the method only
        // delegates to internal static helpers and does not call any instance
        // methods on SmallRyeConfig.
        Mockito.verifyNoInteractions(config);
    }
}
