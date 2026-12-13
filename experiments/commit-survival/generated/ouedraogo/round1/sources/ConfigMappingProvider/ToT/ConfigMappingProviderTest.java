package io.smallrye.config;

import org.junit.Test;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingProviderTest {

    /** Helper to invoke the private static method {@code isEnvPropertyInRoot}. */
    private static boolean isEnvPropertyInRoot(String envProperty, String root) throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("isEnvPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, envProperty, root);
    }

    /** Helper to invoke the private static method {@code indexOfDashes}. */
    private static List<Integer> indexOfDashes(String mappedProperty, String envProperty) throws Exception {
        Method m = ConfigMappingProvider.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, mappedProperty, envProperty);
        return result;
    }

    /** Helper to read the private {@code validateUnknown} flag from a Builder instance. */
    private static boolean getValidateUnknown(ConfigMappingProvider.Builder builder) throws Exception {
        java.lang.reflect.Field f = ConfigMappingProvider.Builder.class.getDeclaredField("validateUnknown");
        f.setAccessible(true);
        return (boolean) f.get(builder);
    }

    // ----------------------------------------------------------------------
    // Tests for the static helper isEnvPropertyInRoot
    // ----------------------------------------------------------------------

    @Test
    public void testIsEnvPropertyInRoot_ExactMatch() throws Exception {
        assertTrue(isEnvPropertyInRoot("my.root", "my.root"));
    }

    @Test
    public void testIsEnvPropertyInRoot_PrefixWithDot() throws Exception {
        // root = "my.root", envProperty = "my.root.suffix"
        assertTrue(isEnvPropertyInRoot("my.root.suffix", "my.root"));
    }

    @Test
    public void testIsEnvPropertyInRoot_PrefixWithBracket() throws Exception {
        // root = "my.list", envProperty = "my.list[0]"
        assertTrue(isEnvPropertyInRoot("my.list[0]", "my.list"));
    }

    @Test
    public void testIsEnvPropertyInRoot_DashMatchesDot() throws Exception {
        // root contains dash, env uses dot
        // root = "foo-bar", envProperty = "foo.bar.extra"
        assertTrue(isEnvPropertyInRoot("foo.bar.extra", "foo-bar"));
    }

    @Test
    public void testIsEnvPropertyInRoot_NotMatching() throws Exception {
        assertFalse(isEnvPropertyInRoot("unrelated.property", "some.root"));
    }

    @Test
    public void testIsEnvPropertyInRoot_ShorterThanRoot() throws Exception {
        // envProperty shorter than root cannot match
        assertFalse(isEnvPropertyInRoot("abc", "abcd"));
    }

    // ----------------------------------------------------------------------
    // Tests for the static helper indexOfDashes
    // ----------------------------------------------------------------------

    @Test
    public void testIndexOfDashes_SimpleDashReplacement() throws Exception {
        // mapped: foo-bar.baz, env: foo.bar.baz  -> dash at position 3
        List<Integer> result = indexOfDashes("foo-bar.baz", "foo.bar.baz");
        assertNotNull(result);
        assertEquals(Collections.singletonList(3), result);
    }

    @Test
    public void testIndexOfDashes_MultipleDashes() throws Exception {
        // mapped: a-b.c-d, env: a.b.c.d
        List<Integer> result = indexOfDashes("a-b.c-d", "a.b.c.d");
        assertNotNull(result);
        // positions of the two dots that need to become dashes: after 'a' (1) and after 'c' (5)
        assertEquals(Arrays.asList(1, 5), result);
    }

    @Test
    public void testIndexOfDashes_NoDashNeeded() throws Exception {
        // mapped and env identical, no dash replacement required
        List<Integer> result = indexOfDashes("simple.prop", "simple.prop");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_WildcardMapSkip() throws Exception {
        // mapped: foo.*.baz, env: foo.qux.baz  -> should succeed with no dash positions
        List<Integer> result = indexOfDashes("foo.*.baz", "foo.qux.baz");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_CollectionIndexSkip() throws Exception {
        // mapped: foo[0].bar, env: foo[0].bar  -> should succeed with no dash positions
        List<Integer> result = indexOfDashes("foo[0].bar", "foo[0].bar");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_MismatchLengths() throws Exception {
        // mapped longer than env -> null
        List<Integer> result = indexOfDashes("longer.mapping.property", "short");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_IncompatibleCharacters() throws Exception {
        // mapped has character that does not match env
        List<Integer> result = indexOfDashes("foo.bar", "foo.baz");
        assertNull(result);
    }

    // ----------------------------------------------------------------------
    // Tests for ConfigMappingProvider.Builder behaviour (validateUnknown flag)
    // ----------------------------------------------------------------------

    @Test
    public void testBuilder_DefaultValidateUnknownIsTrue() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        assertTrue(getValidateUnknown(builder));
    }

    @Test
    public void testBuilder_ValidateUnknownCanBeDisabled() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder()
                .validateUnknown(false);
        assertFalse(getValidateUnknown(builder));
    }

    @Test
    public void testBuilder_ValidateUnknownToggle() throws Exception {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder()
                .validateUnknown(true);
        assertTrue(getValidateUnknown(builder));

        builder.validateUnknown(false);
        assertFalse(getValidateUnknown(builder));
    }

    // ----------------------------------------------------------------------
    // Integration‑style test exercising mapConfiguration with a minimal
    // configuration that triggers the early‑exit path (no roots).
    // ----------------------------------------------------------------------

    @Test
    public void testMapConfiguration_EmptyRootsReturnsEmptyMap() throws Exception {
        // Build a provider with no roots
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();

        // Create a minimal SmallRyeConfig instance – we can use the builder
        // with no sources; the resulting config will have empty roots.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The method should return an empty map and not throw.
        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ----------------------------------------------------------------------
    // Helper classes for the integration test (a dummy ConfigSource)
    // ----------------------------------------------------------------------
    // The library expects ConfigSource instances; a minimal implementation
    // is sufficient for the test because the provider will never query
    // them when no roots are defined.
    // ----------------------------------------------------------------------
    static class DummyConfigSource implements ConfigSource {
        private final Map<String, String> props = new HashMap<>();
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        void put(String key, String value) {
            props.put(key, value);
        }
    }
}
