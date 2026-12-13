package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigMappingClass_getConfigurationClass_1_STest {

    @ConfigMapping(prefix = "test")
    interface TestConfig {
        // No methods required for this test
    }

    static class TestConfigImpl implements TestConfig {
        // Empty implementation
    }

    @Test
    public void testGetConfigurationClass() {
        // Passing the @ConfigMapping interface should return the interface itself
        ConfigMappingClass cfgFromInterface = ConfigMappingClass.getConfigurationClass(TestConfig.class);
        Class<?> fromInterface = cfgFromInterface.getConfigurationClass();
        assertThat("Configuration class for the interface should be the interface itself",
                fromInterface, Matchers.is(TestConfig.class));

        // Passing an implementation class should resolve to the @ConfigMapping interface
        ConfigMappingClass cfgFromImpl = ConfigMappingClass.getConfigurationClass(TestConfigImpl.class);
        Class<?> fromImpl = cfgFromImpl.getConfigurationClass();
        assertThat("Configuration class for the implementation should resolve to the @ConfigMapping interface",
                fromImpl, Matchers.is(TestConfig.class));
    }
}
