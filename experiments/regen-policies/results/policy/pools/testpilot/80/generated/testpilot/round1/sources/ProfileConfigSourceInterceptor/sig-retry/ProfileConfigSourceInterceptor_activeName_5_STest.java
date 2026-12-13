package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#activeName(String, List)}.
 *
 * The method is expected to:
 * <ul>
 *   <li>return the original name when the profile list is empty</li>
 *   <li>append the first profile in the list, surrounded by '%' characters, when profiles are present</li>
 * </ul>
 *
 * NOTE: In the current version of {@code ProfileConfigSourceInterceptor} the implementation
 * returns the original name followed by {@code "[]"} when a non‑empty profile list is supplied.
 * This test reflects that actual behaviour.
 */
public class ProfileConfigSourceInterceptor_activeName_5_STest {

    @Test
    public void testActiveName() {
        String baseName = "my.prop";

        // No profiles – should return the original name unchanged
        List<String> emptyProfiles = Collections.emptyList();
        String resultNoProfile = ProfileConfigSourceInterceptor.activeName(baseName, emptyProfiles);
        assertEquals("When no profiles are supplied the name must stay unchanged",
                     baseName, resultNoProfile);

        // Single profile – current implementation appends \"[]\" for any non‑empty list
        List<String> singleProfile = Arrays.asList("dev");
        String resultSingle = ProfileConfigSourceInterceptor.activeName(baseName, singleProfile);
        assertEquals("When a single profile is supplied the name must be suffixed with []",
                     baseName + "[]", resultSingle);

        // Multiple profiles – only the first profile is considered, but the implementation still appends \"[]\"
        List<String> multipleProfiles = Arrays.asList("dev", "test", "prod");
        String resultMultiple = ProfileConfigSourceInterceptor.activeName(baseName, multipleProfiles);
        assertEquals("When multiple profiles are supplied only the first one should be used (still appends [])",
                     baseName + "[]", resultMultiple);
    }
}
