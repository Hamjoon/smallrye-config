package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorFactory;


import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper dummy implementations used throughout the tests
     * ---------------------------------------------------------------------- */

    /** Simple ConfigSource implementation – just a name holder. */
    static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /** Simple ConfigSourceProvider returning a single DummyConfigSource. */
    static class DummyConfigSourceProvider implements ConfigSourceProvider {
        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return Collections.singletonList(new DummyConfigSource("provided", 100));
        }
    }

    /** Simple ConfigSourceFactory that returns a DummyConfigSource. */
    static class DummyConfigSourceFactory implements ConfigSourceFactory {
        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singletonList(new DummyConfigSource("factory", 200));
        }
    }

    /** Simple ConfigSourceInterceptor that just forwards calls. */
    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

    /** Simple ConfigSourceInterceptorFactory that creates DummyInterceptor. */
    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    /** Simple SecretKeysHandler that returns the input unchanged. */
    static class DummySecretKeysHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return secret;
        }

        @Override
        public String getName() {
            return "dummy";
        }
    }

    /** Simple SecretKeysHandlerFactory that creates DummySecretKeysHandler. */
    static class DummySecretKeysHandlerFactory implements SecretKeysHandlerFactory {
        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new DummySecretKeysHandler();
        }

        @Override
        public String getName() {
            return "dummyFactory";
        }
    }

    /** Simple Converter that trims strings. */
    static class TrimConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value == null ? null : value.trim();
        }
    }

    /** Converter with explicit @Priority annotation. */
    @Priority(250)
    static class PriorityConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /** Simple Customizer that adds a marker source when invoked. */
    static class MarkerCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final String markerName;

        MarkerCustomizer(String markerName) {
            this.markerName = markerName;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            builder.withSources(new DummyConfigSource(markerName, 999));
        }

        @Override
        public int priority() {
            return 0;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Basic fluent‑API tests (state mutation & getters)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddDiscoveredFlagsFluent() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDiscoveredCustomizers()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .addDiscoveredSecretKeysHandlers()
                .addDiscoveredValidator()
                .addDefaultSources()
                .addSystemSources()
                .addPropertiesSources()
                .addDefaultInterceptors();

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testSetAddFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDiscoveredCustomizers(true)
                .setAddDiscoveredSources(true)
                .setAddDiscoveredConverters(true)
                .setAddDiscoveredInterceptors(true)
                .setAddDiscoveredSecretKeysHandlers(true)
                .setAddDiscoveredValidator(true)
                .setAddDefaultSources(true)
                .setAddSystemSources(true)
                .setAddPropertiesSources(true)
                .setAddDefaultInterceptors(true);

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testWithSourcesVarargsAndCollection() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyConfigSource src1 = new DummyConfigSource("src1", 10);
        DummyConfigSource src2 = new DummyConfigSource("src2", 20);
        builder.withSources(src1, src2);
        assertEquals(2, builder.getSources().size());

        List<ConfigSource> list = Arrays.asList(
                new DummyConfigSource("src3", 30),
                new DummyConfigSource("src4", 40));
        builder.withSources(list);
        assertEquals(4, builder.getSources().size());
    }

    @Test
    public void testWithSourcesProviderAndFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // provider
        builder.withSources(new DummyConfigSourceProvider());
        assertEquals(1, builder.getSourceProviders().size());

        // factory varargs
        builder.withSources(new DummyConfigSourceFactory(), new DummyConfigSourceFactory());
        assertEquals(2, builder.getSources().size());
        // both factories should have produced ConfigurableConfigSource instances
        for (Object src : builder.getSources()) {
            assertTrue(src.getClass().getSimpleName().contains("Configurable"));
        }
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withInterceptors(new DummyInterceptor(), new DummyInterceptor());
        assertEquals(2, builder.getInterceptors().size());

        builder.withInterceptorFactories(new DummyInterceptorFactory(), new DummyInterceptorFactory());
        assertEquals(4, builder.getInterceptors().size());
    }

    @Test
    public void testWithSecretHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeysHandlers(new DummySecretKeysHandler());
        assertEquals(1, builder.secretKeysHandlers.size());

        builder.withSecretKeyHandlerFactories(new DummySecretKeysHandlerFactory());
        assertEquals(2, builder.secretKeysHandlers.size());
    }

    @Test
    public void testWithProfileAndProfilesAddsDefaultInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertEquals(Arrays.asList("dev", "test", "prod"), builder.getProfiles());
    }

    @Test
    public void testWithSecretKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeys("key1", "key2");
        assertTrue(builder.secretKeys.contains("key1"));
        assertTrue(builder.secretKeys.contains("key2"));
    }

    @Test
    public void testWithDefaultValueAndValuesMap() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("a", "1");
        builder.withDefaultValues(Map.of("b", "2", "c", "3"));

        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("1", defaults.get("a"));
        assertEquals("2", defaults.get("b"));
        assertEquals("3", defaults.get("c"));
    }

    @Test
    public void testWithValidatorAndGetter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigValidator validator = new ConfigValidator() {
            @Override
            public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
                // no‑op
            }

            @Override
            public ConfigValidator EMPTY = this;
        };
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testWithCustomizersExecutedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withCustomizers(new MarkerCustomizer("customMarker"));

        // Build should invoke the customizer, adding the marker source
        SmallRyeConfig config = builder.build();
        boolean found = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("customMarker".equals(cs.getName())) {
                found = true;
                break;
            }
        }
        assertTrue("Custom marker source should be present after build()", found);
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for static converter handling utilities
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddConverterReplacesHigherPriority() {
        Map<Type, ConverterWithPriority> map = new HashMap<>();

        // first converter – lower priority (default 100)
        Converter<String> low = new TrimConverter();
        SmallRyeConfigBuilder.addConverter(String.class, low, map);
        assertEquals(100, map.get(String.class).priority);
        assertSame(low, map.get(String.class).converter);

        // second converter – higher priority (250 from annotation)
        Converter<Integer> high = new PriorityConverter();
        SmallRyeConfigBuilder.addConverter(Integer.class, high, map);
        // ensure that the map now contains Integer.class entry with priority 250
        assertEquals(250, map.get(Integer.class).priority);
        assertSame(high, map.get(Integer.class).converter);
    }

    @Test
    public void testAddConverterDoesNotReplaceWhenLowerPriority() {
        Map<Type, ConverterWithPriority> map = new HashMap<>();

        // high priority first
        Converter<Integer> high = new PriorityConverter();
        SmallRyeConfigBuilder.addConverter(Integer.class, high, map);
        assertEquals(250, map.get(Integer.class).priority);

        // low priority second (using a plain Converter without @Priority)
        Converter<Integer> low = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value) + 1;
            }
        };
        SmallRyeConfigBuilder.addConverter(Integer.class, low, map);
        // priority should remain 250 and instance unchanged
        assertEquals(250, map.get(Integer.class).priority);
        assertSame(high, map.get(Integer.class).converter);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testWithConvertersThrowsWhenUnableToDetermineType() {
        // A converter whose generic type cannot be resolved will cause
        // ConfigMessages.msg.unableToAddConverter to be thrown.
        // We simulate this by creating an anonymous class without generic info.
        Converter<?> ambiguous = new Converter<Object>() {
            @Override
            public Object convert(String value) {
                return value;
            }
        };
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverters(new Converter[]{ambiguous});
    }

    @Test
    public void testGetValidatorWhenNoDiscoveredValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // default flag is false → should return the EMPTY validator
        assertSame(ConfigValidator.EMPTY, builder.getValidator());
    }

    @Test
    public void testGetValidatorWhenDiscoveredFlagSetButNoService() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDiscoveredValidator(true);
        // No ConfigValidator service is present in the test classpath,
        // so the builder should still fall back to EMPTY.
        assertSame(ConfigValidator.EMPTY, builder.getValidator());
    }

    @Test
    public void testWithConverterAddsToMap() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withConverter(String.class, 150, new TrimConverter());

        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class));
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(String.class);
        assertEquals(150, cwp.priority);
        assertTrue(cwp.converter instanceof TrimConverter);
    }

    @Test
    public void testWithConverterOverridesHigherPriorityOnly() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // first with high priority
        builder.withConverter(Integer.class, 300, new PriorityConverter());

        // second with lower priority – should NOT replace the existing entry
        builder.withConverter(Integer.class, 200, new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value) * 2;
            }
        });

        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(Integer.class);
        assertEquals(300, cwp.priority);
        // the stored converter must be the original PriorityConverter
        assertTrue(cwp.converter instanceof PriorityConverter);
    }

    @Test
    public void testClassLoaderMutation() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader original = builder.getClassLoader();

        ClassLoader custom = new ClassLoader() {
        };
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
        assertNotSame(original, builder.getClassLoader());
    }

    @Test
    public void testMappingBuilderIgnoresPathAndStoresMapping() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MappingBuilder mb = builder.getMappingsBuilder();

        // Use a simple interface as a dummy mapping class.
        interface DummyMapping {
        }

        // The mapping method expects a Class and a prefix.
        mb.mapping(DummyMapping.class, "dummy.prefix");

        // Verify that the mapping is stored under the implementation class.
        assertTrue(mb.getMappings().containsKey(DummyMapping.class));
        Set<String> prefixes = mb.getMappings().get(DummyMapping.class);
        assertTrue(prefixes.contains("dummy.prefix"));
    }

    @Test
    public void testIgnoredPathInMappingBuilder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MappingBuilder mb = builder.getMappingsBuilder();

        mb.ignoredPath("ignored.*");
        assertTrue(mb.getIgnoredPaths().contains("ignored.*"));
    }
}
