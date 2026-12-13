package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(java.util.Collection)}.
 */
public class SmallRyeConfigBuilder_withSources_19_SBTest {

    @Test
    public void testWithSources() {
        // Create two mock ConfigSource instances
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Mockito.when(source1.getName()).thenReturn("mock-source-1");
        Mockito.when(source2.getName()).thenReturn("mock-source-2");

        // Build the configuration using the builder and add the sources via withSources(...)
        List<ConfigSource> mockSources = Arrays.asList(source1, source2);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(mockSources);
        SmallRyeConfig config = builder.build();

        // Collect the names of the config sources that the resulting config sees
        List<String> configSourceNames = new ArrayList<>();
        for (ConfigSource cs : config.getConfigSources()) {
            configSourceNames.add(cs.getName());
        }

        // Verify that both mock sources are present in the final configuration
        assertTrue("Config should contain source1", configSourceNames.contains("mock-source-1"));
        assertTrue("Config should contain source2", configSourceNames.contains("mock-source-2"));
    }
}
