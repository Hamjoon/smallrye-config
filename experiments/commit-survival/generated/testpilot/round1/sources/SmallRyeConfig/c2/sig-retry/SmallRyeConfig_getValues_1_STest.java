package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.NoSuchElementException;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_getValues_1_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a comma‑separated list value
        final Map<String, String> props = new HashMap<>();
        props.put("my.list", "1,2,3");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }
        };

        // Build the SmallRyeConfig using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the list of Integer values
        List<Integer> intValues = config.getValues("my.list", Integer.class);
        assertNotNull(intValues);
        assertEquals(3, intValues.size());
        assertThat(intValues, Matchers.contains(1, 2, 3));

        // Verify that requesting a non‑existent property throws NoSuchElementException
        try {
            config.getValues("missing.property", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }
    }
}
