package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;               // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_37_STest {

    // Simple ConfigSource implementation used for the test
    static class MyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "my-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    // Sub‑class of MyConfigSource to verify type filtering
    static class MySpecialConfigSource extends MyConfigSource {
        @Override
        public String getName() {
            return "my-special-config-source";
        }
    }

    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig containing both a generic and a specialised ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MyConfigSource())
                .addConfigSource(new MySpecialConfigSource())
                .build();

        // 1. Retrieve all ConfigSource instances
        Iterable<ConfigSource> allSources = config.getConfigSources(ConfigSource.class);
        List<ConfigSource> allList = toList(allSources);
        assertThat("There should be exactly 2 config sources", allList, hasSize(2));
        assertThat("List should contain an instance of MyConfigSource",
                allList, hasItem(isA(MyConfigSource.class)));
        assertThat("List should contain an instance of MySpecialConfigSource",
                allList, hasItem(isA(MySpecialConfigSource.class)));

        // 2. Retrieve only the special ConfigSource type
        Iterable<ConfigSource> specialSources = config.getConfigSources(MySpecialConfigSource.class);
        List<ConfigSource> specialList = toList(specialSources);
        assertThat("There should be exactly 1 special config source", specialList, hasSize(1));
        ConfigSource only = specialList.get(0);
        assertTrue("Returned source must be an instance of MySpecialConfigSource",
                only instanceof MySpecialConfigSource);
        assertEquals("my-special-config-source", only.getName());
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
