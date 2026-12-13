package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SystemPropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_63_STest {

    @Test
    public void testSetAddDefaultSources() {
        // 1. Builder with default sources (addDefaultSources == true, the default)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder().build();

        List<ConfigSource> sourcesWithDefaults = new ArrayList<>(configWithDefaults.getConfigSources());

        // The system properties source should be present when defaults are added
        boolean hasSystemPropsDefault = sourcesWithDefaults.stream()
                .anyMatch(cs -> cs instanceof SystemPropertiesConfigSource);
        assertTrue("System properties source should be present when default sources are added", hasSystemPropsDefault);

        // 2. Builder with default sources disabled
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();

        List<ConfigSource> sourcesWithoutDefaults = new ArrayList<>(configWithoutDefaults.getConfigSources());

        // The system properties source must NOT be present when defaults are disabled
        boolean hasSystemPropsWhenDisabled = sourcesWithoutDefaults.stream()
                .anyMatch(cs -> cs instanceof SystemPropertiesConfigSource);
        assertFalse("System properties source should NOT be present when default sources are disabled", hasSystemPropsWhenDisabled);
    }
}
