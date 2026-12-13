package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.junit.Assert.assertEquals;

public class SmallRyeConfig_getPropertyNames_34_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a simple map‑backed ConfigSource
        final Map<String, String> data = new HashMap<>();
        data.put("my.prop", "1234");
        data.put("another.prop", "value");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 275;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Retrieve the property names
        Iterable<String> iterableNames = config.getPropertyNames();

        // Convert to a Set for easy assertions
        Set<String> nameSet = new HashSet<>();
        iterableNames.forEach(nameSet::add);

        // Verify that both properties are present and no extra ones exist
        assertThat(nameSet, hasItems("my.prop", "another.prop"));
        assertEquals(2, nameSet.size());
    }
}
