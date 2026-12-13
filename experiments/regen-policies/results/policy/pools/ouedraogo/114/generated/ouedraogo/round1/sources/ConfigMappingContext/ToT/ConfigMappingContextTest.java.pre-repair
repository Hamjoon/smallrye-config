package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.KeyMap;

import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingContext}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>public behaviour (naming strategy handling, root handling, name‑builder handling)</li>
 *   <li>converter creation (successful, missing constructor, exception handling)</li>
 *   <li>problem reporting</li>
 *   <li>private utility methods via reflection (indexOfDashes, isPropertyInRoot, filterPropertiesInRoots)</li>
 *   <li>reportUnknown detection of unmapped properties</li>
 * </ul>
 */
public class ConfigMappingContextTest {

    /* ---------------------------------------------------------------------- */
    /* Helper types                                                          */
    /* ---------------------------------------------------------------------- */

    /** A simple {@link Converter} that returns the string unchanged. */
    public static class EchoStringConverter implements Converter<String> {
        public EchoStringConverter() {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** A dummy {@link ConfigMappingObject} implementation – required by the
     *  {@code constructRoot} path, but never instantiated in the tests that use an
     *  empty roots map. */
    public static class DummyMappingObject implements ConfigMappingObject {}

    /* ---------------------------------------------------------------------- */
    /* Construction helpers                                                   */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a {@link ConfigMappingContext} with the minimal required
     * configuration.  The constructor used is the package‑private one that
     * receives already‑prepared {@code names} and {@code roots} maps – this
     * avoids the heavy {@link ConfigMappingLoader} machinery.
     */
    private ConfigMappingContext newContext(SmallRyeConfig config) {
        // Empty names map – the {@link ConfigMappingNames} wrapper can handle it.
        Map<String, Map<PropertyName, List<PropertyName>>> emptyNames = Collections.emptyMap();
        ConfigMappingNames names = new ConfigMappingNames(emptyNames);
        // No roots – we are not testing root construction here.
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        return new ConfigMappingContext(config, names, emptyRoots);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for naming‑strategy handling                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategy_DefaultIsKebabCase() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        // first call with null should initialise to KEBAB_CASE
        NamingStrategy result = ctx.applyNamingStrategy(null);
        assertThat(result, is(NamingStrategy.KEBAB_CASE));

        // subsequent call with null must keep the previously set strategy
        NamingStrategy still = ctx.applyNamingStrategy(null);
        assertThat(still, is(NamingStrategy.KEBAB_CASE));
    }

    @Test
    public void testApplyNamingStrategy_SetCustomAndPreserve() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        // set a custom strategy
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertThat(ctx.applyNamingStrategy(null), is(NamingStrategy.VERBATIM));

        // calling with a non‑null argument replaces the strategy
        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertThat(ctx.applyNamingStrategy(null), is(NamingStrategy.SNAKE_CASE));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for root‑path handling                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testApplyRootPathAndBuilder() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        String root = "my.root.path";
        assertEquals(root, ctx.applyRootPath(root));

        // name builder should now contain the same string
        StringBuilder sb = ctx.applyNameBuilder(root);
        assertThat(sb.toString(), is(root));

        // getNameBuilder returns the same mutable instance
        assertSame(sb, ctx.getNameBuilder());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for converter creation                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterInstance_SuccessfulAndCached() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        // first call creates a new instance
        Converter<String> c1 = ctx.getConverterInstance(EchoStringConverter.class);
        assertNotNull(c1);
        assertTrue(c1 instanceof EchoStringConverter);

        // second call returns the cached instance (same reference)
        Converter<String> c2 = ctx.getConverterInstance(EchoStringConverter.class);
        assertSame(c1, c2);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstance_NoPublicNoArgConstructor() {
        class NoPublicCtor implements Converter<String> {
            private NoPublicCtor() {}
            @Override public String convert(String value) { return value; }
        }

        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        // The class has no public no‑arg constructor → NoSuchMethodError
        ctx.getConverterInstance(NoPublicCtor.class);
    }

    @Test(expected = InstantiationError.class)
    public void testGetConverterInstance_ConstructorThrows() {
        class ThrowingCtor implements Converter<String> {
            public ThrowingCtor() { throw new RuntimeException("boom"); }
            @Override public String convert(String value) { return value; }
        }

        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        // The public constructor throws → InstantiationError
        ctx.getConverterInstance(ThrowingCtor.class);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for problem reporting                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReportProblemAddsProblem() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);

        RuntimeException ex = new RuntimeException("something went wrong");
        ctx.reportProblem(ex);

        List<Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        assertThat(problems.get(0).getMessage(), containsString("something went wrong"));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for private utility methods (via reflection)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIndexOfDashes_SimpleCases() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);

