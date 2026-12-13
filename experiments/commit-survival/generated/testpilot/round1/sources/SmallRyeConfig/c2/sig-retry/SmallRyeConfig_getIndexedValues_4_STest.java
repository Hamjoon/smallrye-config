package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.Set;
import java.util.function.IntFunction;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getIndexedValues_4_STest {

    @Test
    public void testGetIndexedValues() {
        // Prepare a map‑based ConfigSource with indexed properties
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "alpha");
        props.put("my.prop[1]", "beta");
        props.put("my.prop[2]", "gamma");
        props.put("num[0]", "10");
        props.put("num[1]", "20");

        ConfigSource testSource = new ConfigSource() {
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
                // Ensure it overrides any default source
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // ---- Test String indexed values ----
        IntFunction<ArrayList<String>> stringFactory = ArrayList::new;
        Collection<String> stringValues = config.getIndexedValues("my.prop", Converters::toString, stringFactory);

        // Verify that we get exactly the three values in the correct order
        assertThat(stringValues, instanceOf(ArrayList.class));
        assertThat(stringValues, hasSize(3));
        assertThat(stringValues, contains("alpha", "beta", "gamma"));

        // ---- Test Integer indexed values ----
        IntFunction<ArrayList<Integer>> intFactory = ArrayList::new;
        Collection<Integer> intValues = config.getIndexedValues("num", Converters::toInteger, intFactory);

        // Verify integer conversion and ordering
        assertThat(intValues, instanceOf(ArrayList.class));
        assertThat(intValues, hasSize(2));
        assertThat(intValues, contains(10, 20));
    }
}
