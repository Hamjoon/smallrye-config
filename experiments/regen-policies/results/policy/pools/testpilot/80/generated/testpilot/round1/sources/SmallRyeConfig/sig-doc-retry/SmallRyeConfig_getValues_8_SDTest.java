package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_8_SDTest {

    @Test
    public void testGetValues() {
        // Prepare a ConfigSource that contains a map of properties with a common prefix
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.unmodifiableMap(
                    Map.of(
                            "my.map.one", "1",
                            "my.map.two", "2",
                            "my.map.three", "3"
                    )
            );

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
                // High ordinal to make sure it wins over any default source
                return 500;
            }

            // New method required by the current ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)          // use the current builder API
                .build();

        // Retrieve the sub‑properties as a Map<String,Integer>
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);

        // Verify the map content
        assertEquals("Map size should be 3", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
        assertEquals(Integer.valueOf(3), result.get("three"));

        // Verify that requesting a non‑existent prefix throws NoSuchElementException
        try {
            config.getValues("non.existent", String.class, String.class);
            fail("Expected NoSuchElementException for missing prefix");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
