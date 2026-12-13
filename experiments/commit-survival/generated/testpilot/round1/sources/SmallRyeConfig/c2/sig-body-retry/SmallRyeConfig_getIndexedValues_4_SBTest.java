package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;   // added import
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getIndexedValues_4_SBTest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a map‑based ConfigSource with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop.0", "foo");
        props.put("my.prop.1", "bar");

        // Minimal ConfigSource implementation backed by the map
        ConfigSource indexedSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "indexed-test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(indexedSource)
                .build();

        // ---- Successful retrieval -------------------------------------------------
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        List<String> values = config.getIndexedValues("my.prop", Converters.STRING_CONVERTER, factory);

        assertEquals("Expected two indexed values", 2, values.size());
        assertEquals("First value should be 'foo'", "foo", values.get(0));
        assertEquals("Second value should be 'bar'", "bar", values.get(1));

        // ---- Missing indexed properties should raise NoSuchElementException ---------
        try {
            config.getIndexedValues("missing.prop", Converters.STRING_CONVERTER, factory);
            fail("Expected NoSuchElementException for a non‑existent indexed property");
        } catch (NoSuchElementException expected) {
            // expected exception – test passes
            assertTrue(expected.getMessage().contains("missing.prop"));
        }
    }
}
