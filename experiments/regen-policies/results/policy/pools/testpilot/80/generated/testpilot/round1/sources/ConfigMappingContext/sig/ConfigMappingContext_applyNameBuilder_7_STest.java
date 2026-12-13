package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#applyNameBuilder(String)}.
 *
 * The method is expected to return a {@link StringBuilder} that contains the supplied
 * {@code rootPath} followed by a dot ('.') if the path is non‑empty and does not already
 * end with a dot. For {@code null} or empty input the builder should be empty.
 */
public class ConfigMappingContext_applyNameBuilder_7_STest {

    @Test
    public void testApplyNameBuilder() {
        // Use a mock that calls real methods – the method under test does not depend on any fields.
        ConfigMappingContext context = Mockito.mock(ConfigMappingContext.class, Mockito.CALLS_REAL_METHODS);

        // 1. null input → empty builder
        StringBuilder sbNull = context.applyNameBuilder(null);
        assertNotNull("Builder must not be null", sbNull);
        assertEquals("Builder should be empty for null rootPath", "", sbNull.toString());

        // 2. empty string input → empty builder
        StringBuilder sbEmpty = context.applyNameBuilder("");
        assertNotNull(sbEmpty);
        assertEquals("Builder should be empty for empty rootPath", "", sbEmpty.toString());

        // 3. normal path without trailing dot → path plus a dot
        StringBuilder sbNoDot = context.applyNameBuilder("my.root");
        assertNotNull(sbNoDot);
        assertEquals("my.root.", sbNoDot.toString());

        // 4. path already ending with a dot → unchanged (still ends with a single dot)
        StringBuilder sbWithDot = context.applyNameBuilder("my.root.");
        assertNotNull(sbWithDot);
        assertEquals("my.root.", sbWithDot.toString());

        // 5. path containing multiple dots but not ending with one
        StringBuilder sbMulti = context.applyNameBuilder("a.b.c");
        assertNotNull(sbMulti);
        assertEquals("a.b.c.", sbMulti.toString());

        // 6. path that is just a single dot → should not add another dot
        StringBuilder sbSingleDot = context.applyNameBuilder(".");
        assertNotNull(sbSingleDot);
        assertEquals(".", sbSingleDot.toString());
    }
}
