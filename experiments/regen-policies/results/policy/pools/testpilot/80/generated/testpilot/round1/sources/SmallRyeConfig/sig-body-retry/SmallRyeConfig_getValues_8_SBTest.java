package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_SBTest {

    @Test
    public void testGetValues() {
        // ----- set up a config source with map‑style keys -----
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                // map with String keys → Integer values
                props.put("my.map.one", "1");
                props.put("my.map.two", "2");
                // map with Integer keys → String values
                props.put("other.map.10", "ten");
                props.put("other.map.20", "twenty");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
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

        // ----- build the SmallRyeConfig instance -----
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // ----- test String → Integer map -----
        Map<String, Integer> stringKeyMap = config.getValues("my.map", String.class, Integer.class);
        assertEquals("Map size should be 2", 2, stringKeyMap.size());
        assertEquals(Integer.valueOf(1), stringKeyMap.get("one"));
        assertEquals(Integer.valueOf(2), stringKeyMap.get("two"));

        // ----- test Integer → String map -----
        Map<Integer, String> intKeyMap = config.getValues("other.map", Integer.class, String.class);
        assertEquals("Map size should be 2", 2, intKeyMap.size());
        assertEquals("ten", intKeyMap.get(10));
        assertEquals("twenty", intKeyMap.get(20));

        // ----- test non‑existent prefix returns an empty map -----
        Map<String, String> emptyMap = config.getValues("missing.prefix", String.class, String.class);
        assertTrue("Map for missing prefix must be empty", emptyMap.isEmpty());
    }
}
