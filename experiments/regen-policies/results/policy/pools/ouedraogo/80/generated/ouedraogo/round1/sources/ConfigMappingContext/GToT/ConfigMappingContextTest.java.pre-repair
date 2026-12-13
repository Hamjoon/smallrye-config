package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* -------------------------------------------------
     * Helper converter implementations for edge‑case tests
     * ------------------------------------------------- */

    // Simple converter with a public no‑arg constructor – the happy path
    public static class SimpleStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter with a private no‑arg constructor – should trigger IllegalAccessError
    public static class PrivateConstructorConverter implements Converter<String> {
        private PrivateConstructorConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter whose constructor throws a runtime exception – should be re‑thrown
    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new RuntimeException("Constructor failure");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /* -------------------------------------------------
     * Utility method to create a bare ConfigMappingContext
     * ------------------------------------------------- */
    private ConfigMappingContext createContext() {
        // SmallRyeConfig has a public no‑arg constructor in the library
        SmallRyeConfig config = new SmallRyeConfig();
        Map<Class<?>, Set<String>> roots = new HashMap<>();
        return new ConfigMappingContext(config, roots);
    }

    /* -------------------------------------------------
     * Tests for applyNamingStrategy
     * ------------------------------------------------- */
    @Test
    public void testApplyNamingStrategy_DefaultWhenNullAndUnset() {
        ConfigMappingContext ctx = createContext();
        // First call with null – should set default KEBAB_CASE
        NamingStrategy result = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, result);
        // Subsequent call with null – should keep the previously set strategy
        NamingStrategy again = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, again);
    }

    @Test
    public void testApplyNamingStrategy_ExplicitSetting() {
        ConfigMappingContext ctx = createContext();
        NamingStrategy set = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, set);
        // Changing to another strategy
        NamingStrategy changed = ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertEquals(NamingStrategy.VERBATIM, changed);
    }

    /* -------------------------------------------------
     * Tests for applyRootPath and applyNameBuilder
     * ------------------------------------------------- */
    @Test
    public void testApplyRootPath_ReturnsSameString() {
        ConfigMappingContext ctx = createContext();
        String path = "my.root.path";
        assertEquals(path, ctx.applyRootPath(path));
    }

    @Test
    public void testApplyNameBuilder_UpdatesBuilderContent() {
        ConfigMappingContext ctx = createContext();
        String path = "some.root";
        ctx.applyNameBuilder(path);
        assertEquals(path, ctx.getNameBuilder().toString());
        // Verify that subsequent call replaces the previous content
        String newPath = "another.root";
        ctx.applyNameBuilder(newPath);
        assertEquals(newPath, ctx.getNameBuilder().toString());
    }

    /* -------------------------------------------------
     * Tests for getNameBuilder accessor
     * ------------------------------------------------- */
    @Test
    public void testGetNameBuilder_ReturnsSameInstance() {
        ConfigMappingContext ctx = createContext();
        StringBuilder sb1 = ctx.getNameBuilder();
        StringBuilder sb2 = ctx.getNameBuilder();
        assertSame(sb1, sb2);
    }

    /* -------------------------------------------------
     * Tests for reportProblem and getProblems
     * ------------------------------------------------- */
    @Test
    public void testReportProblem_AddsProblemToList() {
        ConfigMappingContext ctx = createContext();
        RuntimeException ex = new IllegalArgumentException("bad argument");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("bad argument"));
    }

    /* -------------------------------------------------
     * Tests for getConverterInstance – happy path and caching
     * ------------------------------------------------- */
    @Test
    public void testGetConverterInstance_ReturnsInstanceAndCachesIt() {
        ConfigMappingContext ctx = createContext();

        // First call – instance is created
        Converter<String> conv1 = ctx.getConverterInstance(SimpleStringConverter.class);
        assertNotNull(conv1);
        assertTrue(conv1 instanceof SimpleStringConverter);

        // Second call – should return the same cached instance
        Converter<String> conv2 = ctx.getConverterInstance(SimpleStringConverter.class);
        assertSame(conv1, conv2);
    }

    /* -------------------------------------------------
     * Tests for getConverterInstance – edge cases
     * ------------------------------------------------- */
    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstance_PrivateConstructorThrowsIllegalAccessError() {
        ConfigMappingContext ctx = createContext();
        ctx.getConverterInstance(PrivateConstructorConverter.class);
    }

    @Test
    public void testGetConverterInstance_ConstructorThrowsRuntimeException() {
        ConfigMappingContext ctx = createContext();
        try {
            ctx.getConverterInstance(ThrowingConstructorConverter.class);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException e) {
            // The original cause from the constructor should be re‑thrown
            assertEquals("Constructor failure", e.getMessage());
        }
    }

    /* -------------------------------------------------
     * Tests for ObjectCreator – simple value extraction
     * ------------------------------------------------- */
    @Test
    public void testObjectCreator_ValueRetrieval() {
        // Prepare a SmallRyeConfig that knows how to convert a simple property
        SmallRyeConfig config = new SmallRyeConfig();
        // Manually set a property in the underlying config source – for the purpose of this test we
        // rely on the fact that SmallRyeConfig can be constructed empty; we therefore add a dummy
        // ConfigSource that returns the needed value.
        // Since we cannot add a real ConfigSource without using the library internals,
        // we will use the built‑in API to set a default value via system properties:
        System.setProperty("test.value", "hello");

        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());
        ObjectCreator<String> creator = ctx.constructObject("test.value");
        creator.value(String.class, null);
        String result = creator.get();
        assertEquals("hello", result);
        // Clean up the system property
        System.clearProperty("test.value");
    }

    /* -------------------------------------------------
     * Tests for ObjectCreator – map with default supplier
     * ------------------------------------------------- */
    @Test
    public void testObjectCreator_MapWithDefaultSupplier() {
        // Prepare a config that contains no entries for the map – we only test that the default supplier is used
        SmallRyeConfig config = new SmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());

        // Use a dummy key type (String) and a dummy value type (SimpleStringConverter) with a supplier that returns a constant
        ObjectCreator<Map<String, String>> creator = ctx.constructObject("dummy.map");
        creator.map(String.class, SimpleStringConverter.class, "defaultKey", () -> "defaultValue");
        Map<String, String> map = creator.get();

        // The map should contain the default entry
        assertEquals(1, map.size());
        assertEquals("defaultValue", map.get("defaultKey"));
    }
}
