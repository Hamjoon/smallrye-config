package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class SmallRyeConfig_getValues_4_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource with both a single value and indexed values
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "42");               // single value
        props.put("my.list[0]", "1");             // indexed values
        props.put("my.list[1]", "2");

        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance using the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Converter for Integer values
        var intConverter = Converters.newConverter(Integer.class);

        // Collection factory – we use an ArrayList for the result
        IntFunction<ArrayList<Integer>> factory = ArrayList::new;

        // 1. Test the path where the property exists as a single value
        Collection<Integer> single = config.getValues("my.prop", intConverter, factory);
        assertThat(single, contains(42));

        // 2. Test the fallback path where the property is indexed (my.list[0], my.list[1], …)
        Collection<Integer> indexed = config.getValues("my.list", intConverter, factory);
        assertThat(indexed, contains(1, 2));
    }
}
