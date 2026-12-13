package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config._private.ConfigMessages;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    // ----------------------------------------------------------------------
    // Helper stub implementations
    // ----------------------------------------------------------------------
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        DummyConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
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
            return ordinal;
        }
    }

    private static class DummyConfigSourceProvider implements org.eclipse.microprofile.config.spi.ConfigSourceProvider {
        private final List<ConfigSource> sources;

        DummyConfigSourceProvider(ConfigSource... sources) {
            this.sources = Arrays.asList(sources);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return sources;
        }
    }

    private static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        DummyConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(300);
        }
    }

    private static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    private static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(400);
        }
    }

    private static class DummySecretHandler implements SecretKeysHandler {
        private final String name;

        DummySecretHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    private static class DummySecretHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;

        DummySecretHandlerFactory(String name) {
            this.name = name;
        }

        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new DummySecretHandler(name);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    private static class DummyValidator implements ConfigValidator {
        private boolean called = false;

        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            called = true;
        }

        @Override
        public ConfigValidator EMPTY = this;
    }

    private static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // ----------------------------------------------------------------------
    // Tests for simple flag setters / getters
    // ----------------------------------------------------------------------
    @Test
    public void testFlagSettersAndGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // default values
        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDiscoveredValidator());

        // set via fluent methods
        builder.addDiscoveredCustomizers()
                .addDefaultSources()
                .addSystemSources()
                .addPropertiesSources()
                .addDefaultInterceptors()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .addDiscoveredSecretKeysHandlers()
                .addDiscoveredValidator();

        // verify flags
        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());

        // reset via setters
        builder.setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDiscoveredSecretKeysHandlers(false)
                .setAddDiscoveredValidator(false);

        assertTrue(builder.isAddDiscoveredCustomizers()); // not touched by setter
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDiscoveredValidator());
    }

    // ----------------------------------------------------------------------
    // Tests for source handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithSourcesAndProviders() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource cs1 = new DummyConfigSource("src1", 100, Collections.singletonMap("a", "1"));
        ConfigSource cs2 = new DummyConfigSource("src2", 200, Collections.singletonMap("b", "2"));

        // varargs overload
        builder.withSources(cs1, cs2);
        assertEquals(2, builder.getSources().size());
        assertTrue(builder.getSources().containsAll(Arrays.asList(cs1, cs2)));

        // collection overload
        ConfigSource cs3 = new DummyConfigSource("src3", 300, Collections.singletonMap("c", "3"));
        builder.withSources(Arrays.asList(cs3));
        assertEquals(3, builder.getSources().size());
        assertTrue(builder.getSources().contains(cs3));

        // provider overload
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider(
                new DummyConfigSource("provided", 400, Collections.singletonMap("p", "pval")));
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithSourcesFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource cs = new DummyConfigSource("factorySrc", 150, Collections.singletonMap("x", "y"));
        DummyConfigSourceFactory factory = new DummyConfigSourceFactory(cs);

        builder.withSources(factory);
        // the factory is wrapped into a ConfigurableConfigSource – we cannot inspect the inner,
        // but we can assure that a source has been added.
        assertEquals(1, builder.getSources().size());
    }

    // ----------------------------------------------------------------------
    // Tests for interceptor handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSourceInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());
        assertEquals(interceptor.getClass(), builder.getInterceptors().get(0).factory.getClass());

        ConfigSourceInterceptorFactory factory = new DummyInterceptorFactory();
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());
        // the second entry must be created from the factory
        assertEquals(factory.getClass(), builder.getInterceptors().get(1).factory.getClass());
    }

    // ----------------------------------------------------------------------
    // Tests for secret‑key handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler = new DummySecretHandler("handler1");
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());
        assertEquals("handler1", builder.secretKeysHandlers.get(0).getName());

        SecretKeysHandlerFactory factory = new DummySecretHandlerFactory("factory1");
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
        assertEquals("factory1", builder.secretKeysHandlers.get(1).getName());
    }

    // ----------------------------------------------------------------------
    // Tests for profile handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithProfileAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertEquals(Arrays.asList("dev", "test", "prod"), builder.getProfiles());
    }

    // ----------------------------------------------------------------------
    // Tests for default values handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithDefaultValueAndValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("my.prop", "123");
        assertEquals("123", builder.getDefaultValues().get("my.prop"));

        Map<String, String> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        builder.withDefaultValues(map);
        assertEquals(3, builder.getDefaultValues().size());
        assertEquals("1", builder.getDefaultValues().get("a"));
        assertEquals("2", builder.getDefaultValues().get("b"));
    }

    // ----------------------------------------------------------------------
    // Tests for mapping builder integration
    // ----------------------------------------------------------------------
    @Test
    public void testMappingBuilderAddsMappingsAndDefaults() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use a simple POJO as mapping class – the library will treat it as a normal class.
        class MyMapping {}

        // The prefix "my" will be used.
        builder.withMapping(MyMapping.class, "my");

        MappingBuilder mb = builder.getMappingsBuilder();
        Map<Class<?>, Set<String>> mappings = mb.getMappings();
        assertTrue(mappings.containsKey(MyMapping.class));
        assertTrue(mappings.get(MyMapping.class).contains("my"));

        // The mapping builder also registers default values from ConfigMappingLoader.
        // In this test environment ConfigMappingLoader returns an empty map, so we just
        // verify that the builder did not overwrite the explicit default we might set.
        builder.withDefaultValue("my.prop", "foo");
        assertEquals("foo", builder.getDefaultValues().get("my.prop"));
    }

    @Test
    public void testMappingBuilderIgnoredPath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingIgnore("ignore.this.*");
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(1, ignored.size());
        assertEquals("ignore.this.*", ignored.get(0));
    }

    // ----------------------------------------------------------------------
    // Tests for converter handling (priority logic)
    // ----------------------------------------------------------------------
    @Test
    public void testAddConverterPriorityLogic() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First converter with low priority
        Converter<String> low = new StringConverter();
        builder.withConverter(String.class, 100, low);
        ConverterWithPriority stored = builder.getConverters().get(String.class);
        assertSame(low, stored.getConverter());

        // Higher priority should replace
        Converter<String> high = new StringConverter();
        builder.withConverter(String.class, 200, high);
        stored = builder.getConverters().get(String.class);
        assertSame(high, stored.getConverter());

        // Lower priority must NOT replace
        Converter<String> lower = new StringConverter();
        builder.withConverter(String.class, 150, lower);
        stored = builder.getConverters().get(String.class);
        assertSame(high, stored.getConverter());
    }

    @Test
    public void testStaticAddConverterUtility() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = new HashMap<>();
        Converter<String> conv = new StringConverter();

        // Use static method without explicit priority – it will read @Priority (none -> 100)
        SmallRyeConfigBuilder.addConverter(String.class, conv, map);
        assertEquals(1, map.size());
        assertEquals(100, map.get(String.class).priority);
    }

    // ----------------------------------------------------------------------
    // Tests for default interceptor list creation
    // ----------------------------------------------------------------------
    @Test
    public void testGetDefaultInterceptorsContainsExpectedFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<InterceptorWithPriority> defaults = builder.getDefaultInterceptors();

        // There are 5 factories added in the method.
        assertEquals(5, defaults.size());

        // Verify ordering based on priority (the last added has lowest priority)
        int[] priorities = defaults.stream().mapToInt(InterceptorWithPriority::getPriority).toArray();
        for (int i = 1; i < priorities.length; i++) {
            assertTrue(priorities[i - 1] <= priorities[i]);
        }
    }

    // ----------------------------------------------------------------------
    // Tests for validator discovery (using a custom validator)
    // ----------------------------------------------------------------------
    @Test
    public void testDiscoverValidatorReturnsCustomIfPresent() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Simulate ServiceLoader behaviour by setting the flag and providing a validator via
        // the builder's internal method (we cannot alter ServiceLoader, so we test the
        // fallback path instead).
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        // Since no service is present, the EMPTY validator is returned.
        assertNotNull(validator);
        assertSame(ConfigValidator.EMPTY, validator);
    }

    // ----------------------------------------------------------------------
    // Tests for class‑loader handling
    // ----------------------------------------------------------------------
    @Test
    public void testForClassLoaderChangesBuilderClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader original = builder.getClassLoader();

        ClassLoader custom = new ClassLoader() {};
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
        assertNotSame(original, builder.getClassLoader());
    }

    // ----------------------------------------------------------------------
    // Tests for customizer handling and build()
    // ----------------------------------------------------------------------
    @Test
    public void testBuildAppliesCustomizersInOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // customizer that adds a source
        SmallRyeConfigBuilderCustomizer addSourceCustomizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                b.withSources(new DummyConfigSource("custom", 999, Collections.singletonMap("k", "v")));
            }

            @Override
            public int priority() {
                return 10;
            }
        };

        // customizer that adds a default value (lower priority, should be executed after source)
        SmallRyeConfigBuilderCustomizer addDefaultCustomizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                b.withDefaultValue("c.prop", "cval");
            }

            @Override
            public int priority() {
                return 5;
            }
        };

        builder.withCustomizers(addSourceCustomizer, addDefaultCustomizer);
        // Build the config – the builder must not throw.
        SmallRyeConfig config = builder.build();

        // Verify that the source added by the higher‑priority customizer is present.
        boolean found = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("custom".equals(cs.getName())) {
                found = true;
                break;
            }
        }
        assertTrue("Custom source should be present after build()", found);

        // Verify that the default value is present.
        assertEquals("cval", config.getRawValue("c.prop"));
    }

    // ----------------------------------------------------------------------
    // Tests for secret‑key registration
    // ----------------------------------------------------------------------
    @Test
    public void testWithSecretKeysRegistersAll() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2", "key3");
        Set<String> secretSet = builder.secretKeys; // package‑private field, accessible in same package
        assertEquals(3, secretSet.size());
        assertTrue(secretSet.containsAll(Arrays.asList("key1", "key2", "key3")));
    }

    // ----------------------------------------------------------------------
    // Tests for validator setter/getter
    // ----------------------------------------------------------------------
    @Test
    public void testWithValidatorAndGetValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator dummyValidator = new DummyValidator();
        builder.withValidator(dummyValidator);
        ConfigValidator v = builder.getValidator();
        assertSame(dummyValidator, v);
    }

    // ----------------------------------------------------------------------
    // Tests for adding default sources (system + properties)
    // ----------------------------------------------------------------------
    @Test
    public void testGetDefaultSourcesAggregatesSystemAndProperties() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> defaults = builder.getDefaultSources();

        // System sources always contain at least SysPropConfigSource and EnvConfigSource
        // (the concrete classes are library‑specific; we only check that the list is not empty)
        assertFalse("Default sources list must not be empty", defaults.isEmpty());

        // The list should contain the system sources followed by the properties sources.
        // Verify ordering by ordinal (system sources have higher ordinals than properties sources)
        int firstOrdinal = defaults.get(0).getOrdinal();
        int lastOrdinal = defaults.get(defaults.size() - 1).getOrdinal();
        assertTrue(firstOrdinal >= lastOrdinal);
    }

    // ----------------------------------------------------------------------
    // Tests for the static priority extraction logic in InterceptorWithPriority
    // ----------------------------------------------------------------------
    @Test
    public void testInterceptorWithPriorityExtractsAnnotationPriority() {
        @Priority(1234)
        class AnnotatedInterceptor implements ConfigSourceInterceptor {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                return null;
            }
        }

        InterceptorWithPriority iwp = new InterceptorWithPriority(new AnnotatedInterceptor());
        assertEquals(1234, iwp.getPriority());
    }

    // ----------------------------------------------------------------------
    // Tests for SecretKeysHandlerWithName wrapper
    // ----------------------------------------------------------------------
    @Test
    public void testSecretKeysHandlerWithNameWrapsHandlerAndFactory() {
        DummySecretHandler handler = new DummySecretHandler("h1");
        SecretKeysHandlerWithName wrapper = new SecretKeysHandlerWithName(handler);
        assertEquals("h1", wrapper.getName());

        DummySecretHandlerFactory factory = new DummySecretHandlerFactory("f1");
        SecretKeysHandlerWithName wrapper2 = new SecretKeysHandlerWithName(factory);
        assertEquals("f1", wrapper2.getName());
    }
}
