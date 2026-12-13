package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_38_SBTest {

    // Simple concrete ConfigSource implementations used for the test
    static class MyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "my";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            // No properties are defined for this test source
            return Collections.emptySet();
        }
    }

    static class OtherConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "other";
        }

        @Override
        public int getOrdinal() {
            return 200;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            // No properties are defined for this test source
            return Collections.emptySet();
        }
    }

    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig containing two different ConfigSource implementations
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MyConfigSource())
                .addConfigSource(new OtherConfigSource())
                .build();

        // 1. Query for MyConfigSource.class – should return exactly the MyConfigSource instance
        Iterable<ConfigSource> mySources = config.getConfigSources(MyConfigSource.class);
        List<ConfigSource> myList = toList(mySources);
        assertEquals("Expected exactly one MyConfigSource", 1, myList.size());
        assertTrue("Returned source must be instance of MyConfigSource",
                myList.get(0) instanceof MyConfigSource);

        // 2. Query for the generic ConfigSource.class – should return both sources
        Iterable<ConfigSource> allSources = config.getConfigSources(ConfigSource.class);
        List<ConfigSource> allList = toList(allSources);
        assertEquals("Expected two ConfigSource instances", 2, allList.size());

        // Verify that both concrete types are present
        boolean hasMy = false, hasOther = false;
        for (ConfigSource cs : allList) {
            if (cs instanceof MyConfigSource) hasMy = true;
            if (cs instanceof OtherConfigSource) hasOther = true;
        }
        assertTrue("Result should contain MyConfigSource", hasMy);
        assertTrue("Result should contain OtherConfigSource", hasOther);
    }

    // Helper to materialise an Iterable into a List
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        for (T t : iterable) {
            list.add(t);
        }
        return list;
    }
}
