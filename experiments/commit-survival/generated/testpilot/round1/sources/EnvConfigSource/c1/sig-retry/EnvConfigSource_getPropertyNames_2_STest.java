package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a synthetic environment map.
        final Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "value1");
        env.put("BAZ", "value2");
        env.put("QUX_QUUX_QUUZ", "value3");

        /*
         * EnvConfigSource does not expose a constructor that directly accepts a map.
         * It only has a constructor that takes an ordinal (int). To inject our synthetic
         * environment we create an anonymous subclass that overrides {@code getProperties()}
         * to return the map we prepared.
         */
        EnvConfigSource source = new EnvConfigSource(100) {
            @Override
            public Map<String, String> getProperties() {
                return env;
            }
        };

        // Invoke the method under test.
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the names are correctly transformed:
        //   - Upper‑case letters become lower‑case.
        //   - Underscores become dots.
        assertThat(propertyNames,
                Matchers.containsInAnyOrder(
                        "foo.bar",
                        "baz",
                        "qux.quux.quuz"
                ));

        // The set should contain exactly three entries.
        assertEquals(3, propertyNames.size());
    }
}
