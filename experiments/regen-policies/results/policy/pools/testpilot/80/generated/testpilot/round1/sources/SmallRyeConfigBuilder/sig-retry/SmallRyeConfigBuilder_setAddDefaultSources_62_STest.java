package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDefaultSources(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDefaultSources_62_STest {

    @Test
    public void testSetAddDefaultSources() {
        // -----------------------------------------------------------------
        // 1. When default sources are *added* (the default behaviour)
        // -----------------------------------------------------------------
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                // do not change the default – it should be true
                .build();

        List<String> sourceNamesWithDefaults = StreamSupport.stream(
                configWithDefaults.getConfigSources().spliterator(), false)
                .map(cs -> cs.getName())
                .collect(Collectors.toList());

        // The standard "System Properties" source should be present
        assertTrue("System Properties source should be present when addDefaultSources is true",
                sourceNamesWithDefaults.stream()
                        .anyMatch(name -> name.equalsIgnoreCase("System Properties")));

        // -----------------------------------------------------------------
        // 2. When default sources are *not* added
        // -----------------------------------------------------------------
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();

        List<String> sourceNamesWithoutDefaults = StreamSupport.stream(
                configWithoutDefaults.getConfigSources().spliterator(), false)
                .map(cs -> cs.getName())
                .collect(Collectors.toList());

        // The standard "System Properties" source must be absent
        assertFalse("System Properties source must NOT be present when addDefaultSources is false",
                sourceNamesWithoutDefaults.stream()
                        .anyMatch(name -> name.equalsIgnoreCase("System Properties")));
    }
}
