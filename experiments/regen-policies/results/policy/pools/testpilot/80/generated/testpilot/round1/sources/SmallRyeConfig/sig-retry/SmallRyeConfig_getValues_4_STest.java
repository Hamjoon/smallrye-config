package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, io.smallrye.config.Converter, java.util.function.IntFunction)}.
 */
public class SmallRyeConfig_getValues_4_STest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with a comma‑separated property.
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "a,b,c");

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
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig using the test source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Use the String converter and an ArrayList factory.
        Collection<String> values = config.getValues(
                "my.list",
                Converters.toString(),
                ArrayList::new);

        // Verify that the values are split and converted correctly.
        assertThat(values, Matchers.contains("a", "b", "c"));
        assertEquals(3, values.size());

        // Verify that a missing property yields an empty collection.
        Collection<String> missing = config.getValues(
                "does.not.exist",
                Converters.toString(),
                ArrayList::new);
        assertTrue(missing.isEmpty());
    }
}
