package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_1_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a ConfigSource that defines a list property using indexed notation
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "alpha");
        props.put("my.prop[1]", "beta");
        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the list of values
        List<String> values = config.getValues("my.prop", String.class);

        // Verify the result
        assertNotNull("Returned list must not be null", values);
        assertEquals("List size must match the number of indexed entries", 2, values.size());
        assertEquals("First element must be 'alpha'", "alpha", values.get(0));
        assertEquals("Second element must be 'beta'", "beta", values.get(1));
    }
}
