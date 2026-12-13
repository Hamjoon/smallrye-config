package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class EnvConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Prepare a synthetic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("TEST_VAR_ONE", "value1");
        fakeEnv.put("TEST_VAR_TWO", "value2");

        // Create the EnvConfigSource with the fake environment
        EnvConfigSource source = new EnvConfigSource(fakeEnv);

        // Invoke the method under test
        Set<String> propertyNames = source.getPropertyNames();

        // Verify the result
        assertNotNull("The returned set must not be null", propertyNames);
        assertEquals("The set should contain exactly the two keys we added", 2, propertyNames.size());
        assertThat("The set should contain the expected variable names",
                propertyNames, Matchers.containsInAnyOrder("TEST_VAR_ONE", "TEST_VAR_TWO"));
    }
}
