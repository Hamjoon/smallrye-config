package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /**
     * Helper to create a minimal {@link SmallRyeConfig} mock that satisfies the constructor of
     * {@link ConfigMappingContext}. The mock returns empty config‑sources and empty property names,
     * and provides a simple identity {@link Converter} for {@code String.class}.
     */
    private SmallRyeConfig createMockConfig() {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // matchPropertiesWithEnv iterates over config.getConfigSources(EnvConfigSource.class)
        // and config.getPropertyNames(). Return empty collections for both.
        Mockito.when(config.getConfigSources(Mockito.any(Class.class)))
                .thenReturn(Collections.emptyList());
        Mockito.when(config.getPropertyNames())
                .thenReturn(Collections.emptySet());

        // value() may call config.requireConverter(String.class)
        Converter<String> identityStringConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };
        Mockito.when(config.requireConverter(String.class))
                .thenReturn(identityStringConverter);

        // getValue for a known property used in ObjectCreator tests
        Mockito.when(config.getValue(Mockito.eq("my.prop"), Mockito.any()))
                .thenAnswer(invocation -> {
                    Converter<String> conv = invocation.getArgument(1);
                    return conv.convert("myValue");
                });

        return config;
    }

    @Test
    public void testApplyNamingStrategyDefaultsAndOverride() {
        SmallRyeConfig config = createMockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // No naming strategy set yet – default should be KEBAB_CASE
        NamingStrategy defaultStrategy = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, defaultStrategy);

        // Override with a different strategy
        NamingStrategy snake = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, snake);

        // Passing null again must keep the previously set strategy
        NamingStrategy stillSnake = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.SNAKE_CASE, stillSnake);
    }

    @Test
    public void testApplyRootPathAndNameBuilder() {
        SmallRyeConfig config = createMockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        String root = "my.root";
        assertEquals(root, ctx.applyRootPath(root));

        // applyNameBuilder should replace the content of the internal StringBuilder
        StringBuilder sb = ctx.applyNameBuilder(root);
        assertEquals(root, sb.toString());

        // Subsequent call with a different root should replace the previous content
        String otherRoot = "other.root";
        ctx.applyNameBuilder(otherRoot);
        assertEquals(otherRoot, ctx.getNameBuilder().toString());
    }

    @Test
    public void testReportProblemCollectsProblems() {
        SmallRyeConfig config = createMockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);

        List<Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        assertEquals("java.lang.RuntimeException: boom", problems.get(0).getMessage());
    }

    @Test
    public void testIndexOfDashesSimpleCases() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        method.setAccessible(true);

        // No dash in mapped name – should return null
        assertNull(method.invoke(null, "foo.bar", "foo.bar"));

        // Mapped name contains a dash, env uses a dot – dash position should be reported
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(null, "foo-bar", "foo.bar");
        assertThat(result, contains(3)); // position of the dash in the env string

        // Mapped name longer than env – returns null
        assertNull(method.invoke(null, "very.long.mapped.name", "short"));
    }

    @Test
    public void testIndexOfDashesWithWildcardAndCollection() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        method.setAccessible(true);

        // Wildcard '*' – algorithm should skip over a segment and return null for dash detection
        assertNull(method.invoke(null, "foo.*.baz", "foo.bar.baz"));

        // Collection notation – should correctly ignore brackets and return null when no dash needed
        assertNull(method.invoke(null, "list[0].name", "list[0].name"));
    }

    @Test
    public void testIsPropertyInRootScenarios() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        method.setAccessible(true);

        // Exact match
        assertTrue((Boolean) method.invoke(null, "foo", "foo"));

        // Property is a child of the root (dot separator)
        assertTrue((Boolean) method.invoke(null, "foo", "foo.bar"));

        // Property is a child of the root (bracket separator)
        assertTrue((Boolean) method.invoke(null, "foo", "foo[0]"));

        // Not a child – same prefix but without separator
        assertFalse((Boolean) method.invoke(null, "foo", "foobar"));

        // Empty root matches everything
        assertTrue((Boolean) method.invoke(null, "", "any.property"));
    }

    @Test
    public void testFilterPropertiesInRoots() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        method.setAccessible(true);

        List<String> allProps = Arrays.asList("a.prop", "b.prop.sub", "c", "d.e.f");
        Set<String> roots = new HashSet<>(Arrays.asList("b", "d.e"));

        @SuppressWarnings("unchecked")
        Iterable<String> filtered = (Iterable<String>) method.invoke(null, allProps, roots);
        List<String> result = new ArrayList<>();
        filtered.forEach(result::add);

        // Only properties that belong to the specified roots should be present
        assertThat(result, containsInAnyOrder("b.prop.sub", "d.e.f"));
    }

    @Test
    public void testObjectCreatorValueAddsUsedPropertyAndReturnsValue() {
        SmallRyeConfig config = createMockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // Create an ObjectCreator for a dummy root path
        ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, null); // null means use config.requireConverter

        // Resolve the object
        String result = creator.get();

        // Verify that the value is correctly obtained from the mock config
        assertEquals("myValue", result);

        // The property name should have been recorded in the context's usedProperties set
        // (We reach into the private field via reflection)
        try {
            java.lang.reflect.Field usedPropsField = ConfigMappingContext.class.getDeclaredField("usedProperties");
            usedPropsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> used = (Set<String>) usedPropsField.get(ctx);
            assertTrue(used.contains("my.prop"));
        } catch (Exception e) {
            fail("Failed to inspect usedProperties: " + e);
        }
    }

    @Test
    public void testObjectCreatorOptionalValueHandlesAbsentValue() {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // No value present – getOptionalValue returns empty
        Mockito.when(config.getOptionalValue(Mockito.eq("missing.prop"), Mockito.any()))
                .thenReturn(Optional.empty());

        // Minimal stubs for the other calls performed in the constructor path
        Mockito.when(config.getConfigSources(Mockito.any(Class.class)))
                .thenReturn(Collections.emptyList());
        Mockito.when(config.getPropertyNames())
                .thenReturn(Collections.emptySet());

        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        ObjectCreator<Optional<String>> creator = ctx.constructObject("missing.prop");
        creator.optionalValue(String.class, null);
        Optional<String> opt = creator.get();

        assertFalse(opt.isPresent());

        // Verify that the property name was still recorded as used
        try {
            java.lang.reflect.Field usedPropsField = ConfigMappingContext.class.getDeclaredField("usedProperties");
            usedPropsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> used = (Set<String>) usedPropsField.get(ctx);
            assertTrue(used.contains("missing.prop"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }
}
