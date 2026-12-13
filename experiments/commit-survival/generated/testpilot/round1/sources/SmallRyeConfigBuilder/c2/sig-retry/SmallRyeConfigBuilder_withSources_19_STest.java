package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSources_19_STest {

    @Test
    public void testWithSources() {
        // Create first config source
        Map<String, String> props1 = new HashMap<>();
        props1.put("prop1", "value1");
        ConfigSource source1 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props1);
            }

            @Override
            public String getValue(String propertyName) {
                return props1.get(propertyName);
            }

            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props1.keySet());
            }
        };

        // Create second config source
        Map<String, String> props2 = new HashMap<>();
        props2.put("prop2", "value2");
        ConfigSource source2 = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props2);
            }

            @Override
            public String getValue(String propertyName) {
                return props2.get(propertyName);
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props2.keySet());
            }
        };

        // Add the sources to a collection
        List<ConfigSource> sources = new ArrayList<>();
        sources.add(source1);
        sources.add(source2);

        // Verify fluent return
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertSame("withSources should return the same builder instance", builder, builder.withSources(sources));

        // Build the configuration
        SmallRyeConfig config = builder.withSources(sources).build();

        // Verify that properties from both sources are available
        assertEquals("value1", config.getValue("prop1", String.class));
        assertEquals("value2", config.getValue("prop2", String.class));

        // Verify that the higher‑ordinal source overrides lower‑ordinal when keys clash
        // Add a conflicting property to source1
        props1.put("common", "low");
        props2.put("common", "high");
        // Re‑build configuration with the same sources (they are mutable in this test)
        SmallRyeConfig configWithConflict = new SmallRyeConfigBuilder().withSources(sources).build();
        assertEquals("high", configWithConflict.getValue("common", String.class));
    }
}
