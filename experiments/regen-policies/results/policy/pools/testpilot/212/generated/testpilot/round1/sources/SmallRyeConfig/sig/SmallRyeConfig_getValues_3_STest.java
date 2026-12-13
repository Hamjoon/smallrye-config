package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntFunction;
import java.util.Collection;

/**
 * Tests for {@link SmallRyeConfig#getValues(String, Class, java.util.function.IntFunction)}.
 */
public class SmallRyeConfig_getValues_3_STest {

    @Test
    public void testGetValues() {
        // Create a simple ConfigSource that provides a comma‑separated value.
        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return "my.prop".equals(key) ? "a,b,c" : null;
            }

            @Override
            public java.util.Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "a,b,c");
            }
        };

        // Build the SmallRyeConfig with the test source.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Use an ArrayList factory for the collection.
        IntFunction<ArrayList<String>> factory = ArrayList::new;

        // Invoke the method under test.
        Collection<String> values = config.getValues("my.prop", String.class, factory);

        // Verify that the returned collection is an ArrayList with the expected elements.
        assertTrue("Returned collection should be an ArrayList", values instanceof ArrayList);
        assertThat("Values should be split and ordered", values, Matchers.contains("a", "b", "c"));
        assertEquals("Collection size should be 3", 3, values.size());
    }
}
