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
 * Tests the {@link EnvConfigSource#getPropertyNames()} method.
 *
 * The {@code EnvConfigSource} converts environment variable names to the
 * SmallRye Config property naming convention (lower‑case and dot separated).
 * This test supplies a synthetic environment map to the source and verifies
 * that the returned set contains the correctly transformed property names.
 */
public class EnvConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: create a synthetic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "1234");
        fakeEnv.put("ANOTHER_PROP", "abcd");
        fakeEnv.put("SOME__COMPLEX__NAME", "value"); // double underscores become a single dot

        // Act: instantiate the source with a dummy ordinal and override getProperties()
        // to return our synthetic environment map.
        EnvConfigSource source = new EnvConfigSource(100) {
            @Override
            public Map<String, String> getProperties() {
                return fakeEnv;
            }
        };
        Set<String> propertyNames = source.getPropertyNames();

        // Assert: the set contains the expected transformed names
        assertThat(propertyNames, Matchers.containsInAnyOrder(
                "my.prop",
                "another.prop",
                "some.complex.name"
        ));

        // Also ensure that the original (upper‑case) keys are not present
        assertFalse("Upper‑case environment variable should not appear", propertyNames.contains("MY_PROP"));
        assertFalse("Upper‑case environment variable should not appear", propertyNames.contains("ANOTHER_PROP"));
    }
}
