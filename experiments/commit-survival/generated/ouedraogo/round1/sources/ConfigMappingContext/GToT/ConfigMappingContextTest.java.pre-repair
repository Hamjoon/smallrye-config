package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

@RunWith(JUnit4.class)
public class ConfigMappingContextTest {

    /** A dummy root type used only for registration tests. */
    public interface DummyRoot extends ConfigMappingObject {
    }

    /** Simple converter that returns the supplied string unchanged. */
    public static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Converter without a no‑arg constructor – used to provoke a NoSuchMethodError. */
    public static class NoDefaultCtorConverter implements Converter<String> {
        public NoDefaultCtorConverter(String dummy) {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Helper to build a {@link ConfigMappingContext} with a mocked {@link SmallRyeConfig}.
     */
    private ConfigMappingContext buildContext() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        // Minimal stubbing required for the tests that use the config
        Mockito.when(mockConfig.requireConverter(Mockito.any())).thenAnswer(invocation -> {
            Class<?> type = invocation.getArgument(0);
            // return a simple identity converter for any type
            return (Converter<?>) (value -> value);
        });
        return new ConfigMappingContext(mockConfig,
                Collections.emptyMap(),
                Collections.emptyMap());
    }

    @Test
    public void testApplyNamingStrategy_DefaultAndCustom() {
        ConfigMappingContext ctx = buildContext();

        // default when null and no strategy set yet
        assertEquals(NamingStrategy.KEBAB_CASE, ctx.applyNamingStrategy(null));

        // set a custom strategy and ensure it is retained
        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, ctx.applyNamingStrategy(null));

        // passing a non‑null strategy overwrites the current one
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertEquals(NamingStrategy.VERBATIM, ctx.applyNamingStrategy(null));
    }

    @Test
    public void testStringBuilderIsShared() {
        ConfigMappingContext ctx = buildContext();
        StringBuilder sb = ctx.getStringBuilder();
        sb.append("hello");
        assertEquals("hello", ctx.getStringBuilder().toString());
    }

    @Test
    public void testGetConverterInstance_CachingAndErrorHandling() {
        ConfigMappingContext ctx = buildContext();

        // First call creates a new instance
        Converter<String> first = ctx.getConverterInstance(DummyConverter.class);
        assertNotNull(first);
        // Second call returns the same cached instance
        Converter<String> second = ctx.getConverterInstance(DummyConverter.class);
        assertSame(first, second);

        // Requesting a converter without a no‑arg constructor should result in NoSuchMethodError
        try {
            ctx.getConverterInstance(NoDefaultCtorConverter.class);
            fail("Expected NoSuchMethodError");
        } catch (NoSuchMethodError expected) {
            // expected
        }
    }

    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = buildContext();
        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals(ex.toString(), problems.get(0).getMessage());
    }

    @Test
    public void testConstructObject_ValueRetrieval() {
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        // Stub the converter request
        Mockito.when(mockConfig.requireConverter(String.class)).thenReturn(new DummyConverter());
        // Stub getValue to return a known string
        Mockito.when(mockConfig.getValue("my.prop", DummyConverter.class)).thenReturn("the-value");

        ConfigMappingContext ctx = new ConfigMappingContext(mockConfig,
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, DummyConverter.class);
        String result = creator.get();

        assertEquals("the-value", result);
    }

    @Test
    public void testFilterPropertiesInRoots_EdgeCases() throws Exception {
        // Use reflection to call the private static method
        Method filterMethod = ConfigMappingContext.class.getDeclaredMethod(
                "filterPropertiesInRoots", Iterable.class, Set.class);
        filterMethod.setAccessible(true);

        List<String> props = Arrays.asList(
                "foo",          // exact match
                "foo.bar",      // dot after root
                "foo[0]",       // bracket after root
                "foobar",       // not a match (no delimiter)
                "bar.foo"       // not a match (different root)
        );
        Set<String> roots = new HashSet<>(Arrays.asList("foo"));

        @SuppressWarnings("unchecked")
        Iterable<String> filtered = (Iterable<String>) filterMethod.invoke(null, props, roots);
        List<String> filteredList = new ArrayList<>();
        filtered.forEach(filteredList::add);

        assertThat(filteredList, containsInAnyOrder("foo", "foo.bar", "foo[0]"));
    }

    @Test
    public void testIsPropertyInRoot_PrivateLogic() throws Exception {
        Method isInRoot = ConfigMappingContext.class.getDeclaredMethod(
                "isPropertyInRoot", String.class, String.class);
        isInRoot.setAccessible(true);

        // Exact match
        assertTrue((Boolean) isInRoot.invoke(null, "my.root", "my.root"));
        // Property shorter than root -> false
        assertFalse((Boolean) isInRoot.invoke(null, "short", "shorter"));
        // Dot delimiter
        assertTrue((Boolean) isInRoot.invoke(null, "my.root.prop", "my.root"));
        // Bracket delimiter
        assertTrue((Boolean) isInRoot.invoke(null, "my.root[0].value", "my.root"));
        // No delimiter after root (should be false)
        assertFalse((Boolean) isInRoot.invoke(null, "my.rootish", "my.root"));
    }

    @Test
    public void testMapWithDefault_Behaviour() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>(42);
        // No explicit entry -> returns default
        assertEquals(Integer.valueOf(42), map.get("missing"));
        // Explicit entry overrides default
        map.put("present", 7);
        assertEquals(Integer.valueOf(7), map.get("present"));
    }

    @Test
    public void testRootRegistrationViaConstructor() {
        // Register a dummy root and verify that the internal map contains the entry (value may be null)
        Map<String, List<Class<?>>> roots = new HashMap<>();
        roots.put("root.path", Collections.singletonList(DummyRoot.class));

        ConfigMappingContext ctx = new ConfigMappingContext(
                Mockito.mock(SmallRyeConfig.class),
                roots,
                Collections.emptyMap());

        Map<Class<?>, Map<String, ConfigMappingObject>> internal = ctx.getRootsMap();
        assertTrue(internal.containsKey(DummyRoot.class));
        assertTrue(internal.get(DummyRoot.class).containsKey("root.path"));
    }
}
