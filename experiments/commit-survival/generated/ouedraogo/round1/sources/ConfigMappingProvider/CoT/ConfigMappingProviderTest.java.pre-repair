package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider.Builder;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingProviderTest {

    /* -----------------------------------------------------------
     *  1.  Public API extraction (for documentation / sanity)
     * ----------------------------------------------------------- */
    // public static Builder builder()
    // public Map<Class<?>, Map<String, ConfigMappingObject>> mapConfiguration(SmallRyeConfig config)
    // Builder public methods:
    //   Builder addRoot(String prefix, Class<?> type)
    //   Builder keys(Set<String> keys)
    //   Builder names(Map<String, Map<String, Set<String>>> names)
    //   Builder ignoredPath(String ignoredPath)
    //   Builder validateUnknown(boolean validateUnknown)
    //   Builder registerDefaults(SmallRyeConfigBuilder configBuilder)
    //   ConfigMappingProvider build()

    /* -----------------------------------------------------------
     *  2.  Basic functionality tests
     * ----------------------------------------------------------- */

    /** Builder.builder() must return a non‑null Builder instance. */
    @Test
    public void testBuilderFactory() {
        Builder b = ConfigMappingProvider.builder();
        assertNotNull("builder() should never return null", b);
    }

    /** mapConfiguration on a provider with no roots must return an empty map. */
    @Test
    public void testMapConfigurationEmptyRoots() throws Exception {
        // Build a provider with no roots (default builder state)
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();

        // Build a minimal SmallRyeConfig (no sources are required for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        assertTrue("Result should be empty when no roots are defined", result.isEmpty());
    }

    /** Builder.addRoot rejects null prefix. */
    @Test(expected = NullPointerException.class)
    public void testBuilderAddRootNullPrefix() {
        ConfigMappingProvider.builder().addRoot(null, DummyMapping.class);
    }

    /** Builder.addRoot rejects null type. */
    @Test(expected = NullPointerException.class)
    public void testBuilderAddRootNullType() {
        ConfigMappingProvider.builder().addRoot("dummy", null);
    }

    /** Builder.keys rejects null set. */
    @Test(expected = NullPointerException.class)
    public void testBuilderKeysNull() {
        ConfigMappingProvider.builder().keys(null);
    }

    /** Builder.names rejects null map. */
    @Test(expected = NullPointerException.class)
    public void testBuilderNamesNull() {
        ConfigMappingProvider.builder().names(null);
    }

    /** Builder.ignoredPath rejects null argument. */
    @Test(expected = NullPointerException.class)
    public void testBuilderIgnoredPathNull() {
        ConfigMappingProvider.builder().ignoredPath(null);
    }

    /* -----------------------------------------------------------
     *  3.  Edge‑case tests for private static helpers (via reflection)
     * ----------------------------------------------------------- */

    /** isEnvPropertyInRoot should return true when the env property exactly matches the root. */
    @Test
    public void testIsEnvPropertyInRootExactMatch() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("isEnvPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(null, "my.root", "my.root");
        assertTrue(result);
    }

    /** isEnvPropertyInRoot should return true for dotted child properties. */
    @Test
    public void testIsEnvPropertyInRootChildMatch() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("isEnvPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        // root = "my.root", envProperty = "my.root.sub"
        boolean result = (Boolean) m.invoke(null, "my.root.sub", "my.root");
        assertTrue(result);
    }

    /** isEnvPropertyInRoot should return false when the env property does not belong to the root. */
    @Test
    public void testIsEnvPropertyInRootNoMatch() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("isEnvPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        boolean result = (Boolean) m.invoke(null, "other.root", "my.root");
        assertFalse(result);
    }

    /** indexOfDashes returns a list of positions where a dash must be inserted. */
    @Test
    public void testIndexOfDashesSimple() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // mappedProperty = "foo-bar.baz", envProperty = "foo.bar.baz"
        @SuppressWarnings("unchecked")
        List<Integer> positions = (List<Integer>) m.invoke(null, "foo-bar.baz", "foo.bar.baz");
        assertNotNull(positions);
        // The dash should replace the '.' after "foo"
        assertEquals(Collections.singletonList(3), positions);
    }

    /** indexOfDashes returns null when the mapped property cannot be aligned with the env property. */
    @Test
    public void testIndexOfDashesNoMatch() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Integer> positions = (List<Integer>) m.invoke(null, "foo.bar", "different");
        assertNull(positions);
    }

    /** indexOfDashes correctly handles wildcard '*' and collection ']'. */
    @Test
    public void testIndexOfDashesWildcardAndCollection() throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // Example: mappedProperty = "servers[*].host", envProperty = "servers.0.host"
        @SuppressWarnings("unchecked")
        List<Integer> positions = (List<Integer>) m.invoke(null, "servers[*].host", "servers.0.host");
        // No dash expected, just a successful match => null list
        assertNull(positions);
    }

    /* -----------------------------------------------------------
     *  4.  Builder.validateUnknown flag influence (basic sanity)
     * ----------------------------------------------------------- */

    /** When validateUnknown is disabled, mapConfiguration should not throw even if unknown
     *  validation would otherwise be triggered. This is verified by building a provider
     *  with a dummy root and a config that does not contain any properties – no exception
     *  must be thrown. */
    @Test
    public void testValidateUnknownDisabled() throws Exception {
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .addRoot("dummy", DummyMapping.class)
                .validateUnknown(false)
                .build();

        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // No exception expected – if validation were performed it would attempt to report unknowns
        provider.mapConfiguration(config);
    }

    /* -----------------------------------------------------------
     *  5.  Helper dummy mapping class (used for addRoot)
     * ----------------------------------------------------------- */
    // The dummy class does not need any annotations; ConfigMappingLoader#getConfigMappingClass
    // simply returns the class itself for the purpose of these tests.
    public interface DummyMapping {
        // empty – only used to satisfy the generic type of addRoot
    }
}
