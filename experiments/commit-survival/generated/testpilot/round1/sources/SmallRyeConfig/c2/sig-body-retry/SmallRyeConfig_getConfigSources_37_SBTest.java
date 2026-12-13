package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigSources_37_SBTest {

    // Simple ConfigSource implementation
    static class MyConfigSource implements ConfigSource {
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
            return "my-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            // No properties are defined for this test source
            return Collections.emptySet();
        }
    }

    // Subclass of MyConfigSource to test assignability
    static class MySubConfigSource extends MyConfigSource {
        @Override
        public String getName() {
            return "my-sub-config-source";
        }
    }

    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig with two sources: one of type MyConfigSource and one of its subclass
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MyConfigSource(), new MySubConfigSource())
                .build();

        // Query for MyConfigSource – should return both sources because the subclass is assignable
        Iterable<ConfigSource> allOfBase = config.getConfigSources(MyConfigSource.class);
        List<ConfigSource> baseList = toList(allOfBase);
        assertEquals("Expected both config sources for base type", 2, baseList.size());
        assertTrue("First element should be instance of MyConfigSource",
                baseList.get(0) instanceof MyConfigSource);
        assertTrue("Second element should be instance of MySubConfigSource",
                baseList.get(1) instanceof MySubConfigSource);

        // Query for MySubConfigSource – should return only the subclass instance
        Iterable<ConfigSource> onlySub = config.getConfigSources(MySubConfigSource.class);
        List<ConfigSource> subList = toList(onlySub);
        assertEquals("Expected only the subclass config source", 1, subList.size());
        assertTrue("Returned element should be instance of MySubConfigSource",
                subList.get(0) instanceof MySubConfigSource);
    }

    // Helper to materialise an Iterable into a List
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        for (T item : iterable) {
            list.add(item);
        }
        return list;
    }
}
