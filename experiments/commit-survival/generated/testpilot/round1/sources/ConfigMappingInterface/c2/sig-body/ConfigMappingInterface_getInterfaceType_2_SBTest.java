package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class ConfigMappingInterface_getInterfaceType_2_SBTest {

    @Test
    public void testGetInterfaceType() {
        // A simple dummy config mapping interface
        interface DummyConfig {
            String value();
        }

        // Mock the Config dependency – we only need it to construct the object
        Config mockConfig = Mockito.mock(Config.class);

        // Create the ConfigMappingInterface instance under test
        ConfigMappingInterface cmi = new ConfigMappingInterface(
                DummyConfig.class,
                mockConfig,
                ConfigMapping.NamingStrategy.KEBAB_CASE);

        // Verify that getInterfaceType returns the exact interface class we supplied
        Class<?> result = cmi.getInterfaceType();
        assertThat(result, is(DummyConfig.class));
    }
}
