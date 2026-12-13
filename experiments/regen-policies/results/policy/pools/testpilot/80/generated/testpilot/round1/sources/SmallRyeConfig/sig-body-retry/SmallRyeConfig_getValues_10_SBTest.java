package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_10_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Build a SmallRyeConfig instance with a simple map‑based source
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        // map entries are expressed as "my.map[<key>]" according to SmallRye's map handling
        props.put("my.map[1]", "one");
        props.put("my.map[2]", "two");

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

            // Required by the ConfigSource interface in recent MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // --------------------------------------------------------------
        // 2. Retrieve the map using getValues – keys as Integer, values as String
        // --------------------------------------------------------------
        IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
        Map<Integer, String> result = config.getValues(
                "my.map",
                Integer::valueOf,          // key converter
                s -> s,                    // value converter (identity)
                mapFactory);

        // Verify that the map contains the expected entries
        assertEquals("Map size should be 2", 2, result.size());
        assertEquals("Value for key 1", "one", result.get(1));
        assertEquals("Value for key 2", "two", result.get(2));

        // --------------------------------------------------------------
        // 3. Verify the behaviour when the map does not exist – a
        //    NoSuchElementException must be thrown with the proper message.
        // --------------------------------------------------------------
        try {
            config.getValues(
                    "non.existing.map",
                    Integer::valueOf,
                    s -> s,
                    mapFactory);
            fail("Expected NoSuchElementException for a missing map");
        } catch (NoSuchElementException e) {
            // The message is produced by ConfigMessages.msg.propertyNotFound(...)
            // It must contain the property name we asked for.
            assertTrue("Exception message should contain the missing property name",
                    e.getMessage().contains("non.existing.map"));
        }
    }
}
