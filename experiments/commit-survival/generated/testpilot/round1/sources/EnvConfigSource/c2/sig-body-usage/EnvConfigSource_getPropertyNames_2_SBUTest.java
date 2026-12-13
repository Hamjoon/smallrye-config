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
public class EnvConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a deterministic set of environment variables
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_VAR_A", "alpha");
        fakeEnv.put("TEST_VAR_B", "beta");
        fakeEnv.put("TEST_VAR_C", "gamma");

        // Create the EnvConfigSource with the fake environment map.
        // EnvConfigSource has a public constructor that accepts a Map<String,String>.
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify that the returned set contains exactly the keys we supplied
        assertNotNull("The returned set must not be null", propertyNames);
        assertThat("The set should contain exactly the supplied variable names",
                propertyNames, Matchers.containsInAnyOrder("TEST_VAR_A", "TEST_VAR_B", "TEST_VAR_C"));
        assertEquals("The size of the set must match the number of supplied variables",
                fakeEnv.size(), propertyNames.size());
    }
}
