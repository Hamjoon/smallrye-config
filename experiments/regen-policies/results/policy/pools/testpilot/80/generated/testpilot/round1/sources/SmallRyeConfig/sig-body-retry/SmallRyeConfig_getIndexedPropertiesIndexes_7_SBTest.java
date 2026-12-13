package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SmallRyeConfig_getIndexedPropertiesIndexes_7_SBTest {

    @Test
    public void testGetIndexedPropertiesIndexes() {
        // Prepare a set of properties that include indexed, non‑indexed and malformed entries
        final Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "zero");
        props.put("my.prop[1]", "one");
        props.put("my.prop[2]", "two");
        props.put("my.prop[10]", "ten");
        // non‑numeric index – should be ignored
        props.put("my.prop[abc]", "ignored");
        // indexed property that has a suffix after the closing bracket – should be included
        props.put("my.prop[3].something", "three");
        // plain (non‑indexed) property – should be ignored
        props.put("my.prop", "base");

        // Build a SmallRyeConfig instance with the above map as a config source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new ConfigSource() {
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

        // Invoke the method under test
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");

        // Verify that only the valid numeric indexes are returned, sorted ascending
        assertEquals(Arrays.asList(0, 1, 2, 3, 10), indexes);
    }
}
