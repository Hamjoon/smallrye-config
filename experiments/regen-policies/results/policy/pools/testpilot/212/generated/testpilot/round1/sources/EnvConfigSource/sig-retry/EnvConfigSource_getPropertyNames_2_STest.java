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
        // Prepare a fake environment map. The EnvConfigSource constructor that accepts a Map
        // and an ordinal is used by the library for testing purposes.
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_VAR", "value1");
        fakeEnv.put("ANOTHER_VAR", "value2");
        fakeEnv.put("SOME_OTHER_VAR", "value3");

        // Create the source with the fake environment and an arbitrary ordinal (e.g., 300).
        EnvConfigSource source = new EnvConfigSource(fakeEnv, 300);

        // Retrieve the property names.
        Set<String> propertyNames = source.getPropertyNames();

        // The EnvConfigSource converts environment variable names to lower‑case and
        // replaces '_' with '.' (e.g., MY_VAR → my.var).
        assertThat(propertyNames,
                Matchers.containsInAnyOrder(
                        "my.var",
                        "another.var",
                        "some.other.var"
                ));

        // Ensure no extra entries are present.
        assertEquals(3, propertyNames.size());
    }
}
