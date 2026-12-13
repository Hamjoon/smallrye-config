package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_7_SBDTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // 1. Prepare a simple ConfigSource that contains a map of properties.
        // -----------------------------------------------------------------
        final Map<String, String> raw = new HashMap<>();
        raw.put("my.map.one", "1");
        raw.put("my.map.two", "2");
        raw.put("my.map.three", "3");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(raw);
            }

            @Override
            public String getValue(String propertyName) {
                return raw.get(propertyName);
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
                return Collections.unmodifiableSet(raw.keySet());
            }
        };

        // ---------------------------------------------------------------
        // 2. Build a SmallRyeConfig instance that uses the above source.
        // ---------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the builder method that is available
                .build();

        // ---------------------------------------------------------------
        // 3. Retrieve the direct sub‑properties as a Map<String,Integer>.
        // ---------------------------------------------------------------
        Map<String, Integer> values = config.getValues("my.map", String.class, Integer.class);

        // ---------------------------------------------------------------
        // 4. Verify the map content.
        // ---------------------------------------------------------------
        assertNotNull("Returned map must not be null", values);
        assertEquals("Map should contain three entries", 3, values.size());
        assertEquals(Integer.valueOf(1), values.get("one"));
        assertEquals(Integer.valueOf(2), values.get("two"));
        assertEquals(Integer.valueOf(3), values.get("three"));

        // ---------------------------------------------------------------
        // 5. Verify that a missing prefix results in NoSuchElementException.
        // ---------------------------------------------------------------
        try {
            config.getValues("non.existing", String.class, String.class);
            fail("Expected NoSuchElementException for a non‑existent prefix");
        } catch (NoSuchElementException expected) {
            // expected – test passes
        }

        // ---------------------------------------------------------------
        // 6. Verify that an illegal conversion (e.g., value not convertible to Integer)
        //    throws IllegalArgumentException.
        // ---------------------------------------------------------------
        // Add a bad entry *before* building a new config instance.
        raw.put("my.map.bad", "not-an-int");
        SmallRyeConfig configWithBadValue = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        try {
            configWithBadValue.getValues("my.map", String.class, Integer.class);
            fail("Expected IllegalArgumentException for an unconvertible value");
        } catch (IllegalArgumentException expected) {
            // expected – test passes
        }
    }
}
