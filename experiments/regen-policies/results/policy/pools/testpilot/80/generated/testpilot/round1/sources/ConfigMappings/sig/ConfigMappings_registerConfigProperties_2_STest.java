package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigProperties_2_STest {

    /**
     * A minimal config‑mapping interface used only for the test.
     */
    public interface MyConfig extends ConfigMappingInterface {
        // No methods – the interface is only a marker for the mapping class.
    }

    @Test
    public void testRegisterConfigProperties() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock SmallRyeConfig and a single ConfigClassWithPrefix
        // ------------------------------------------------------------
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // ConfigMappings.ConfigClassWithPrefix has a public constructor
        // (Class<?>, String) in the actual SmallRye Config source.
        ConfigClassWithPrefix entry = new ConfigClassWithPrefix(MyConfig.class, "my.prefix");

        Set<ConfigClassWithPrefix> configClasses = new HashSet<>(Collections.singleton(entry));

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ConfigMappings.registerConfigProperties(config, configClasses);

        // ------------------------------------------------------------
        // Assert – verify that the underlying SmallRyeConfig received the
        // expected registration call exactly once.
        // ------------------------------------------------------------
        verify(config, times(1)).registerConfigProperties("my.prefix", MyConfig.class);
        // No other interactions should have happened.
        verifyNoMoreInteractions(config);
    }
}
