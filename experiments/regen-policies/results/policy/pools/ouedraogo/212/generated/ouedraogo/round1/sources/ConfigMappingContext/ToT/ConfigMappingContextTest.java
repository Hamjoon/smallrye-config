package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigMappingContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>state‑changing helpers (applyPrefix, applyNamingStrategy, applyBeanStyleGetters)</li>
 *   <li>derived functions (propertyName, getNameBuilder)</li>
 *   <li>problem reporting utilities (reportProblem, getProblems)</li>
 *   <li>converter instantiation & caching (getConverterInstance)</li>
 *   <li>static utility methods (indexOfDashes, isPropertyInRoot)</li>
 *   <li>basic mapping container exposure (getMappings)</li>
 * </ul>
 *
 * The {@link SmallRyeConfig} and {@link MappingBuilder} collaborators are mocked with Mockito
 * so that the {@link ConfigMappingContext} constructor can be exercised without touching the
 * heavy configuration machinery.
 */
public class ConfigMappingContextTest {

    // -------------------------------------------------------------------------
    // Helper converter implementations used by the getConverterInstance tests
    // -------------------------------------------------------------------------

    /** Simple converter that just returns the supplied value. */
    public static class SimpleStringConverter implements Converter<String> {
        public SimpleStringConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter whose constructor throws a RuntimeException wrapped in an InvocationTargetException. */
    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new RuntimeException("boom");
        }
        @Override public String convert(String value) { return value; }
    }

    /** Converter with a private no‑arg constructor – leads to IllegalAccessError. */
    public static class PrivateConstructorConverter implements Converter<String> {
        private PrivateConstructorConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter that has no no‑arg constructor – leads to NoSuchMethodError. */
    public static class NoDefaultConstructorConverter implements Converter<String> {
        public NoDefaultConstructorConverter(String dummy) {}
        @Override public String convert(String value) { return value; }
    }

    // -------------------------------------------------------------------------
    // Boilerplate to create a ConfigMappingContext with minimal viable mocks
    // -------------------------------------------------------------------------

    private ConfigMappingContext createContext() {
        // Mock SmallRyeConfig – only the methods used in the constructor need stubbing.
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        // EnvConfigSource handling – we simply return an empty list so that matchPropertiesWithEnv does nothing.
        when(config.getConfigSources(eq(EnvConfigSource.class))).thenReturn(Collections.emptyList());

        // Mock MappingBuilder – no mappings, no instances, no ignored paths.
        MappingBuilder builder = mock(MappingBuilder.class);
        when(builder.getMappings()).thenReturn(Collections.emptySet());
        when(builder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(builder.getIgnoredPaths()).thenReturn(Collections.emptySet());

        return new ConfigMappingContext(config, builder);
    }

    // -------------------------------------------------------------------------
    // Tests for the simple state‑changing helpers
    // -------------------------------------------------------------------------

    @Test
    public void testApplyPrefixChangesNameBuilder() {
        ConfigMappingContext ctx = createContext();
        ctx.applyPrefix("my.prefix");
        assertThat(ctx.getNameBuilder().toString(), is("my.prefix"));
        // applying a second prefix should replace the previous content
        ctx.applyPrefix("new");
        assertThat(ctx.getNameBuilder().toString(), is("new"));
    }

    @Test
    public void testApplyNamingStrategyUpdatesStrategy() {
        ConfigMappingContext ctx = createContext();
        // default is KEBAB_CASE
        assertThat(ctx.propertyName(), is(NamingStrategy.KEBAB_CASE));

        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertThat(ctx.propertyName(), is(NamingStrategy.SNAKE_CASE));
    }

    @Test
    public void testApplyBeanStyleGettersToggle() {
        ConfigMappingContext ctx = createContext();
        // default is false
        assertFalse(getPrivateBooleanField(ctx, "beanStyleGetters"));

        ctx.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getPrivateBooleanField(ctx, "beanStyleGetters"));

        ctx.applyBeanStyleGetters(Boolean.FALSE);
        assertFalse(getPrivateBooleanField(ctx, "beanStyleGetters"));
    }

    // -------------------------------------------------------------------------
    // Tests for propertyName() – both bean‑style and plain strategies
    // -------------------------------------------------------------------------

    @Test
    public void testPropertyNamePlainStrategy() {
        ConfigMappingContext ctx = createContext();
        ctx.applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        ctx.applyBeanStyleGetters(Boolean.FALSE);

        Function<String, String> fn = ctx.propertyName();
        // KEBAB_CASE converts camelCase to kebab‑case; "myValue" -> "my-value"
        assertThat(fn.apply("myValue"), is("my-value"));
    }

    @Test
    public void testPropertyNameBeanStyleCombined() {
        ConfigMappingContext ctx = createContext();
        ctx.applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        ctx.applyBeanStyleGetters(Boolean.TRUE);

        Function<String, String> fn = ctx.propertyName();
        // "getFooBar" -> bean style => "fooBar" -> kebab => "foo-bar"
        assertThat(fn.apply("getFooBar"), is("foo-bar"));
        // "isReady" -> bean style => "ready" -> kebab => "ready"
        assertThat(fn.apply("isReady"), is("ready"));
    }

    // -------------------------------------------------------------------------
    // Tests for problem reporting utilities
    // -------------------------------------------------------------------------

    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = createContext();
        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<ConfigValidationException.Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        assertThat(problems.get(0).getMessage(), containsString("boom"));
    }

    // -------------------------------------------------------------------------
    // Tests for getConverterInstance – success & failure modes
    // -------------------------------------------------------------------------

    @Test
    public void testGetConverterInstanceCachesInstances() {
        ConfigMappingContext ctx = createContext();

        Converter<String> first = ctx.getConverterInstance(SimpleStringConverter.class);
        Converter<String> second = ctx.getConverterInstance(SimpleStringConverter.class);

        assertSame(first, second);
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstancePrivateConstructor() {
        ConfigMappingContext ctx = createContext();
        ctx.getConverterInstance(PrivateConstructorConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoDefaultConstructor() {
        ConfigMappingContext ctx = createContext();
        ctx.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    @Test
    public void testGetConverterInstanceConstructorThrowsRuntimeException() {
        ConfigMappingContext ctx = createContext();
        try {
            ctx.getConverterInstance(ThrowingConstructorConverter.class);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The original cause from the constructor should be propagated
            assertThat(e.getMessage(), is("boom"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for static utility methods
    // -------------------------------------------------------------------------

    @Test
    public void testIndexOfDashesSimpleDashMatch() {
        List<Integer> result = ConfigMappingContext.indexOfDashes("foo-bar", "foo.bar");
        assertThat(result, contains(3)); // the '.' in the env property at index 3 should be replaced with '-'
    }

    @Test
    public void testIndexOfDashesNoMatchReturnsNull() {
        List<Integer> result = ConfigMappingContext.indexOfDashes("foo.bar", "foo.bar.baz");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashesMappedLongerThanEnvReturnsNull() {
        List<Integer> result = ConfigMappingContext.indexOfDashes("very.long.property", "short");
        assertNull(result);
    }

    @Test
    public void testIsPropertyInRootExactMatch() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("my.prop", "my.prop"));
    }

    @Test
    public void testIsPropertyInRootWithDotSeparator() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("my.prop.extra", "my.prop"));
    }

    @Test
    public void testIsPropertyInRootWithArraySeparator() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("my.prop[0].value", "my.prop"));
    }

    @Test
    public void testIsPropertyInRootNegativeCases() {
        assertFalse(ConfigMappingContext.isPropertyInRoot("my.propX", "my.prop"));
        assertFalse(ConfigMappingContext.isPropertyInRoot("my", "my.prop"));
    }

    // -------------------------------------------------------------------------
    // Tests for mapping container exposure
    // -------------------------------------------------------------------------

    @Test
    public void testGetMappingsInitiallyEmpty() {
        ConfigMappingContext ctx = createContext();
        assertTrue(ctx.getMappings().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Utility – reflection helper to read the private boolean field “beanStyleGetters”
    // -------------------------------------------------------------------------

    private static boolean getPrivateBooleanField(ConfigMappingContext ctx, String fieldName) {
        try {
            java.lang.reflect.Field f = ConfigMappingContext.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getBoolean(ctx);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
