package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getConfigSources_37_SBUTest {

    // Simple ConfigSource implementation that returns a fixed map
    static class MyConfigSourceA implements ConfigSource {
        private final Map<String, String> props = Collections.singletonMap("a.key", "a.value");

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String key) {
            return props.get(key);
        }

        @Override
        public String getName() {
            return "MyConfigSourceA";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        // New method required by the ConfigSource interface in recent MP Config versions
        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }
    }

    // Another ConfigSource implementation
    static class MyConfigSourceB implements ConfigSource {
        private final Map<String, String> props = Collections.singletonMap("b.key", "b.value");

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String key) {
            return props.get(key);
        }

        @Override
        public String getName() {
            return "MyConfigSourceB";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        // New method required by the ConfigSource interface in recent MP Config versions
        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Arrange: create two distinct config sources and build a SmallRyeConfig with them
        MyConfigSourceA sourceA = new MyConfigSourceA();
        MyConfigSourceB sourceB = new MyConfigSourceB();

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(sourceA)
                .addConfigSource(sourceB)
                .build();

        // Act & Assert: request config sources of type MyConfigSourceA
        Iterable<ConfigSource> aSources = config.getConfigSources(MyConfigSourceA.class);
        assertNotNull(aSources);
        // Convert to a collection for easier assertions
        java.util.List<ConfigSource> aList = toList(aSources);
        assertThat("Exactly one MyConfigSourceA should be returned", aList, hasSize(1));
        assertThat(aList, contains(sourceA));

        // Act & Assert: request config sources of type MyConfigSourceB
        Iterable<ConfigSource> bSources = config.getConfigSources(MyConfigSourceB.class);
        java.util.List<ConfigSource> bList = toList(bSources);
        assertThat(bList, hasSize(1));
        assertThat(bList, contains(sourceB));

        // Act & Assert: request config sources of a super‑type (Object) – should return both
        Iterable<ConfigSource> allSources = config.getConfigSources(Object.class);
        java.util.List<ConfigSource> allList = toList(allSources);
        assertThat(allList, containsInAnyOrder(sourceA, sourceB));
    }

    // Helper to materialise an Iterable into a List
    private static java.util.List<ConfigSource> toList(Iterable<ConfigSource> iterable) {
        java.util.List<ConfigSource> list = new java.util.ArrayList<>();
        for (ConfigSource cs : iterable) {
            list.add(cs);
        }
        return list;
    }
}
