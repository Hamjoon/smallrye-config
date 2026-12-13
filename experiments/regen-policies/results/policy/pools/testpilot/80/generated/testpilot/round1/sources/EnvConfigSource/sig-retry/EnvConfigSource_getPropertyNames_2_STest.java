package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests {@link EnvConfigSource#getPropertyNames()}.
 */
public class EnvConfigSource_getPropertyNames_2_STest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Prepare a deterministic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_KEY", "testValue");
        fakeEnv.put("ANOTHER_KEY", "anotherValue");

        // The public constructor of EnvConfigSource expects an ordinal (int).
        // We create an instance with any ordinal and then inject our fake environment map via reflection.
        EnvConfigSource source = new EnvConfigSource(0);

        // Inject the fake environment map into the private 'env' field.
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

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
