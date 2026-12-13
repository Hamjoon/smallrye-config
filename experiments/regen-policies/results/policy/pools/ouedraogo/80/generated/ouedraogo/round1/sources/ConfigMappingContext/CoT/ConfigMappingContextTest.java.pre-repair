package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Helper methods to access private static methods via reflection
     * ---------------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private static List<Integer> invokeIndexOfDashes(String mapped, String env) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        return (List<Integer>) m.invoke(null, mapped, env);
    }

    private static boolean invokeIsPropertyInRoot(String property, String root) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, property, root);
    }

    private static Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> props, Set<String> roots) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        m.setAccessible(true);
        return (Iterable<String>) m.invoke(null, props, roots);
    }

    /* ----------------------------------------------------------------------
     * Dummy Converter implementations for testing getConverterInstance
     * ---------------------------------------------------------------------- */

    public static class GoodConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class PrivateConstructorConverter implements Converter<String> {
        private PrivateConstructorConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new RuntimeException("boom");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /* ----------------------------------------------------------------------
     * Basic public method tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategy_NullAndNonNull() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());

        // default when both current and argument are null → KEBAB_CASE
        ConfigMapping.NamingStrategy def = ctx.applyNamingStrategy(null);
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, def);

        // set a different strategy
        ConfigMapping.NamingStrategy set = ctx.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        assertEquals(ConfigMapping.NamingStrategy.SNAKE_CASE, set);

        // passing null again should keep the previously set strategy
        ConfigMapping.NamingStrategy still = ctx.applyNamingStrategy(null);
        assertEquals(ConfigMapping.NamingStrategy.SNAKE_CASE, still);
    }

    @Test
    public void testApplyRootPathAndNameBuilder() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());

        String root = ctx.applyRootPath("my.root");
        assertEquals("my.root", root);
        assertEquals("my.root", ctx.applyRootPath("my.root")); // idempotent

        StringBuilder sb = ctx.applyNameBuilder("my.root");
        assertSame(sb, ctx.getNameBuilder());
        assertEquals("my.root", sb.toString());

        // change builder again
        ctx.applyNameBuilder("other");
        assertEquals("other", ctx.getNameBuilder().toString());
    }

    @Test
    public void testReportProblemAndGetProblems() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());

        RuntimeException ex = new RuntimeException("test problem");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();

        assertEquals(1, problems.size());
        assertEquals("java.lang.RuntimeException: test problem", problems.get(0).getMessage());
    }

    @Test
    public void testGetRootsMapInitiallyEmpty() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = ctx.getRootsMap();
        assertTrue(rootsMap.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Tests for getConverterInstance edge cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterInstance_ReturnsSameInstance() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());

        Converter<String> first = ctx.getConverterInstance(GoodConverter.class);
        Converter<String> second = ctx.getConverterInstance(GoodConverter.class);

        assertSame(first, second);
        assertEquals("value", first.convert("value"));
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstance_PrivateConstructor() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());
        ctx.getConverterInstance(PrivateConstructorConverter.class);
    }

    @Test
    public void testGetConverterInstance_ConstructorThrowsRuntimeException() {
        ConfigMappingContext ctx = new ConfigMappingContext(new SmallRyeConfig(), Collections.emptyMap());
        try {
            ctx.getConverterInstance(ThrowingConstructorConverter.class);
            fail("Expected RuntimeException from constructor");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for private static indexOfDashes logic via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testIndexOfDashes_MatchingDash() throws Exception {
        // mapped: foo-bar, env: foo.bar → dash at position 3 (0‑based)
        List<Integer> result = invokeIndexOfDashes("foo-bar", "foo.bar");
        assertNotNull(result);
        assertEquals(Collections.singletonList(3), result);
    }

    @Test
    public void testIndexOfDashes_NoDashNeeded() throws Exception {
        // mapped and env are identical, no dash required
        List<Integer> result = invokeIndexOfDashes("foobar", "foobar");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_MappedLongerThanEnv() throws Exception {
        List<Integer> result = invokeIndexOfDashes("foobar.baz", "foobar");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_WithWildcardAndCollection() throws Exception {
        // Example with wildcard '*' and collection ']'
        // mapped: foo.*.baz, env: foo.bar.baz → should match without dash positions
        List<Integer> result = invokeIndexOfDashes("foo.*.baz", "foo.bar.baz");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for private static isPropertyInRoot logic via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsPropertyInRoot_ExactMatch() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_PrefixMatchWithDot() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root.some", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_PrefixMatchWithBracket() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root[0].value", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_NoMatch() throws Exception {
        assertFalse(invokeIsPropertyInRoot("my.other", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_PropertyShorterThanRoot() throws Exception {
        assertFalse(invokeIsPropertyInRoot("my", "my.root"));
    }

    /* ----------------------------------------------------------------------
     * Tests for private static filterPropertiesInRoots via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testFilterPropertiesInRoots_EmptyRootsReturnsAll() throws Exception {
        List<String> props = Arrays.asList("a", "b.c", "d[0]");
        Iterable<String> result = invokeFilterPropertiesInRoots(props, Collections.emptySet());
        assertEquals(props, toList(result));
    }

    @Test
    public void testFilterPropertiesInRoots_RootContainsEmptyString() throws Exception {
        List<String> props = Arrays.asList("a", "b.c", "d[0]");
        Set<String> roots = new HashSet<>(Collections.singletonList(""));
        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        assertEquals(props, toList(result));
    }

    @Test
    public void testFilterPropertiesInRoots_FilteredBySpecificRoot() throws Exception {
        List<String> props = Arrays.asList("app.name", "app.port", "db.url", "db.user");
        Set<String> roots = new HashSet<>(Arrays.asList("app"));
        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        List<String> expected = Arrays.asList("app.name", "app.port");
        assertEquals(expected, toList(result));
    }

    @Test
    public void testFilterPropertiesInRoots_MultipleRoots() throws Exception {
        List<String> props = Arrays.asList("app.name", "app.port", "db.url", "db.user");
        Set<String> roots = new HashSet<>(Arrays.asList("app", "db"));
        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        List<String> expected = Arrays.asList("app.name", "app.port", "db.url", "db.user");
        assertEquals(expected, toList(result));
    }

    /* ----------------------------------------------------------------------
     * Utility to convert Iterable to List for easier assertions
     * ---------------------------------------------------------------------- */

    private static List<String> toList(Iterable<String> iterable) {
        List<String> list = new ArrayList<>();
        for (String s : iterable) {
            list.add(s);
        }
        return list;
    }
}
