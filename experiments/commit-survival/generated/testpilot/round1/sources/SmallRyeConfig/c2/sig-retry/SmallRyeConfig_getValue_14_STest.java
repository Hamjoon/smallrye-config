package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Class)}.
 */
public class SmallRyeConfig_getValue_14_STest {

    @Test
    public void testGetValue() {
        // Prepare a simple ConfigSource with a few properties
        Map<String, String> props = Map.of(
                "my.int", "42",
                "my.bool", "true",
                "my.list", "a,b,c"
        );

        ConfigSource testSource = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // High enough to win over default sources
                return 500;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build the SmallRyeConfig using the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Integer conversion
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Boolean conversion
        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertEquals(Boolean.TRUE, boolValue);

        // List<String> conversion (comma‑separated values)
        List<String> listValue = config.getValue("my.list", List.class);
        assertThat(listValue, Matchers.contains("a", "b", "c"));

        // Missing property should result in NoSuchElementException
        try {
            config.getValue("non.existent", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
