package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfig#getLatestPropertyNames()}.
 */
public class SmallRyeConfig_getLatestPropertyNames_35_STest {

    @Test
    public void testGetLatestPropertyNames() {
        // Config source with lower ordinal
        ConfigSource source1 = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.prop", "value1");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        // Config source with higher ordinal that overrides "my.prop" and adds "other.prop"
        ConfigSource source2 = new ConfigSource() {
            private final Map<String, String> props = new HashMap<>();

            {
                props.put("my.prop", "value2");   // overrides source1
                props.put("other.prop", "value3");
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source1, source2)
                .build();

        // Retrieve the latest property names
        Iterable<String> latestNames = config.getLatestPropertyNames();

        // Convert to a list for easier assertion
        List<String> nameList = new ArrayList<>();
        latestNames.forEach(nameList::add);

        // Expect both property names, without duplication, regardless of order
        assertThat(nameList, Matchers.containsInAnyOrder("my.prop", "other.prop"));
    }
}
