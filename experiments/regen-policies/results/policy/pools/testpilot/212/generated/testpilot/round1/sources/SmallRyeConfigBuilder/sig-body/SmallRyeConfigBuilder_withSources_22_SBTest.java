package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSources(java.util.Collection)}.
 */
public class SmallRyeConfigBuilder_withSources_22_SBTest {

    @Test
    public void testWithSources() {
        // Create two mock ConfigSource instances
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        Mockito.when(source1.getName()).thenReturn("source1");
        Mockito.when(source1.getOrdinal()).thenReturn(100);
        Mockito.when(source1.getValue(Mockito.anyString())).thenReturn(null);

        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Mockito.when(source2.getName()).thenReturn("source2");
        Mockito.when(source2.getOrdinal()).thenReturn(200);
        Mockito.when(source2.getValue(Mockito.anyString())).thenReturn(null);

        // Supply the mocks to the builder
        List<ConfigSource> supplied = Arrays.asList(source1, source2);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(supplied);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Collect the resulting ConfigSources
        List<ConfigSource> resultingSources = new ArrayList<>();
        config.getConfigSources().forEach(resultingSources::add);

        // Verify that both supplied sources are present in the final configuration
        assertThat(resultingSources, Matchers.hasItem(source1));
        assertThat(resultingSources, Matchers.hasItem(source2));
    }
}
