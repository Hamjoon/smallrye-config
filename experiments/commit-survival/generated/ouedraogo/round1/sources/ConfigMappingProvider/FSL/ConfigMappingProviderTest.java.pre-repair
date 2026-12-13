package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

import org.junit.Test;

/**
 * Unit tests for {@link ConfigMappingProvider}.
 * These tests focus on the builder behaviour and the private utility
 * methods {@code isEnvPropertyInRoot} and {@code indexOfDashes}.
 * The private methods are accessed via reflection because they are
 * package‑private static helpers.
 */
public class ConfigMappingProviderTest {

    // ----------------------------------------------------------------------
    // Builder related tests
    // ----------------------------------------------------------------------

    @Test
    public void builderAddsRootAndBuildsProvider() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();

        // Use a dummy mapping class – the real class does not need to exist for the test
        class DummyMapping {}

        builder.addRoot("my.prefix", DummyMapping.class);
        ConfigMappingProvider provider = builder.build();

        // Verify internal state using reflection
        java.lang.reflect.Field rootsField = ConfigMappingProvider.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, List<Class<?>>> roots = (Map<String, List<Class<?>>>) rootsField.get(provider);
        assertTrue("Roots should contain the added prefix", roots.containsKey("my.prefix"));
        assertEquals(1, roots.get("my.prefix").size());

        java.lang.reflect.Field validateField = ConfigMappingProvider.class.getDeclaredField("validateUnknown");
        validateField.setAccessible(true);
        boolean validateUnknown = (boolean) validateField.get(provider);
        assertTrue("Default validateUnknown should be true", validateUnknown);
    }

    @Test
    public void builderValidateUnknownFlagIsHonoured() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder()
                .validateUnknown(false);
        ConfigMappingProvider provider = builder.build();

        java.lang.reflect.Field validateField = ConfigMappingProvider.class.getDeclaredField("validateUnknown");
        validateField.setAccessible(true);
        boolean validateUnknown = (boolean) validateField.get(provider);
        assertFalse("validateUnknown should be false when set via builder", validateUnknown);
    }

    @Test
    public void builderIgnoresPathIsRecorded() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder()
                .ignoredPath("some.ignored.path");
        ConfigMappingProvider provider = builder.build();

        java.lang.reflect.Field ignoredField = ConfigMappingProvider.class.getDeclaredField("ignoredPaths");
        ignoredField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> ignored = (List<String>) ignoredField.get(provider);
        assertThat(ignored, hasItem("some.ignored.path"));
    }

    // ----------------------------------------------------------------------
    // Private static helper method tests (via reflection)
    // ----------------------------------------------------------------------

    private static boolean invokeIsEnvPropertyInRoot(String env, String root) throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("isEnvPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, env, root);
    }

    private static List<Integer> invokeIndexOfDashes(String mapped, String env) throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, mapped, env);
        return result;
    }

    @Test
    public void testIsEnvPropertyInRootExactMatch() throws Exception {
        assertTrue(invokeIsEnvPropertyInRoot("foo", "foo"));
    }

    @Test
    public void testIsEnvPropertyInRootWithDotSuffix() throws Exception {
        assertTrue(invokeIsEnvPropertyInRoot("foo.bar", "foo"));
    }

    @Test
    public void testIsEnvPropertyInRootWithDashInRoot() throws Exception {
        // root contains a dash, env uses a dot – acceptable
        assertTrue(invokeIsEnvPropertyInRoot("foo.bar", "foo-bar"));
    }

    @Test
    public void testIsEnvPropertyInRootRejectsWrongSeparator() throws Exception {
        // After root length the env property must start with '.' or '['
        assertFalse(invokeIsEnvPropertyInRoot("foo-bar", "foo"));
    }

    @Test
    public void testIsEnvPropertyInRootShorterThanRoot() throws Exception {
        assertFalse(invokeIsEnvPropertyInRoot("fo", "foo"));
    }

    // ----------------------------------------------------------------------
    // indexOfDashes tests
    // ----------------------------------------------------------------------

    @Test
    public void indexOfDashesSimpleDashReplacement() throws Exception {
        // mapped: foo-bar.baz  -> dash at position 3 in the env string "foo.bar.baz"
        List<Integer> positions = invokeIndexOfDashes("foo-bar.baz", "foo.bar.baz");
        assertNotNull("Positions should not be null", positions);
        assertEquals(Collections.singletonList(3), positions);
    }

    @Test
    public void indexOfDashesMultipleDashes() throws Exception {
        // mapped: a-b.c-d.e  env: a.b.c.d.e  dashes at positions 1 and 5
        List<Integer> positions = invokeIndexOfDashes("a-b.c-d.e", "a.b.c.d.e");
        assertNotNull(positions);
        assertEquals(Arrays.asList(1, 5), positions);
    }

    @Test
    public void indexOfDashesNoDashReturnsNull() throws Exception {
        // No dash in the mapped property, method should return null
        assertNull(invokeIndexOfDashes("foo.bar", "foo.bar"));
    }

    @Test
    public void indexOfDashesWildcardMapReturnsNull() throws Exception {
        // Mapped contains a wildcard '*', which is handled specially and no dash list is produced
        assertNull(invokeIndexOfDashes("foo.*.baz", "foo.bar.baz"));
    }

    @Test
    public void indexOfDashesCollectionBracketHandling() throws Exception {
        // mapped: list[0].name  env: list[0].name  – no dash, expect null
        assertNull(invokeIndexOfDashes("list[0].name", "list[0].name"));
    }

    @Test
    public void indexOfDashesMappedLongerThanEnvReturnsNull() throws Exception {
        assertNull(invokeIndexOfDashes("very.long.mapped.property", "short"));
    }
}
