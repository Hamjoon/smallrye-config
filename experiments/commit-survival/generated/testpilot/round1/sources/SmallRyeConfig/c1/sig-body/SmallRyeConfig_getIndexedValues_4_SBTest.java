package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedValues_4_SBTest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a simple ConfigSource with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.list.0", "10");
        props.put("my.list.1", "20");
        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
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

        // Build the SmallRyeConfig instance using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSources(testSource)
                .build();

        // ---- Successful retrieval of indexed values ----
        IntFunction<ArrayList<Integer>> arrayListFactory = ArrayList::new;
        List<Integer> result = config.getIndexedValues("my.list", Converters::toInt, arrayListFactory);

        // Verify the collection size and order
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(10), result.get(0));
        assertEquals(Integer.valueOf(20), result.get(1));

        // ---- Verify that a missing indexed property triggers the expected exception ----
        try {
            config.getIndexedValues("missing.list", Converters::toInt, arrayListFactory);
            fail("Expected NoSuchElementException to be thrown for a non‑existent indexed property");
        } catch (NoSuchElementException e) {
            // The message should contain the property name we asked for
            assertTrue(e.getMessage().contains("missing.list"));
        }
    }
}
