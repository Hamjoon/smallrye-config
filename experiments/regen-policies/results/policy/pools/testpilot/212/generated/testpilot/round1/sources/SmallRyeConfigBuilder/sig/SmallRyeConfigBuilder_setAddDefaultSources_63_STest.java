package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_63_STest {

    @Test
    public void testSetAddDefaultSources() {
        // 1. Builder with default sources (addDefaultSources == true, the default)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder().build();

        List<String> sourceNamesWithDefaults = new ArrayList<>();
        for (ConfigSource cs : configWithDefaults.getConfigSources()) {
            sourceNamesWithDefaults.add(cs.getName());
        }

        // The system properties source should be present when defaults are added
        boolean hasSystemPropsDefault = sourceNamesWithDefaults.stream()
                .anyMatch(name -> name.toLowerCase().contains("system") && name.toLowerCase().contains("property"));
        assertTrue("System properties source should be present when default sources are added", hasSystemPropsDefault);

        // 2. Builder with default sources disabled
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();

        List<String> sourceNamesWithoutDefaults = new ArrayList<>();
        for (ConfigSource cs : configWithoutDefaults.getConfigSources()) {
            sourceNamesWithoutDefaults.add(cs.getName());
        }

        // The system properties source must NOT be present when defaults are disabled
        boolean hasSystemPropsWhenDisabled = sourceNamesWithoutDefaults.stream()
                .anyMatch(name -> name.toLowerCase().contains("system") && name.toLowerCase().contains("property"));
        assertFalse("System properties source should NOT be present when default sources are disabled", hasSystemPropsWhenDisabled);
    }
}
