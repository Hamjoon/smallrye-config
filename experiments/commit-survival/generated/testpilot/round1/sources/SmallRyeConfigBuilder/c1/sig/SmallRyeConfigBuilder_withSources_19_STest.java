package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class SmallRyeConfigBuilder_withSources_19_STest {

    @Test
    public void testWithSources() {
        // Create two mock ConfigSource instances
        ConfigSource source1 = Mockito.mock(ConfigSource.class);
        Mockito.when(source1.getName()).thenReturn("source1");
        Mockito.when(source1.getOrdinal()).thenReturn(100);
        Mockito.when(source1.getProperties()).thenReturn(
                Collections.singletonMap("key1", "value1"));

        ConfigSource source2 = Mockito.mock(ConfigSource.class);
        Mockito.when(source2.getName()).thenReturn("source2");
        Mockito.when(source2.getOrdinal()).thenReturn(200);
        Mockito.when(source2.getProperties()).thenReturn(
                Collections.singletonMap("key2", "value2"));

        // Build the configuration using withSources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returnedBuilder = builder.withSources(Arrays.asList(source1, source2));

        // Verify fluent API (the same builder instance is returned)
        assertSame(builder, returnedBuilder);

        // Build the config and retrieve the effective config sources
        SmallRyeConfig config = builder.build();
        Iterable<ConfigSource> iterable = config.getConfigSources();

        // Collect the config sources into a list for easier assertion
        List<ConfigSource> actualSources = new ArrayList<>();
        iterable.forEach(actualSources::add);

        // The config should contain exactly the two sources we supplied (order is not guaranteed)
        assertThat(actualSources, containsInAnyOrder(source1, source2));
    }
}
