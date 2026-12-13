package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;

/**
 * Comprehensive JUnit 4 test suite for {@link SmallRyeConfigBuilder}.
 *
 * The test class follows the steps required in the prompt:
 *   1. List public methods (see the comment block below).
 *   2. Provide a basic test for each method.
 *   3. Identify edge‑cases / exception scenarios and test them.
 *   4. Merge everything into a single test file.
 */
public class SmallRyeConfigBuilderTest {

    /* ----------------------------------------------------------------------
     *  PUBLIC METHODS OF SmallRyeConfigBuilder (extracted from the source)
     * ----------------------------------------------------------------------
     *
     *   SmallRyeConfigBuilder addDiscoveredCustomizers()
     *   SmallRyeConfigBuilder addDiscoveredSources()
     *   SmallRyeConfigBuilder addDiscoveredConverters()
     *   SmallRyeConfigBuilder addDiscoveredInterceptors()
     *   SmallRyeConfigBuilder addDiscoveredSecretKeysHandlers()
     *   SmallRyeConfigBuilder addDiscoveredValidator()
     *
     *   SmallRyeConfigBuilder addDefaultSources()
     *   SmallRyeConfigBuilder addSystemSources()
     *   SmallRyeConfigBuilder addPropertiesSources()
     *
     *   SmallRyeConfigBuilder forClassLoader(ClassLoader classLoader)
     *   SmallRyeConfigBuilder withCustomizers(SmallRyeConfigBuilderCustomizer... customizers)
     *   SmallRyeConfigBuilder withSources(ConfigSource... configSources)
     *   SmallRyeConfigBuilder withSources(Collection<ConfigSource> configSources)
     *   SmallRyeConfigBuilder withSources(ConfigSourceProvider provider)
     *   SmallRyeConfigBuilder withSources(ConfigSourceFactory... configSourceFactories)
     *   SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... interceptors)
     *   SmallRyeConfigBuilder withInterceptorFactories(ConfigSourceInterceptorFactory... interceptorFactories)
     *   SmallRyeConfigBuilder withSecretKeysHandlers(SecretKeysHandler... secretKeysHandlers)
     *   SmallRyeConfigBuilder withSecretKeyHandlerFactories(SecretKeysHandlerFactory... secretKeyHandlerFactories)
     *   SmallRyeConfigBuilder withProfile(String profile)
     *   SmallRyeConfigBuilder withProfiles(List<String> profiles)
     *   SmallRyeConfigBuilder withSecretKeys(String... keys)
     *   SmallRyeConfigBuilder withDefaultValue(String name, String value)
     *   SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaultValues)
     *   SmallRyeConfigBuilder withMapping(Class<?> klass)
     *   SmallRyeConfigBuilder withMapping(Class<?> klass, String prefix)
     *   SmallRyeConfigBuilder withMapping(ConfigClass configClass)
     *   SmallRyeConfigBuilder withMappingIgnore(String path)
     *   SmallRyeConfigBuilder withValidateUnknown(boolean validateUnknown)
     *   SmallRyeConfigBuilder withValidator(ConfigValidator validator)
     *   SmallRyeConfigBuilder withConverters(Converter<?>[] converters)
     *   <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter)
     *
     *   List<ConfigSource> getSources()
     *   List<ConfigSourceProvider> getSourceProviders()
     *   Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> getConverters()
     *   List<SmallRyeConfigBuilder.InterceptorWithPriority> getInterceptors()
     *   List<String> getProfiles()
     *   ConfigValidator getValidator()
     *   Map<String, String> getDefaultValues()
     *   SmallRyeConfigBuilder.MappingBuilder getMappingsBuilder()
     *   ClassLoader getClassLoader()
     *
     *   boolean isAddDiscoveredCustomizers()
     *   boolean isAddDefaultSources()
     *   boolean isAddSystemSources()
     *   boolean isAddPropertiesSources()
     *   boolean isAddDefaultInterceptors()
     *   boolean isAddDiscoveredSources()
     *   boolean isAddDiscoveredConverters()
     *   boolean isAddDiscoveredInterceptors()
     *   boolean isAddDiscoveredSecretKeysHandlers()
     *   boolean isAddDiscoveredValidator()
     *
     *   SmallRyeConfigBuilder setAddDefaultSources(boolean addDefaultSources)
     *   SmallRyeConfigBuilder setAddSystemSources(boolean addSystemSources)
     *   SmallRyeConfigBuilder setAddPropertiesSources(boolean addPropertiesSources)
     *   SmallRyeConfigBuilder setAddDefaultInterceptors(boolean addDefaultInterceptors)
     *   SmallRyeConfigBuilder setAddDiscoveredSources(boolean addDiscoveredSources)
     *   SmallRyeConfigBuilder setAddDiscoveredConverters(boolean addDiscoveredConverters)
     *   SmallRyeConfigBuilder setAddDiscoveredInterceptors(boolean addDiscoveredInterceptors)
     *   SmallRyeConfigBuilder setAddDiscoveredSecretKeysHandlers(boolean addDiscoveredSecretKeysHandlers)
     *   SmallRyeConfigBuilder setAddDiscoveredValidator(boolean addDiscoveredValidator)
     *
     *   SmallRyeConfig build()
     *
     *   // MappingBuilder (inner class) public methods
     *   void mapping(ConfigClass configClass)
     *   void mappingInstance(ConfigClass configClass, Object instance)
     *   void ignoredPath(String ignoredPath)
     *   Set<ConfigClass> getMappings()
     *   Map<ConfigClass, Object> getMappingsInstances()
     *   Set<String> getIgnoredPaths()
     */

