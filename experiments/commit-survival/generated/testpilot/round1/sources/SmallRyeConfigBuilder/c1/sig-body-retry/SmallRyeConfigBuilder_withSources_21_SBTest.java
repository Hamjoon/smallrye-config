package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSources_21_SBTest {

    @Test
    public void testWithSources() {
        // ----- arrange -------------------------------------------------------
        // Mock two ConfigSource objects
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);

        when(source1.getName()).thenReturn("mock-source-1");
        when(source1.getOrdinal()).thenReturn(100);
        when(source1.getProperties()).thenReturn(Collections.emptyMap());

        when(source2.getName()).thenReturn("mock-source-2");
        when(source2.getOrdinal()).thenReturn(200);
        when(source2.getProperties()).thenReturn(Collections.emptyMap());

        // Counters to verify that each factory is invoked exactly once
        AtomicInteger factory1Calls = new AtomicInteger();
        AtomicInteger factory2Calls = new AtomicInteger();

        // Create ConfigSourceFactory proxies that return the mocked sources
        ConfigSourceFactory factory1 = (ConfigSourceFactory) Proxy.newProxyInstance(
                ConfigSourceFactory.class.getClassLoader(),
                new Class[]{ConfigSourceFactory.class},
                (proxy, method, args) -> {
                    if ("getConfigSource".equals(method.getName())) {
                        factory1Calls.incrementAndGet();
                        return source1;
                    }
                    return null;
                });

        ConfigSourceFactory factory2 = (ConfigSourceFactory) Proxy.newProxyInstance(
                ConfigSourceFactory.class.getClassLoader(),
                new Class[]{ConfigSourceFactory.class},
                (proxy, method, args) -> {
                    if ("getConfigSource".equals(method.getName())) {
                        factory2Calls.incrementAndGet();
                        return source2;
                    }
                    return null;
                });

        // ----- act -----------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(factory1, factory2)
                .build();

        // ----- assert ---------------------------------------------------------
        // Collect the names of the config sources present in the built config
        List<String> sourceNames = StreamSupport.stream(config.getConfigSources().spliterator(), false)
                .map(ConfigSource::getName)
                .collect(Collectors.toList());

        // Both mocked source names must be present
        assertThat(sourceNames, containsInAnyOrder("mock-source-1", "mock-source-2"));

        // Verify that each factory was asked exactly once for a ConfigSource
        assertEquals(1, factory1Calls.get());
        assertEquals(1, factory2Calls.get());
    }
}
