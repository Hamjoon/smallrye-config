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
        Map<String, String> env = new HashMap<>();
        env.put("FOO_BAR", "value1");
        env.put("BAZ", "value2");
        env.put("QUX_QUUX_QUUZ", "value3");

        // Create the EnvConfigSource with the test map.
        EnvConfigSource source = new EnvConfigSource(env);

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