    /* ----------------------------------------------------------------------
     *  Helper classes used in the tests (minimal concrete implementations)
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation. */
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

    /** Minimal {@link ConfigSourceProvider}. */
    private static class DummyConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        DummyConfigSourceProvider(List<ConfigSource> sources) {
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    /** Minimal {@link ConfigSourceFactory}. */
    private static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        DummyConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }
    }

    /** Minimal {@link ConfigSourceInterceptor}. */
    private static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null; // No interception – just a stub.
        }
    }

    /** Minimal {@link ConfigSourceInterceptorFactory}. */
    private static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final ConfigSourceInterceptor interceptor;

        DummyInterceptorFactory(ConfigSourceInterceptor interceptor) {
            this.interceptor = interceptor;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return interceptor;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(150);
        }
    }

    /** Minimal {@link SecretKeysHandler}. */
    private static class DummySecretKeysHandler implements SecretKeysHandler {
        private final String name;

        DummySecretKeysHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return secret; // identity
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal {@link SecretKeysHandlerFactory}. */
    private static class DummySecretKeysHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;

        DummySecretKeysHandlerFactory(String name) {
            this.name = name;
        }

        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new DummySecretKeysHandler(name);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal {@link ConfigValidator}. */
    private static class DummyValidator implements ConfigValidator {
        private boolean called = false;

        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject)
                throws ConfigValidationException {
            called = true;
        }

        @Override
        public ConfigValidator EMPTY() {
            return this;
        }
    }

    /** Minimal {@link Converter}. Returns the integer value of the supplied string. */
    private static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /** Dummy class used for ConfigClass mapping tests. */
    private static class DummyConfig {
        // No fields – we only need the class object.
    }

    /* ----------------------------------------------------------------------
     *  Basic tests for the flag‑setting methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddDiscoveredFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDiscoveredValidator());

        builder.addDiscoveredCustomizers();
        builder.addDiscoveredSources();
        builder.addDiscoveredConverters();
        builder.addDiscoveredInterceptors();
        builder.addDiscoveredSecretKeysHandlers();
        builder.addDiscoveredValidator();

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testAddDefaultSourcesFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddDefaultInterceptors());

        builder.addDefaultSources();
        builder.addSystemSources();
        builder.addPropertiesSources();
        builder.addDefaultInterceptors();

        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testSetAddFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.setAddDefaultSources(true)
               .setAddSystemSources(true)
               .setAddPropertiesSources(true)
               .setAddDefaultInterceptors(true)
               .setAddDiscoveredSources(true)
               .setAddDiscoveredConverters(true)
               .setAddDiscoveredInterceptors(true)
               .setAddDiscoveredSecretKeysHandlers(true)
               .setAddDiscoveredValidator(true);

        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertTrue(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    /* ----------------------------------------------------------------------
     *  Tests for source‑related methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithSourcesVarargsAndCollection() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src1 = new DummyConfigSource("src1", 100, Collections.emptyMap());
        ConfigSource src2 = new DummyConfigSource("src2", 200, Collections.emptyMap());

        builder.withSources(src1, src2);
        assertThat(builder.getSources(), containsInAnyOrder(src1, src2));

        // collection overload
        ConfigSource src3 = new DummyConfigSource("src3", 300, Collections.emptyMap());
        builder.withSources(Arrays.asList(src3));
        assertThat(builder.getSources(), hasItem(src3));
    }

    @Test
    public void testWithSourcesProviderAndFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src = new DummyConfigSource("factorySrc", 400, Collections.emptyMap());
        ConfigSourceProvider provider = new DummyConfigSourceProvider(
                Collections.singletonList(new DummyConfigSource("providerSrc", 500, Collections.emptyMap())));

        builder.withSources(provider);
        assertThat(builder.getSourceProviders(), contains(provider));

        builder.withSources(new DummyConfigSourceFactory(src));
        // The factory is converted into a ConfigurableConfigSource; we can only assert that a source was added.
        assertEquals(1, builder.getSources().size());
        assertEquals("factorySrc", builder.getSources().get(0).getName());
    }

    /* ----------------------------------------------------------------------
     *  Tests for interceptor‑related methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSourceInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());
        assertEquals(150, builder.getInterceptors().get(0).getPriority());

        ConfigSourceInterceptorFactory factory = new DummyInterceptorFactory(new DummyInterceptor());
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());
        // The second entry comes from the factory and must have the priority we defined (150)
        assertEquals(150, builder.getInterceptors().get(1).getPriority());
    }

    /* ----------------------------------------------------------------------
     *  Tests for secret‑key‑related methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler = new DummySecretKeysHandler("myHandler");
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());

        SecretKeysHandlerFactory factory = new DummySecretKeysHandlerFactory("myFactory");
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
    }

    @Test
    public void testWithSecretKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        assertThat(builder.secretKeys, containsInAnyOrder("key1", "key2"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for profile handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithProfileAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors()); // withProfile triggers addDefaultInterceptors()
        assertThat(builder.getProfiles(), contains("dev"));

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertThat(builder.getProfiles(), contains("dev", "test", "prod"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for default values
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithDefaultValueAndValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("my.prop", "value1");
        assertEquals("value1", builder.getDefaultValues().get("my.prop"));

        Map<String, String> map = new HashMap<>();
        map.put("another.prop", "value2");
        map.put("third.prop", "value3");
        builder.withDefaultValues(map);
        assertEquals("value2", builder.getDefaultValues().get("another.prop"));
        assertEquals("value3", builder.getDefaultValues().get("third.prop"));
    }

    /* ----------------------------------------------------------------------
     *  Tests for mapping related methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithMappingAndIgnoredPath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigClass configClass = ConfigClass.configClass(DummyConfig.class);
        builder.withMapping(configClass);
        assertTrue(builder.getMappingsBuilder().getMappings().contains(configClass));

        builder.withMappingIgnore("ignore.this.path");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains("ignore.this.path"));
    }

    @Test
    public void testWithValidateUnknown() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withValidateUnknown(false);
        // The method stores the value as a default value under a known key
        assertEquals("false",
                builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    /* ----------------------------------------------------------------------
     *  Tests for validator handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithValidatorAndDiscoveryFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyValidator validator = new DummyValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());

        // When discovery flag is true, getValidator should still return the explicitly set validator
        builder.setAddDiscoveredValidator(true);
        assertSame(validator, builder.getValidator());
    }

    /* ----------------------------------------------------------------------
     *  Tests for converters
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithConverterAndStaticAddConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        IntegerConverter intConv = new IntegerConverter();
        builder.withConverter(Integer.class, 250, intConv);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();

        assertTrue(map.containsKey(Integer.class));
        SmallRyeConfigBuilder.ConverterWithPriority cwp = map.get(Integer.class);
        assertSame(intConv, cwp.getConverter());

        // static helper
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> staticMap = new HashMap<>();
        SmallRyeConfigBuilder.addConverter(Integer.class, 300, intConv, staticMap);
        assertTrue(staticMap.containsKey(Integer.class));
        assertEquals(300, staticMap.get(Integer.class).priority);
    }

    @Test
    public void testWithConvertersArray() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        IntegerConverter conv = new IntegerConverter();

        builder.withConverters(new Converter<?>[]{conv});
        // Converter type should be resolved to Integer via Converters.getConverterType()
        assertTrue(builder.getConverters().containsKey(Integer.class));
    }

    /* ----------------------------------------------------------------------
     *  Tests for getter methods (basic sanity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testBasicGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertNotNull(builder.getClassLoader());
        assertTrue(builder.getSources().isEmpty());
        assertTrue(builder.getSourceProviders().isEmpty());
        assertTrue(builder.getConverters().isEmpty());
        assertTrue(builder.getInterceptors().isEmpty());
        assertTrue(builder.getProfiles().isEmpty());
        assertNotNull(builder.getMappingsBuilder());
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddDefaultInterceptors());
    }

    /* ----------------------------------------------------------------------
     *  Test for forClassLoader()
     * ---------------------------------------------------------------------- */

    @Test
    public void testForClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader custom = new ClassLoader() {};
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
    }

    /* ----------------------------------------------------------------------
     *  Test customizer invocation via build()
     * ---------------------------------------------------------------------- */

    @Test
    public void testCustomizersAreInvokedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        final AtomicBoolean invoked = new AtomicBoolean(false);
        SmallRyeConfigBuilderCustomizer customizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                invoked.set(true);
            }

            @Override
            public int priority() {
                return 10;
            }
        };

        builder.withCustomizers(customizer);
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        assertTrue("Customizer should have been invoked", invoked.get());
    }

    /* ----------------------------------------------------------------------
     *  Test build() creates a SmallRyeConfig instance without throwing
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuildCreatesConfigInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // No special configuration – just build
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithCustomizersEmptyArrayDoesNotFail() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withCustomizers(); // no var‑args
        assertTrue(builder.customizers.isEmpty());
    }

    @Test
    public void testWithSourcesEmptyCollectionDoesNotFail() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSources(Collections.emptyList());
        assertTrue(builder.getSources().isEmpty());
    }

    @Test
    public void testIgnoredPathNullThrowsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        try {
            builder.withMappingIgnore(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMappingNullConfigClassThrowsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        try {
            builder.getMappingsBuilder().mapping(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMappingInstanceNullParametersThrowNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigClass cfg = ConfigClass.configClass(DummyConfig.class);
        try {
            builder.getMappingsBuilder().mappingInstance(null, new Object());
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
        try {
            builder.getMappingsBuilder().mappingInstance(cfg, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
