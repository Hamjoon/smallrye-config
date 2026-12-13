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
 * Tests {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_KEY", "testValue");
        fakeEnv.put("ANOTHER_KEY", "anotherValue");

        // EnvConfigSource has a constructor that accepts a map – this is used by the library for testing.
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Retrieve the property names
        Set<String> names = source.getPropertyNames();

        // The set must contain exactly the keys we supplied
        assertThat(names, Matchers.containsInAnyOrder("TEST_KEY", "ANOTHER_KEY"));
        assertEquals(2, names.size());

        // The returned set should be immutable – attempts to modify it must fail
        try {
            names.add("NEW_KEY");
            fail("Expected UnsupportedOperationException when modifying the returned set");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
