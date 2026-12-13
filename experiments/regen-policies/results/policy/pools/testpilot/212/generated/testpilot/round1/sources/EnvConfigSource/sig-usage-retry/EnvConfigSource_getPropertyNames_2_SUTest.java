package io.smallrye.config;

import io.smallrye.config.EnvConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests the {@link EnvConfigSource#getPropertyNames()} method.
 *
 * The {@code EnvConfigSource} normalises environment variable names by:
 * <ul>
 *   <li>converting them to lower‑case, and</li>
 *   <li>replacing underscores ('_') with dots ('.').</li>
 * </ul>
 * This test supplies a synthetic environment map and verifies that the
 * returned property names follow the expected normalisation rules.
 */
public class EnvConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() throws Exception {
        // Arrange – create a synthetic environment map
        Map<String, String> fakeEnv = new HashMap<>();
        fakeEnv.put("MY_PROP", "value");
        fakeEnv.put("ANOTHER_PROP", "123");
        fakeEnv.put("COMPLEX_NAME_WITH_MULTIPLE_PARTS", "foo");

        // EnvConfigSource in this version only has a constructor that takes an ordinal.
        // We create an instance with any ordinal and then inject our fake environment via reflection.
        EnvConfigSource source = new EnvConfigSource(100);

        // Inject the fake environment map into the private 'env' field
        Field envField = EnvConfigSource.class.getDeclaredField("env");
        envField.setAccessible(true);
        envField.set(source, fakeEnv);

        // Act – obtain the normalised property names
        Set<String> actualNames = source.getPropertyNames();

        // Assert – the names must be normalised as described above
        Set<String> expectedNames = new HashSet<>(Arrays.asList(
                "my.prop",
                "another.prop",
                "complex.name.with.multiple.parts"
        ));

        assertEquals("The set of property names should match the expected normalised names",
                expectedNames, actualNames);

        // Additional sanity checks: original env‑var style names must not appear
        assertFalse("Original upper‑case name should not be present", actualNames.contains("MY_PROP"));
        assertFalse("Original upper‑case name should not be present", actualNames.contains("COMPLEX_NAME_WITH_MULTIPLE_PARTS"));
    }
}
