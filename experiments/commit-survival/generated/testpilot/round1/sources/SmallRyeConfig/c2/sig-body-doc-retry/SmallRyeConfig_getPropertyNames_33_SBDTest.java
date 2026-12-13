package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getPropertyNames_33_SBDTest {

    @Test
    public void testGetPropertyNames() {
        // --------------------------------------------------------------------
        // Prepare a simple ConfigSource with a few properties
        // --------------------------------------------------------------------
        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> props = new HashMap<String, String>() {{
                put("my.prop1", "value1");
                put("my.prop2", "value2");
            }};

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                // Ensure it is considered (default ordinal is 100)
                return 200;
            }

            // Added to satisfy the ConfigSource contract in newer MP Config versions
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // --------------------------------------------------------------------
        // Build the SmallRyeConfig with the custom source only
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // add our test source
                // .addDefaultSources()    // optional – omitted to keep the test minimal
                .build();

        // --------------------------------------------------------------------
        // Invoke getPropertyNames() and collect the result into a Set
        // --------------------------------------------------------------------
        Iterable<String> namesIterable = config.getPropertyNames();
        assertThat("Iterable must not be null", namesIterable, is(notNullValue()));

        Set<String> names = StreamSupport.stream(namesIterable.spliterator(), false)
                .collect(Collectors.toSet());

        // --------------------------------------------------------------------
        // Verify that the expected property names are present
        // --------------------------------------------------------------------
        assertThat("Our keys must be present", names, hasItems("my.prop1", "my.prop2"));
    }
}
