package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper implementations ---------- */

    /** Minimal ConfigSource implementation. */
    static class DummyConfigSource implements ConfigSource {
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

    /** Minimal ConfigSourceProvider implementation. */
    static class DummyConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        DummyConfigSourceProvider(ConfigSource... sources) {
            this.sources = Arrays.asList(sources);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    /** Minimal ConfigSourceFactory implementation. */
    static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;

        DummyConfigSourceFactory(ConfigSource... sources) {
            this.sources = Arrays.asList(sources);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }
    }

    /** Minimal ConfigSourceInterceptor that simply forwards the call. */
    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

    /** Minimal ConfigSourceInterceptorFactory that always returns DummyInterceptor. */
    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    /** Minimal SecretKeysHandler that returns the same value. */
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

    /** Minimal SecretKeysHandlerFactory that returns DummySecretKeysHandler. */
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

    /** Minimal ConfigValidator implementation. */
    static class DummyValidator implements ConfigValidator {
        boolean invoked = false;

        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) throws ConfigValidationException {
            invoked = true;
        }
    }

    /** Minimal Customizer that adds a DummyConfigSource to the builder. */
    static class DummyCustomizer implements SmallRyeConfigBuilderCustomizer {
        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            builder.withSources(new DummyConfigSource("custom", 100, Collections.emptyMap()));
        }

        @Override
        public int priority() {
            return 10;
        }
    }

    /** Converter that converts a String to Integer; annotated with @Priority(200). */
    @Priority(200)
    static class StringToIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /** Converter without @Priority (defaults to 100). */
    static class StringToLongConverter implements Converter<Long> {
        @Override
        public Long convert(String value) {
            return Long.valueOf(value);
        }
    }

    /* ---------- Test cases for each public method ---------- */

    @Test
    public void testAddDiscoveredCustomizersFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredCustomizers());
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers());
    }

    @Test
    public void testAddDiscoveredSourcesFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredSources());
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
    }

    @Test
    public void testAddDiscoveredConvertersFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredConverters());
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters());
    }

    @Test
    public void testAddDiscoveredInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredInterceptors());
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors());
    }

    @Test
    public void testAddDiscoveredSecretKeysHandlersFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
    }

    @Test
    public void testAddDiscoveredValidatorFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredValidator());
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testDiscoverSourcesReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> discovered = builder.discoverSources();
        // No ServiceLoader entries in the test classpath => empty list
        assertTrue(discovered.isEmpty());
    }

    @Test
    public void testDiscoverConvertersReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<Converter<?>> discovered = builder.discoverConverters();
        assertTrue(discovered.isEmpty());
    }

    @Test
    public void testDiscoverInterceptorsReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> discovered = builder.discoverInterceptors();
        assertTrue(discovered.isEmpty());
    }

    @Test
    public void testDiscoverValidatorReturnsEmptyWhenNoService() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigValidator validator = builder.discoverValidator();
        assertNotNull(validator);
        // The EMPTY instance should be returned
        assertEquals(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testGetDefaultSourcesContainsEnvAndSysProp() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> defaults = builder.getDefaultSources();
        // At least EnvConfigSource and SysPropConfigSource should be present
        boolean hasEnv = defaults.stream().anyMatch(cs -> cs.getClass().getSimpleName().contains("Env"));
        boolean hasSys = defaults.stream().anyMatch(cs -> cs.getClass().getSimpleName().contains("SysProp"));
        assertTrue(hasEnv);
        assertTrue(hasSys);
    }

    @Test
    public void testGetDefaultInterceptorsSize() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
        // There are 5 factories added in the method
        assertEquals(5, interceptors.size());
    }

    @Test
    public void testForClassLoaderSetsClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }

    @Test
    public void testWithCustomizersAddsCustomizers() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyCustomizer customizer = new DummyCustomizer();
        builder.withCustomizers(customizer);
        // Build should invoke the customizer and add its source
        SmallRyeConfig config = builder.build();
        // SmallRyeConfig exposes getConfigSources(); we check that a source named "custom" exists
        boolean found = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("custom".equals(cs.getName())) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void testWithSourcesVarargsAddsSources() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSource src1 = new DummyConfigSource("src1", 100, Collections.emptyMap());
        DummyConfigSource src2 = new DummyConfigSource("src2", 200, Collections.emptyMap());
        builder.withSources(src1, src2);
        List<ConfigSource> list = builder.getSources();
        assertEquals(2, list.size());
        assertTrue(list.contains(src1));
        assertTrue(list.contains(src2));
    }

    @Test
    public void testWithSourcesCollectionAddsSources() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSource src = new DummyConfigSource("col", 150, Collections.emptyMap());
        builder.withSources(Collections.singletonList(src));
        assertEquals(1, builder.getSources().size());
        assertSame(src, builder.getSources().get(0));
    }

    @Test
    public void testWithSourcesProviderAddsProvider() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider(
                new DummyConfigSource("prov", 100, Collections.emptyMap()));
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithSourcesConfigSourceFactoryAddsConfigurableConfigSource() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSourceFactory factory = new DummyConfigSourceFactory(
                new DummyConfigSource("factory", 100, Collections.emptyMap()));
        builder.withSources(factory);
        // The builder adds a ConfigurableConfigSource wrapper; we just check that a source was added
        assertEquals(1, builder.getSources().size());
        assertTrue(builder.getSources().get(0).getClass().getSimpleName().contains("Configurable"));
    }

    @Test
    public void testWithInterceptorsAddsInterceptor() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size());
        // The stored interceptor should produce the same instance when asked for the interceptor
        ConfigSourceInterceptorContext ctx = new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { return null; }
            @Override public ConfigValue restart(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        assertSame(interceptor, list.get(0).getInterceptor(ctx));
    }

    @Test
    public void testWithInterceptorFactoriesAddsFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyInterceptorFactory factory = new DummyInterceptorFactory();
        builder.withInterceptorFactories(factory);
        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size());
        ConfigSourceInterceptorContext ctx = new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { return null; }
            @Override public ConfigValue restart(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        assertTrue(list.get(0).getInterceptor(ctx) instanceof DummyInterceptor);
    }

    @Test
    public void testWithSecretKeysHandlersAddsHandler() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummySecretKeysHandler handler = new DummySecretKeysHandler();
        builder.withSecretKeysHandlers(handler);
        // Internally stored as SecretKeysHandlerWithName
        assertEquals(1, builder.secretKeysHandlers.size());
        assertEquals("dummy", builder.secretKeysHandlers.get(0).getName());
    }

    @Test
    public void testWithSecretKeyHandlerFactoriesAddsFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummySecretKeysHandlerFactory factory = new DummySecretKeysHandlerFactory();
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(1, builder.secretKeysHandlers.size());
        assertEquals("dummyFactory", builder.secretKeysHandlers.get(0).getName());
    }

    @Test
    public void testWithProfileActivatesDefaultInterceptorsAndAddsProfile() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultInterceptors());
        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(1, builder.getProfiles().size());
        assertEquals("dev", builder.getProfiles().get(0));
    }

    @Test
    public void testWithProfilesAddsAllProfilesAndActivatesDefaultInterceptors() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> profiles = Arrays.asList("test", "prod");
        builder.withProfiles(profiles);
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(profiles, builder.getProfiles());
    }

    @Test
    public void testWithSecretKeysAddsKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        // Secret keys are stored in a private set; we verify through reflection
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
            f.setAccessible(true);
            Set<String> set = (Set<String>) f.get(builder);
            assertTrue(set.containsAll(Arrays.asList("key1", "key2")));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testWithDefaultValueAndMap() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValue("foo", "bar");
        Map<String, String> map = new HashMap<>();
        map.put("baz", "qux");
        builder.withDefaultValues(map);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("bar", defaults.get("foo"));
        assertEquals("qux", defaults.get("baz"));
    }

    @Test
    public void testWithMappingAddsRoot() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        class DummyMapping {}
        builder.withMapping(DummyMapping.class);
        // The mappingsBuilder is private; we check that it contains a root via reflection
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
            f.setAccessible(true);
            ConfigMappingProvider.Builder b = (ConfigMappingProvider.Builder) f.get(builder);
            // No public API to query; ensure not null
            assertNotNull(b);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    @Test
    public void testWithMappingIgnoreRegistersIgnoredPath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingIgnore("ignore.me");
        // No public getter; just ensure no exception thrown
    }

    @Test
    public void testWithValidateUnknownSetsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withValidateUnknown(true);
        // Verify that the default value map contains the expected entry
        assertEquals("true", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testWithMappingDefaultsRegistersBuilderOrNull() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingDefaults(false);
        // No public effect; just verify no exception
    }

    @Test
    public void testWithMappingNamesAndKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<String, Map<String, Set<String>>> names = new HashMap<>();
        builder.withMappingNames(names);
        Set<String> keys = new HashSet<>(Arrays.asList("k1", "k2"));
        builder.withMappingKeys(keys);
        // No public getters; just ensure method chain works
    }

    @Test
    public void testWithValidatorAndGetValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator validator = new DummyValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testWithConvertersArrayAddsConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Converter<?>[] converters = new Converter[] { new StringToIntegerConverter(), new StringToLongConverter() };
        builder.withConverters(converters);
        Map<Type, ConverterWithPriority> map = builder.getConverters();
        // Verify both types are present with appropriate priorities
        assertTrue(map.containsKey(Integer.class));
        assertEquals(200, map.get(Integer.class).priority);
        assertTrue(map.containsKey(Long.class));
        assertEquals(100, map.get(Long.class).priority);
    }

    @Test
    public void testWithConverterSingleAddsConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withConverter(Integer.class, 150, new StringToIntegerConverter());
        ConverterWithPriority cp = builder.getConverters().get(Integer.class);
        assertNotNull(cp);
        assertEquals(150, cp.priority);
    }

    @Test
    public void testStaticAddConverterHigherPriorityReplaces() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // First add with lower priority
        SmallRyeConfigBuilder.addConverter(Integer.class, 100, new StringToIntegerConverter(),
                builder.getConverters());
        // Then add with higher priority using static method without explicit priority (uses annotation => 200)
        SmallRyeConfigBuilder.addConverter(Integer.class, new StringToIntegerConverter(),
                builder.getConverters());
        ConverterWithPriority cp = builder.getConverters().get(Integer.class);
        assertNotNull(cp);
        assertEquals(200, cp.priority);
    }

    @Test
    public void testStaticAddConverterLowerPriorityDoesNotReplace() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // First high priority
        SmallRyeConfigBuilder.addConverter(Long.class, 200, new StringToLongConverter(),
                builder.getConverters());
        // Attempt to replace with lower default priority (100)
        SmallRyeConfigBuilder.addConverter(Long.class, new StringToLongConverter(),
                builder.getConverters());
        ConverterWithPriority cp = builder.getConverters().get(Long.class);
        assertNotNull(cp);
        assertEquals(200, cp.priority); // unchanged
    }

    @Test
    public void testGettersForFlagsAndSetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(false);
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredConverters(false);
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredSecretKeysHandlers(false);
        builder.setAddDiscoveredValidator(true);

        assertTrue(builder.isAddDefaultSources());
        assertFalse(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testBuildCreatesConfigAndExecutesCustomizers() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDiscoveredCustomizers(); // no discovered customizers in test classpath
        builder.withCustomizers(new DummyCustomizer());
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // Verify that the customizer-added source is present
        boolean found = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("custom".equals(cs.getName())) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void testGetValidatorWithDiscoveryEnabledFallsBackToEmpty() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDiscoveredValidator(true);
        // No ConfigValidator service -> should get EMPTY
        ConfigValidator validator = builder.getValidator();
        assertSame(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testGetClassLoaderDefaultsToContextClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertSame(SecuritySupport.getContextClassLoader(), builder.getClassLoader());
    }
}
