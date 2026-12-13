package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_22_STest {

    @Test
    public void testGetOptionalValues() {
        // Prepare a simple ConfigSource that contains a comma‑separated list
        Map<String, String> props = Collections.singletonMap("my.list", "10,20,30");
        ConfigSource source = new ConfigSource() {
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
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1️⃣  The property exists – we expect an Optional containing a collection of Integers
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        Optional<ArrayList<Integer>> optValues = config.getOptionalValues("my.list", Integer.class, factory);
        assertTrue("Optional should be present when the property exists", optValues.isPresent());

        ArrayList<Integer> values = optValues.get();
        assertEquals("Collection should contain three elements", 3, values.size());
        assertEquals(Integer.valueOf(10), values.get(0));
        assertEquals(Integer.valueOf(20), values.get(1));
        assertEquals(Integer.valueOf(30), values.get(2));

        // 2️⃣  The property does NOT exist – we expect an empty Optional
        Optional<ArrayList<Integer>> missing = config.getOptionalValues("missing.list", Integer.class, factory);
        assertFalse("Optional should be empty when the property is missing", missing.isPresent());
    }
}
