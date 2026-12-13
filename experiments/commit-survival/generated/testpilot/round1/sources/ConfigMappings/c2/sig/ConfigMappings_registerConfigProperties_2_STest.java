package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigProperties_2_STest {

    // a simple dummy config interface – the actual content is irrelevant for this test
    @io.smallrye.config.ConfigMapping(prefix = "my.prefix")
    interface DummyConfig {
        // no methods needed
    }

    @Test
    public void testRegisterConfigProperties() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock SmallRyeConfig and a set with one
        // ConfigClassWithPrefix that refers to DummyConfig.
        // ------------------------------------------------------------
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        ConfigClassWithPrefix entry = new ConfigClassWithPrefix(
                DummyConfig.class,
                "my.prefix"
        );

        Set<ConfigClassWithPrefix> configSet = new HashSet<>(Collections.singleton(entry));

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        ConfigMappings.registerConfigProperties(mockConfig, configSet);

        // ------------------------------------------------------------
        // Assert – verify that SmallRyeConfig.registerConfigProperties was
        // called exactly once with the expected prefix and class.
        // ------------------------------------------------------------
        verify(mockConfig, times(1))
                .registerConfigProperties("my.prefix", DummyConfig.class);
    }
}
