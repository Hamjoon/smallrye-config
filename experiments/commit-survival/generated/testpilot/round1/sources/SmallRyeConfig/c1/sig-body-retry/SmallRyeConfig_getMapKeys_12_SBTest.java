package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getMapKeys(String)}.
 */
public class SmallRyeConfig_getMapKeys_12_SBTest {

    @Test
    public void testGetMapKeys() {
        // Prepare a simple in‑memory config source
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop.one", "1");
        props.put("my.prop.two", "2");
        props.put("my.prop.nested.key", "4");
        props.put("my.other", "3");
        // a short name that must be ignored because its length is not > prefix.length()+1
        props.put("a", "ignore");

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return props;
                    }

                    @Override
                    public String getValue(String name) {
                        return props.get(name);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // ---- Test with a non‑empty prefix ------------------------------------
        Map<String, String> expected = new HashMap<>();
        expected.put("one", "my.prop.one");
        expected.put("two", "my.prop.two");
        expected.put("nested.key", "my.prop.nested.key");

        Map<String, String> result = config.getMapKeys("my.prop");
        assertEquals("Map returned for prefix 'my.prop' does not match expected", expected, result);

        // ---- Test with an empty prefix (should return all property names) ----
        Map<String, String> allKeys = config.getMapKeys("");
        // Only properties whose name length > 1 are returned (see implementation)
        assertEquals("Unexpected number of entries for empty prefix", 4, allKeys.size());

        Set<String> expectedFullNames = Set.of(
                "my.prop.one",
                "my.prop.two",
                "my.prop.nested.key",
                "my.other"
        );
        assertTrue("All full property names should be present as keys",
                allKeys.keySet().containsAll(expectedFullNames));
        // each key should map to itself
        for (String fullName : expectedFullNames) {
            assertEquals("Value for key '" + fullName + "' should be the full property name",
                    fullName, allKeys.get(fullName));
        }
    }
}
