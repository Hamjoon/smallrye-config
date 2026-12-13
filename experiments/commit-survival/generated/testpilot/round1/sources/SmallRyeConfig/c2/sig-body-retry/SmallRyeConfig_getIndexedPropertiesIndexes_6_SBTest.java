package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedPropertiesIndexes_6_SBTest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a map with a mixture of valid and invalid indexed property names
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0].value", "a");
        props.put("my.prop[1].value", "b");
        props.put("my.prop[2].value", "c");
        props.put("my.prop[foo].value", "d");   // non‑numeric index → ignored
        props.put("my.prop[3]", "e");           // valid index without trailing dot
        props.put("my.prop[4].", "f");          // ends with '.' → ignored
        props.put("other.prop[0].value", "x"); // different prefix → ignored

        // Minimal ConfigSource implementation backed by the map above
        ConfigSource source = new ConfigSource() {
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

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Invoke the method under test
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");

        // Verify that only the numeric, well‑formed indexes are returned and sorted
        assertEquals("Expected four valid indexes", 4, indexes.size());
        assertEquals(Integer.valueOf(0), indexes.get(0));
        assertEquals(Integer.valueOf(1), indexes.get(1));
        assertEquals(Integer.valueOf(2), indexes.get(2));
        assertEquals(Integer.valueOf(3), indexes.get(3));
    }
}
