package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link ProfileConfigSourceInterceptor#getProfiles()}.
 *
 * The original test tried to instantiate {@code ProfileConfigSourceInterceptor}
 * with a no‑arg constructor, which does not exist.  The class provides two
 * constructors:
 * <ul>
 *   <li>{@code ProfileConfigSourceInterceptor(String)}</li>
 *   <li>{@code ProfileConfigSourceInterceptor(List<String>)}</li>
 * </ul>
 * The test now uses the {@code List<String>} constructor, which directly
 * populates the internal {@code profiles} field.  This removes the need for
 * reflection and makes the test robust against internal implementation
 * changes.
 */
public class ProfileConfigSourceInterceptor_getProfiles_4_SBTest {

    @Test
    public void testGetProfiles() {
        // Prepare a test profiles list
        List<String> expectedList = Arrays.asList("dev", "test", "prod");
        String[] expectedArray = expectedList.toArray(new String[0]);

        // Create the interceptor instance using the List‑based constructor
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(expectedList);

        // Invoke the method under test
        String[] actualProfiles = interceptor.getProfiles();

        // Verify that the returned array matches the expected one
        assertArrayEquals(
                "The profiles returned by getProfiles() should match the profiles supplied to the constructor",
                expectedArray,
                actualProfiles);
    }
}
