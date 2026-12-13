package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(java.util.Collection)}.
 */
public class SmallRyeConfigBuilder_withSources_22_SBTest {

    @Test
    public void testWithSources() {
        // Create two mock ConfigSource instances
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        ConfigSource source2 = Mockito.mock(ConfigSource.class);

        // Minimal stubbing – the builder only needs name/ordinal for ordering,
        // but the test only checks presence, so simple stubs are enough.
        Mockito.when(source1.getName()).thenReturn("source1");
        Mockito.when(source2.getName()).thenReturn("source2");
        Mockito.when(source1.getOrdinal()).thenReturn(100);
        Mockito.when(source2.getOrdinal()).thenReturn(200);

        // Assemble the collection to be added
        List<ConfigSource> sources = Arrays.asList(source1, source2);

        // Build the configuration with the supplied sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(sources);
        SmallRyeConfig config = builder.build();

        // Verify that the resulting config contains both mock sources
        assertThat(config.getConfigSources(), hasItems(source1, source2));
    }
}
