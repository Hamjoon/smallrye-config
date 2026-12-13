package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.MapConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_37_SBUTest {

    /**
     * Verifies that {@code getConfigSources(Class)} returns only the config sources that are
     * assignable to the supplied type and that the method respects inheritance.
     */
    @Test
    public void testGetConfigSources() {
        // two distinct config sources – one of a custom subclass, one of the base class
        Map<String, String> map1 = Collections.singletonMap("key1", "value1");
        Map<String, String> map2 = Collections.singletonMap("key2", "value2");

        MyMapConfigSource mySource = new MyMapConfigSource(map1);
        MapConfigSource otherSource = new MapConfigSource(map2, 100);

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mySource, otherSource)
                .build();

        // 1. Query for the custom subclass – should return exactly that instance
        List<ConfigSource> subclassResult = new ArrayList<>();
        config.getConfigSources(MyMapConfigSource.class).forEach(subclassResult::add);
        assertEquals("Expected exactly one config source of the subclass type", 1, subclassResult.size());
        assertSame("The returned config source should be the custom instance", mySource, subclassResult.get(0));

        // 2. Query for the base class – should return both the base instance and the subclass instance
        List<ConfigSource> baseResult = new ArrayList<>();
        config.getConfigSources(MapConfigSource.class).forEach(baseResult::add);
        assertThat("Both config sources should be returned for the base type",
                baseResult, containsInAnyOrder(mySource, otherSource));
    }

    /**
     * Simple custom config source that extends {@link MapConfigSource}
     * to allow testing of assignability.
     */
    static class MyMapConfigSource extends MapConfigSource {
        MyMapConfigSource(Map<String, String> properties) {
            super(properties, 100);
        }
    }
}
