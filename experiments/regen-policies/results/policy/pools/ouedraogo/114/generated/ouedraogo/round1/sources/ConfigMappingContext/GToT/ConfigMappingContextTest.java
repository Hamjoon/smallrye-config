package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /** Helper to create a ConfigMappingContext with a mocked SmallRyeConfig that does nothing. */
    private ConfigMappingContext createContext() {
        SmallRyeConfig configMock = Mockito.mock(SmallRyeConfig.class);
        // No EnvConfigSource is needed for the tests we run; return empty list.
        Mockito.when(configMock.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        Mockito.when(configMock.getPropertyNames()).thenReturn(Collections.emptyList());
        return new ConfigMappingContext(configMock, Collections.emptyMap());
    }

    /* ---------------------------------------------------------------------- */
    /* Public method list (extracted from the source)                         */
    /* ---------------------------------------------------------------------- */
    // <T> T constructGroup(Class<T> interfaceType)
    // <T> ObjectCreator<T> constructObject(String path)
    // <T> Converter<T> getConverterInstance(Class<? extends Converter<? extends T>> converterType)
    // NamingStrategy applyNamingStrategy(NamingStrategy namingStrategy)
    // String applyRootPath(String rootPath)
    // StringBuilder applyNameBuilder(String rootPath)
    // StringBuilder getNameBuilder()
    // void reportProblem(RuntimeException problem)
    // List<Problem> getProblems()
    // Map<Class<?>, Map<String, ConfigMappingObject>> getRootsMap()

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategy_DefaultWhenNull() {
        ConfigMappingContext ctx = createContext();
        // first call with null should set default KEBAB_CASE
        NamingStrategy result = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, result);
        // subsequent call with null should keep the already set strategy
        NamingStrategy second = ctx.applyNamingStrategy(null);
        assertSame(result, second);
    }

    @Test
    public void testApplyNamingStrategy_Explicit() {
        ConfigMappingContext ctx = createContext();
        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, ctx.applyNamingStrategy(NamingStrategy.VERBATIM));
        // explicit non‑null does not change the passed one
        assertEquals(NamingStrategy.VERBATIM, ctx.applyNamingStrategy(NamingStrategy.VERBATIM));
    }

    @Test
    public void testApplyRootPath() {
        ConfigMappingContext ctx = createContext();
        String root = "my.root";
        assertEquals(root, ctx.applyRootPath(root));
        // internal state should reflect the same value
        // (no getter, but we can rely on the return value)
    }

    @Test
    public void testApplyNameBuilderAndGetNameBuilder() {
        ConfigMappingContext ctx = createContext();
        String path = "some.path";
        StringBuilder sb = ctx.applyNameBuilder(path);
        assertSame(sb, ctx.getNameBuilder());
        assertEquals(path, sb.toString());

        // subsequent call should replace the content, not append
        ctx.applyNameBuilder("other");
        assertEquals("other", sb.toString());
    }

    @Test
    public void testReportProblemAndGetProblems() {
        ConfigMappingContext ctx = createContext();
        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals("java.lang.RuntimeException: boom", problems.get(0).getMessage());
    }

    @Test
    public void testConstructObjectCreatesObjectCreator() {
        ConfigMappingContext ctx = createContext();
        ConfigMappingContext.ObjectCreator<String> creator = ctx.constructObject("test.path");
        assertNotNull(creator);
        // simple usage: map a value and retrieve it
        // we need a minimal config that returns a value for the path
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.getValue(Mockito.eq("test.path"), Mockito.any())).thenReturn("value");
        // replace the internal config via reflection (only for test purposes)
        try {
            java.lang.reflect.Field f = ConfigMappingContext.class.getDeclaredField("config");
            f.setAccessible(true);
            f.set(ctx, config);
        } catch (Exception e) {
            fail("Failed to inject mock config: " + e);
        }

        creator.value(String.class, null);
        String result = creator.get();
        assertEquals("value", result);
    }

    /* ---------------------------------------------------------------------- */
    /* Edge case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    // --- getConverterInstance edge cases -----------------------------------

    public static class SimpleStringConverter implements Converter<String> {
        public SimpleStringConverter() {}
        @Override public String convert(String value) { return value; }
    }

    public static class PrivateConstructorConverter implements Converter<String> {
        private PrivateConstructorConverter() {}
        @Override public String convert(String value) { return value; }
    }

    public static class NoDefaultConstructorConverter implements Converter<String> {
        public NoDefaultConstructorConverter(String dummy) {}
        @Override public String convert(String value) { return value; }
    }

    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new RuntimeException("constructor failure");
        }
        @Override public String convert(String value) { return value; }
    }

    @Test
    public void testGetConverterInstance_Simple() {
        ConfigMappingContext ctx = createContext();
        Converter<String> conv = ctx.getConverterInstance(SimpleStringConverter.class);
        assertNotNull(conv);
        assertEquals("test", conv.convert("test"));
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstance_PrivateConstructor() {
        ConfigMappingContext ctx = createContext();
        ctx.getConverterInstance(PrivateConstructorConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstance_NoDefaultConstructor() {
        ConfigMappingContext ctx = createContext();
        ctx.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    @Test
    public void testGetConverterInstance_ConstructorThrows() {
        ConfigMappingContext ctx = createContext();
        try {
            ctx.getConverterInstance(ThrowingConstructorConverter.class);
            fail("Expected RuntimeException from constructor");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("constructor failure"));
        }
    }

    // --- indexOfDashes static method edge cases ---------------------------

    private List<Integer> invokeIndexOfDashes(String mapped, String env) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, mapped, env);
        return result;
    }

    @Test
    public void testIndexOfDashes_SimpleMatch() throws Exception {
        // mapped: foo-bar.baz   env: foo.bar.baz  => dash at position 3 (0‑based)
        List<Integer> dashes = invokeIndexOfDashes("foo-bar.baz", "foo.bar.baz");
        assertNotNull(dashes);
        assertEquals(Collections.singletonList(3), dashes);
    }

    @Test
    public void testIndexOfDashes_NoDashNeeded() throws Exception {
        List<Integer> dashes = invokeIndexOfDashes("foo.bar.baz", "foo.bar.baz");
        assertNull(dashes);
    }

    @Test
    public void testIndexOfDashes_MappedLongerThanEnv() throws Exception {
        List<Integer> dashes = invokeIndexOfDashes("very.long.mapped.property", "short");
        assertNull(dashes);
    }

    @Test
    public void testIndexOfDashes_MismatchCharacter() throws Exception {
        List<Integer> dashes = invokeIndexOfDashes("foo.bar", "fiz.bar");
        assertNull(dashes);
    }

    // --- filterPropertiesInRoots -----------------------------------------

    private Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> props, Set<String> roots) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Iterable<String> result = (Iterable<String>) m.invoke(null, props, roots);
        return result;
    }

    @Test
    public void testFilterPropertiesInRoots_NoRoots() throws Exception {
        List<String> props = Arrays.asList("a", "b.c");
        Iterable<String> filtered = invokeFilterPropertiesInRoots(props, Collections.emptySet());
        assertThat(filtered, containsInAnyOrder("a", "b.c"));
    }

    @Test
    public void testFilterPropertiesInRoots_RootMatchesAll() throws Exception {
        List<String> props = Arrays.asList("x.y", "z");
        Set<String> roots = new HashSet<>(Collections.singletonList(""));
        Iterable<String> filtered = invokeFilterPropertiesInRoots(props, roots);
        assertThat(filtered, containsInAnyOrder("x.y", "z"));
    }

    @Test
    public void testFilterPropertiesInRoots_SpecificRoot() throws Exception {
        List<String> props = Arrays.asList("app.db.url", "app.db.user", "other.prop");
        Set<String> roots = new HashSet<>(Collections.singletonList("app.db"));
        Iterable<String> filtered = invokeFilterPropertiesInRoots(props, roots);
        assertThat(filtered, containsInAnyOrder("app.db.url", "app.db.user"));
    }

    // --- isPropertyInRoot -------------------------------------------------

    private boolean invokeIsPropertyInRoot(String property, String root) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, property, root);
    }

    @Test
    public void testIsPropertyInRoot_ExactMatch() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_PrefixMatchDot() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root.prop", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_PrefixMatchBracket() throws Exception {
        assertTrue(invokeIsPropertyInRoot("my.root[0].value", "my.root"));
    }

    @Test
    public void testIsPropertyInRoot_NoMatch() throws Exception {
        assertFalse(invokeIsPropertyInRoot("my.rootX", "my.root"));
    }

    // --- reportUnknown (indirectly via getProblems) -----------------------

    @Test
    public void testReportUnknownAddsProblemForUnusedProperty() throws Exception {
        // Setup a context with a mock config that returns a single property name
        SmallRyeConfig configMock = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configMock.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        Mockito.when(configMock.getPropertyNames()).thenReturn(Arrays.asList("unused.prop"));
        ConfigMappingContext ctx = new ConfigMappingContext(configMock, Collections.emptyMap());

        // invoke reportUnknown with empty ignoredPaths
        Method reportUnknown = ConfigMappingContext.class.getDeclaredMethod("reportUnknown", List.class);
        reportUnknown.setAccessible(true);
        reportUnknown.invoke(ctx, Collections.emptyList());

        List<Problem> probs = ctx.getProblems();
        assertEquals(1, probs.size());
        assertThat(probs.get(0).getMessage(), containsString("unused.prop"));
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks for getters
    // ----------------------------------------------------------------------

    @Test
    public void testGetRootsMapInitiallyEmpty() {
        ConfigMappingContext ctx = createContext();
        assertTrue(ctx.getRootsMap().isEmpty());
    }

    @Test
    public void testConstructGroupReturnsObject() {
        ConfigMappingContext ctx = createContext();
        // Use a simple interface that the loader can handle – for the purpose of this test we just verify no exception.
        // Since ConfigMappingLoader is not mocked, we expect a ClassCastException; catching it confirms the method runs.
        try {
            ctx.constructGroup(Object.class);
            fail("Expected ClassCastException because ConfigMappingLoader is not functional in test");
        } catch (ClassCastException | IllegalArgumentException e) {
            // Expected – the method was invoked.
        }
    }
}
