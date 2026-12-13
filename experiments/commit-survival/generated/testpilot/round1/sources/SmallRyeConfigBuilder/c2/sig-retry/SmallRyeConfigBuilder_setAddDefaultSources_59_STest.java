package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.stream.StreamSupport;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_59_STest {

    @Test
    public void testSetAddDefaultSources() {
        // Default behaviour – default sources are added (including System properties)
        SmallRyeConfig defaultConfig = new SmallRyeConfigBuilder().build();
        boolean hasSystemSourceDefault = StreamSupport.stream(defaultConfig.getConfigSources().spliterator(), false)
                .anyMatch(cs -> "System properties".equals(cs.getName()));
        assertTrue("System properties source should be present when addDefaultSources is true (default)", hasSystemSourceDefault);

        // Explicitly disable default sources – System properties should be absent
        SmallRyeConfig noDefaultConfig = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();
        boolean hasSystemSourceDisabled = StreamSupport.stream(noDefaultConfig.getConfigSources().spliterator(), false)
                .anyMatch(cs -> "System properties".equals(cs.getName()));
        assertFalse("System properties source should NOT be present when addDefaultSources is false", hasSystemSourceDisabled);
    }
}
