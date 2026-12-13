package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_STest {

    @Test
    public void testRegisterConfigMappings() throws Exception {
        // Arrange – create a mock SmallRyeConfig
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);

        // Arrange – create a dummy config class and prefix
        class DummyConfig {
            // empty – just a placeholder type
        }
        String dummyPrefix = "dummy.prefix";

        // Arrange – create a ConfigClassWithPrefix instance (using the real constructor)
        ConfigClassWithPrefix configClassWithPrefix = new ConfigClassWithPrefix(DummyConfig.class, dummyPrefix);

        // Put it into a Set
        Set<ConfigClassWithPrefix> configSet = new HashSet<>();
        configSet.add(configClassWithPrefix);

        // Act – invoke the method under test
        ConfigMappings.registerConfigMappings(mockConfig, configSet);

        // Assert – verify that SmallRyeConfig.registerConfigMapping was called with the correct arguments
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        ArgumentCaptor<String> prefixCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockConfig).registerConfigMapping(classCaptor.capture(), prefixCaptor.capture());

        assertThat(classCaptor.getValue(), Matchers.equalTo(DummyConfig.class));
        assertThat(prefixCaptor.getValue(), Matchers.equalTo(dummyPrefix));
    }
}
