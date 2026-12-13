package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getValues_1_SBTest {

    @Test
    public void testGetValues() {
        // -----------------------------------------------------------------
        // Prepare a simple ConfigSource that returns a map of properties.
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "one,two,three");
        props.put("my.numbers", "10,20,30");
        // a property that does not exist is deliberately omitted

        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // -----------------------------------------------------------------
        // Build the SmallRyeConfig instance using the custom source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // -----------------------------------------------------------------
        // 1) Verify that a comma‑separated String property is split into a List<String>.
        // -----------------------------------------------------------------
        List<String> stringValues = config.getValues("my.list", String.class);
        assertThat(stringValues, contains("one", "two", "three"));
        assertThat(stringValues, hasSize(3));

        // -----------------------------------------------------------------
        // 2) Verify that the same mechanism works with a conversion to Integer.
        // -----------------------------------------------------------------
        List<Integer> intValues = config.getValues("my.numbers", Integer.class);
        assertThat(intValues, contains(10, 20, 30));
        assertThat(intValues, everyItem(instanceOf(Integer.class)));

        // -----------------------------------------------------------------
        // 3) Verify that requesting a non‑existent property yields an empty list.
        // -----------------------------------------------------------------
        List<String> missing = config.getValues("does.not.exist", String.class);
        assertThat(missing, is(empty()));
    }
}
