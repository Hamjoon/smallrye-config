package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getMapKeys_13_SBTest {

    @Test
    public void testGetMapKeys() {
        // Prepare a simple ConfigSource with a known set of properties
        final Map<String, String> props = new HashMap<>();
        props.put("a.b.c", "1");
        props.put("a.b.d", "2");
        props.put("a.x", "3");
        props.put("b.c", "4");
        props.put("c", "5");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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
        };

        // Build the SmallRyeConfig instance using only our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // 1. Empty prefix – should return all keys (except the single‑character key "c")
        Map<String, String> emptyResult = config.getMapKeys("");
        Map<String, String> expectedEmpty = new HashMap<>();
        expectedEmpty.put("a.b.c", "a.b.c");
        expectedEmpty.put("a.b.d", "a.b.d");
        expectedEmpty.put("a.x", "a.x");
        expectedEmpty.put("b.c", "b.c");
        // "c" is length 1, which does not satisfy length > name.length()+1 (i.e., >1)
        assertEquals(expectedEmpty, emptyResult);

        // 2. Prefix "a" – should return keys under "a."
        Map<String, String> aResult = config.getMapKeys("a");
        Map<String, String> expectedA = new HashMap<>();
        expectedA.put("b.c", "a.b.c");
        expectedA.put("b.d", "a.b.d");
        expectedA.put("x", "a.x");
        assertEquals(expectedA, aResult);

        // 3. Prefix "a.b" – should return the leaf keys under "a.b."
        Map<String, String> abResult = config.getMapKeys("a.b");
        Map<String, String> expectedAB = new HashMap<>();
        expectedAB.put("c", "a.b.c");
        expectedAB.put("d", "a.b.d");
        assertEquals(expectedAB, abResult);

        // 4. Prefix that does not exist – should return an empty map
        Map<String, String> missingResult = config.getMapKeys("non.existent");
        assertTrue(missingResult.isEmpty());
    }
}
