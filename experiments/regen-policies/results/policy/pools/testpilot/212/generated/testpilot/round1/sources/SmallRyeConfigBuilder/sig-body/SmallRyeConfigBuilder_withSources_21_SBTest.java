package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

public class SmallRyeConfigBuilder_withSources_21_SBTest {

    @Test
    public void testWithSources() {
        // Create two mock ConfigSource instances
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        ConfigSource source2 = Mockito.mock(ConfigSource.class);

        // Build a SmallRyeConfig with the supplied sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(source1, source2);
        SmallRyeConfig config = builder.build();

        // Collect the config sources exposed by the built config
        List<ConfigSource> collected = new ArrayList<>();
        for (ConfigSource cs : config.getConfigSources()) {
            collected.add(cs);
        }

        // Verify that both mock sources are present
        assertThat(collected, Matchers.hasItems(source1, source2));
        assertTrue(collected.contains(source1));
        assertTrue(collected.contains(source2));
    }
}
