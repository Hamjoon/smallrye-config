package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getOptionalValues_23_SBTest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple config source with a comma‑separated list
        Map<String, String> props = Map.of(
                "my.list", "a,b,c"
        );
        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the current API to add a source
                .build();

        // 1. Property present – expect an Optional containing a List of Strings
        IntFunction<ArrayList<String>> listFactory = size -> new ArrayList<>(size);
        Optional<ArrayList<String>> optList = config.getOptionalValues("my.list", String.class, listFactory);
        assertTrue("Optional should be present for existing property", optList.isPresent());
        ArrayList<String> list = optList.get();
        assertThat(list, contains("a", "b", "c"));
        assertEquals(3, list.size());

        // 2. Property absent – expect an empty Optional
        IntFunction<HashSet<Integer>> setFactory = size -> new HashSet<>(size);
        Optional<HashSet<Integer>> optSet = config.getOptionalValues("missing.property", Integer.class, setFactory);
        assertFalse("Optional should be empty for missing property", optSet.isPresent());
    }
}
