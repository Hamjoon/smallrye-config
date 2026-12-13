package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.iterableWithSize;
import static org.junit.Assert.assertTrue;

public class SmallRyeConfig_getConfigSources_38_SBUTest {

    // Simple ConfigSource implementation used for testing
    static class ConfigSourceA implements ConfigSource {
        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "ConfigSourceA";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    // Another ConfigSource implementation, different type
    static class ConfigSourceB implements ConfigSource {
        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "ConfigSourceB";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig with two distinct ConfigSource implementations
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource((ConfigSource) new ConfigSourceA())
                .addConfigSource((ConfigSource) new ConfigSourceB())
                .build();

        // Query for ConfigSourceA – should return exactly one element of that type
        Iterable<ConfigSource> aSources = config.getConfigSources(ConfigSourceA.class);
        assertThat(aSources, iterableWithSize(1));
        Iterator<ConfigSource> aIter = aSources.iterator();
        assertTrue(aIter.hasNext());
        ConfigSource a = aIter.next();
        assertTrue(a instanceof ConfigSourceA);

        // Query for ConfigSourceB – should return exactly one element of that type
        Iterable<ConfigSource> bSources = config.getConfigSources(ConfigSourceB.class);
        assertThat(bSources, iterableWithSize(1));
        Iterator<ConfigSource> bIter = bSources.iterator();
        assertTrue(bIter.hasNext());
        ConfigSource b = bIter.next();
        assertTrue(b instanceof ConfigSourceB);

        // Query for the common super‑type ConfigSource – should return both sources
        Iterable<ConfigSource> allSources = config.getConfigSources(ConfigSource.class);
        assertThat(allSources, iterableWithSize(2));
        // Ensure the collection contains one of each concrete type
        boolean hasA = false, hasB = false;
        for (ConfigSource cs : allSources) {
            if (cs instanceof ConfigSourceA) {
                hasA = true;
            } else if (cs instanceof ConfigSourceB) {
                hasB = true;
            }
        }
        assertTrue("Should contain ConfigSourceA", hasA);
        assertTrue("Should contain ConfigSourceB", hasB);
    }
}
