package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getValues_1_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource containing a comma‑separated list
        Map<String, String> data = new HashMap<>();
        data.put("my.list", "1, 2,3"); // note the spaces to test trimming

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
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

        // Build the configuration using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the values as a List<Integer>
        List<Integer> intValues = config.getValues("my.list", Integer.class);
        assertEquals("Expected three integer values", 3, intValues.size());
        assertThat("Values should be parsed and trimmed correctly", intValues, Matchers.contains(1, 2, 3));

        // Retrieve a missing property – should yield an empty list, not null
        List<String> missing = config.getValues("non.existent", String.class);
        assertNotNull("Result for a missing property must not be null", missing);
        assertTrue("Result for a missing property must be empty", missing.isEmpty());
    }
}