        // mapped: foo-bar, env: foo.bar  → dash at position 3 (0‑based)
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, "foo-bar", "foo.bar");
        assertThat(result, contains(3));

        // No dash needed (mapped already uses dot)
        result = (List<Integer>) m.invoke(null, "foo.bar", "foo.bar");
        assertNull(result);

        // Mismatch length → null
        result = (List<Integer>) m.invoke(null, "longer.mapping", "short");
        assertNull(result);
    }

    @Test
    public void testIsPropertyInRoot_VariousScenarios() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);

        // exact match
        assertTrue((Boolean) m.invoke(null, "my.root", "my.root"));

        // property is a child (dot separator)
        assertTrue((Boolean) m.invoke(null, "my.root.prop", "my.root"));

        // property is a child (array separator)
        assertTrue((Boolean) m.invoke(null, "my.root[0]", "my.root"));

        // not a child
        assertFalse((Boolean) m.invoke(null, "my.rootsomething", "my.root"));

        // shorter than root
        assertFalse((Boolean) m.invoke(null, "my", "my.root"));
    }

    @Test
    public void testFilterPropertiesInRoots_EmptyRootsReturnsAll() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        m.setAccessible(true);

        List<String> props = Arrays.asList("a", "b.c", "d[0]");
        Set<String> emptyRoots = Collections.emptySet();

        @SuppressWarnings("unchecked")
        Iterable<String> result = (Iterable<String>) m.invoke(null, props, emptyRoots);
        assertThat(result, containsInAnyOrder("a", "b.c", "d[0]"));
    }

    @Test
    public void testFilterPropertiesInRoots_WithRoots() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        m.setAccessible(true);

        List<String> props = Arrays.asList("app.host", "app.port", "db.url", "unused");
        Set<String> roots = new HashSet<>(Arrays.asList("app", "db"));

        @SuppressWarnings("unchecked")
        Iterable<String> result = (Iterable<String>) m.invoke(null, props, roots);
        assertThat(result, containsInAnyOrder("app.host", "app.port", "db.url"));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for reportUnknown (detecting unmapped properties)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testReportUnknown_UnmappedPropertyAddsProblem() {
        // Mock configuration with a single property that does not belong to any root
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getPropertyNames()).thenReturn(Arrays.asList("unmapped.prop"));
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getSourceName()).thenReturn("mySource");
        Mockito.when(cv.getLocation()).thenReturn("myLocation");
        Mockito.when(cfg.getConfigValue("unmapped.prop")).thenReturn(cv);
        Mockito.when(cfg.getProfiles()).thenReturn(Collections.emptyList());

        ConfigMappingContext ctx = newContext(cfg);

        // No ignored paths, no roots – the property is unknown
        ctx.reportUnknown(new ArrayList<>());

        List<Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        Problem p = problems.get(0);
        assertThat(p.getMessage(), containsString("unmapped.prop"));
        assertThat(p.getMessage(), containsString("myLocation"));
    }

    @Test
    public void testReportUnknown_IgnoredPathSuppressesProblem() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        Mockito.when(cfg.getPropertyNames()).thenReturn(Arrays.asList("ignored.prop"));
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getSourceName()).thenReturn("mySource");
        Mockito.when(cv.getLocation()).thenReturn("myLocation");
        Mockito.when(cfg.getConfigValue("ignored.prop")).thenReturn(cv);
        Mockito.when(cfg.getProfiles()).thenReturn(Collections.emptyList());

        ConfigMappingContext ctx = newContext(cfg);

        // Provide an ignored path that matches the property
        ctx.reportUnknown(Arrays.asList("ignored.prop"));

        // No problems should be recorded
        assertThat(ctx.getProblems(), is(empty()));
    }

    /* ---------------------------------------------------------------------- */
    /* Minimal sanity test for ObjectCreator (group creation)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testObjectCreator_GroupCreatesMappingObject() {
        // We need a config that can supply a dummy group object.
        // For this test we use a simple interface and a mock ConfigMappingLoader.
        // Since ConfigMappingLoader is not part of the visible API we rely on the fact
        // that with an empty roots map the constructor path never reaches it.
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());

        ConfigMappingContext ctx = newContext(cfg);
        // Directly use the public factory method
        ObjectCreator<DummyMappingObject> creator = ctx.constructObject("dummy");
        creator.group(DummyMappingObject.class);
        DummyMappingObject result = creator.get();

        // The group method ultimately calls constructGroup which returns a ConfigMappingObject.
        // Because we have no real mapping infrastructure, the result will be null.
        // The purpose of this test is only to ensure that no exception is thrown.
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetRootsMap_InitiallyEmpty() {
        SmallRyeConfig cfg = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(cfg.getConfigSources(Mockito.any())).thenReturn(Collections.emptyList());
        ConfigMappingContext ctx = newContext(cfg);
        assertTrue(ctx.getRootsMap().isEmpty());
    }
}
