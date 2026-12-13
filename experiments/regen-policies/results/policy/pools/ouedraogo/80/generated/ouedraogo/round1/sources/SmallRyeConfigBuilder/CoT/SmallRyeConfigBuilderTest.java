package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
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
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* ---------------------------------------------------------------------- */

    /** Minimal ConfigSource implementation */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties = new HashMap<>();

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        void put(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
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

    /** Minimal ConfigSourceProvider implementation */
    static class SimpleConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        SimpleConfigSourceProvider(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    /** Minimal ConfigSourceFactory implementation */
    static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;

        SimpleConfigSourceFactory(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }
    }

    /** Minimal ConfigSourceInterceptor implementation */
    static class SimpleConfigSourceInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null; // no transformation
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    /** Minimal ConfigSourceInterceptorFactory implementation */
    static class SimpleConfigSourceInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final int priority;

        SimpleConfigSourceInterceptorFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new SimpleConfigSourceInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    /** Minimal SecretKeysHandler implementation */
    static class SimpleSecretKeysHandler implements SecretKeysHandler {
        private final String name;

        SimpleSecretKeysHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal SecretKeysHandlerFactory implementation */
    static class SimpleSecretKeysHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;

        SimpleSecretKeysHandlerFactory(String name) {
            this.name = name;
        }

        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new SimpleSecretKeysHandler(name);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    /** Minimal ConfigValidator implementation */
    static class SimpleValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) throws ConfigValidationException {
            // no-op
        }
    }

    /** Minimal Converter implementation */
    static class SimpleConverter<T> implements Converter<T> {
        private final Class<T> target;

        SimpleConverter(Class<T> target) {
            this.target = target;
        }

        @Override
        public T convert(String value) {
            // Very simple conversion; for String just return the value
            if (target == String.class) {
                @SuppressWarnings("unchecked")
                T result = (T) value;
                return result;
            }
            return null;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Public method signatures (extracted for reference)                    */
    /* ---------------------------------------------------------------------- */
    // The signatures are listed here for documentation purposes only.
    // They are not used directly in the test code.
    //
    // public SmallRyeConfigBuilder addDiscoveredCustomizers()
    // public SmallRyeConfigBuilder addDiscoveredSources()
    // public SmallRyeConfigBuilder addDiscoveredConverters()
    // public SmallRyeConfigBuilder addDiscoveredInterceptors()
    // public SmallRyeConfigBuilder addDiscoveredSecretKeysHandlers()
    // public SmallRyeConfigBuilder addDiscoveredValidator()
    // public SmallRyeConfigBuilder addDefaultSources()
    // public SmallRyeConfigBuilder addSystemSources()
    // public SmallRyeConfigBuilder addPropertiesSources()
    // public SmallRyeConfigBuilder addDefaultInterceptors()
    // public SmallRyeConfigBuilder forClassLoader(ClassLoader classLoader)
    // public SmallRyeConfigBuilder withCustomizers(SmallRyeConfigBuilderCustomizer... customizers)
    // public SmallRyeConfigBuilder withSources(ConfigSource... configSources)
    // public SmallRyeConfigBuilder withSources(Collection<ConfigSource> configSources)
    // public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider)
    // public SmallRyeConfigBuilder withSources(ConfigSourceFactory... configSourceFactories)
    // public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... interceptors)
    // public SmallRyeConfigBuilder withInterceptorFactories(ConfigSourceInterceptorFactory... interceptorFactories)
    // public SmallRyeConfigBuilder withSecretKeysHandlers(SecretKeysHandler... secretKeysHandlers)
    // public SmallRyeConfigBuilder withSecretKeyHandlerFactories(SecretKeysHandlerFactory... secretKeyHandlerFactories)
    // public SmallRyeConfigBuilder withProfile(String profile)
    // public SmallRyeConfigBuilder withProfiles(List<String> profiles)
    // public SmallRyeConfigBuilder withSecretKeys(String... keys)
    // public SmallRyeConfigBuilder withDefaultValue(String name, String value)
    // public SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaultValues)
    // public SmallRyeConfigBuilder withMapping(Class<?> klass)
    // public SmallRyeConfigBuilder withMapping(Class<?> klass, String prefix)
    // public SmallRyeConfigBuilder withMappingIgnore(String path)
    // public SmallRyeConfigBuilder withValidateUnknown(boolean validateUnknown)
    // public SmallRyeConfigBuilder withValidator(ConfigValidator validator)
    // public SmallRyeConfigBuilder withConverters(Converter<?>[] converters)
    // public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter)
    // public List<ConfigSource> getSources()
    // public List<ConfigSourceProvider> getSourceProviders()
    // public Map<Type, ConverterWithPriority> getConverters()
    // public List<InterceptorWithPriority> getInterceptors()
    // public List<String> getProfiles()
    // public ConfigValidator getValidator()
    // public Map<String, String> getDefaultValues()
    // public MappingBuilder getMappingsBuilder()
    // public ClassLoader getClassLoader()
    // public boolean isAddDiscoveredCustomizers()
    // public boolean isAddDefaultSources()
    // public boolean isAddSystemSources()
    // public boolean isAddPropertiesSources()
    // public boolean isAddDefaultInterceptors()
    // public boolean isAddDiscoveredSources()
    // public boolean isAddDiscoveredConverters()
    // public boolean isAddDiscoveredInterceptors()
    // public boolean isAddDiscoveredSecretKeysHandlers()
    // public boolean isAddDiscoveredValidator()
    // public SmallRyeConfigBuilder setAddDefaultSources(boolean addDefaultSources)
    // public SmallRyeConfigBuilder setAddSystemSources(boolean addSystemSources)
    // public SmallRyeConfigBuilder setAddPropertiesSources(boolean addPropertiesSources)
    // public SmallRyeConfigBuilder setAddDefaultInterceptors(boolean addDefaultInterceptors)
    // public SmallRyeConfigBuilder setAddDiscoveredSources(boolean addDiscoveredSources)
    // public SmallRyeConfigBuilder setAddDiscoveredConverters(boolean addDiscoveredConverters)
    // public SmallRyeConfigBuilder setAddDiscoveredInterceptors(boolean addDiscoveredInterceptors)
    // public SmallRyeConfigBuilder setAddDiscoveredSecretKeysHandlers(boolean addDiscoveredSecretKeysHandlers)
    // public SmallRyeConfigBuilder setAddDiscoveredValidator(boolean addDiscoveredValidator)
    // public SmallRyeConfig build()

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddDiscoveredFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredCustomizers());
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers());

        assertFalse(builder.isAddDiscoveredSources());
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());

        assertFalse(builder.isAddDiscoveredConverters());
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters());

        assertFalse(builder.isAddDiscoveredInterceptors());
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors());

        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());

        assertFalse(builder.isAddDiscoveredValidator());
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testDefaultSourceFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultSources());
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources());

        assertFalse(builder.isAddSystemSources());
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources());

        assertFalse(builder.isAddPropertiesSources());
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources());

        assertFalse(builder.isAddDefaultInterceptors());
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testWithClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader custom = new ClassLoader() {
        };
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
    }

    @Test
    public void testWithCustomizers() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SmallRyeConfigBuilderCustomizer customizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                b.addDefaultSources();
            }

            @Override
            public int priority() {
                return 10;
            }
        };
        builder.withCustomizers(customizer);
        assertEquals(1, builder.customizers.size());
        // The customizer is stored but not yet executed; build() will trigger it.
        SmallRyeConfig config = builder.build();
        assertTrue(config != null);
        // after build, the flag should be true because the customizer added default sources
        assertTrue(builder.isAddDefaultSources());
    }

    @Test
    public void testWithSourcesVarargsAndCollection() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src1 = new SimpleConfigSource("src1", 100);
        SimpleConfigSource src2 = new SimpleConfigSource("src2", 200);
        builder.withSources(src1, src2);
        assertEquals(2, builder.getSources().size());

        SimpleConfigSource src3 = new SimpleConfigSource("src3", 300);
        List<ConfigSource> list = Collections.singletonList(src3);
        builder.withSources(list);
        assertEquals(3, builder.getSources().size());
        assertTrue(builder.getSources().contains(src3));
    }

    @Test
    public void testWithSourceProvider() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src = new SimpleConfigSource("provSrc", 150);
        SimpleConfigSourceProvider provider = new SimpleConfigSourceProvider(src);
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithConfigSourceFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src = new SimpleConfigSource("factorySrc", 120);
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(src);
        builder.withSources(factory);
        // The factory is converted to ConfigurableConfigSource internally; we just verify the source count increased
        assertEquals(1, builder.getSources().size());
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSourceInterceptor interceptor = new SimpleConfigSourceInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());

        SimpleConfigSourceInterceptorFactory factory = new SimpleConfigSourceInterceptorFactory(550);
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());

        // Verify priority ordering (factory priority 550, interceptor default 100)
        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertTrue(list.get(0).getPriority() <= list.get(1).getPriority());
    }

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleSecretKeysHandler handler = new SimpleSecretKeysHandler("handler1");
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());

        SimpleSecretKeysHandlerFactory factory = new SimpleSecretKeysHandlerFactory("factory1");
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
    }

    @Test
    public void testWithProfileAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // withProfile should also enable default interceptors
        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(1, builder.getProfiles().size());
        assertEquals("dev", builder.getProfiles().get(0));

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertEquals(3, builder.getProfiles().size());
        assertTrue(builder.getProfiles().containsAll(Arrays.asList("dev", "test", "prod")));
    }

    @Test
    public void testWithSecretKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        assertEquals(2, builder.secretKeys.size());
        assertTrue(builder.secretKeys.containsAll(Arrays.asList("key1", "key2")));
    }

    @Test
    public void testWithDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValue("a", "1");
        assertEquals("1", builder.getDefaultValues().get("a"));

        Map<String, String> map = new HashMap<>();
        map.put("b", "2");
        map.put("c", "3");
        builder.withDefaultValues(map);
        assertEquals("2", builder.getDefaultValues().get("b"));
        assertEquals("3", builder.getDefaultValues().get("c"));
        // existing entry should stay unchanged
        assertEquals("1", builder.getDefaultValues().get("a"));
    }

    @Test
    public void testWithMappingAndIgnore() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use a simple class as mapping – the actual loading is not exercised.
        class DummyMapping {
        }

        builder.withMapping(DummyMapping.class);
        MappingBuilder mb = builder.getMappingsBuilder();
        assertNotNull(mb);
        // The mapping builder should contain an entry for DummyMapping
        assertTrue(mb.getMappings().containsKey(DummyMapping.class));

        builder.withMappingIgnore("ignore.path");
        assertTrue(mb.getIgnoredPaths().contains("ignore.path"));
    }

    @Test
    public void testWithValidateUnknown() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withValidateUnknown(true);
        assertEquals("true", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testWithValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleValidator validator = new SimpleValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testWithConvertersAndWithConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Converter for String (priority derived from @Priority – none, so default 100)
        SimpleConverter<String> stringConverter = new SimpleConverter<>(String.class);
        builder.withConverters(new Converter<?>[]{stringConverter});

        Map<Type, ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class));
        assertEquals(100, map.get(String.class).priority);

        // Add another converter with higher priority – should replace
        SimpleConverter<String> highPrio = new SimpleConverter<>(String.class) {
            @Override
            public String convert(String value) {
                return "high:" + value;
            }
        };
        builder.withConverter(String.class, 200, highPrio);
        assertEquals(200, map.get(String.class).priority);
        assertSame(highPrio, map.get(String.class).converter);
    }

    @Test
    public void testStaticAddConverterMethod() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConverter<Integer> intConv = new SimpleConverter<>(Integer.class);
        // Use the static helper with explicit priority
        SmallRyeConfigBuilder.addConverter(Integer.class, 150, intConv, builder.getConverters());
        ConverterWithPriority cp = builder.getConverters().get(Integer.class);
        assertNotNull(cp);
        assertEquals(150, cp.priority);
        assertSame(intConv, cp.converter);
    }

    @Test
    public void testSetAddFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources());

        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources());

        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources());

        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors());

        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources());

        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters());

        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors());

        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());

        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testBuildCreatesConfigInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // No customizers, no discovered flags – build should succeed
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        assertTrue(config instanceof SmallRyeConfig);
    }

    /* ---------------------------------------------------------------------- */
    /* Edge case / exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalStateException.class)
    public void testWithConvertersThrowsWhenUnableToDetermineType() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Converter without a generic type that Converters.getConverterType cannot resolve.
        // We simulate this by creating an anonymous Converter class that does not implement any
        // generic interface (the library will return null and trigger the exception).
        Converter<?> unknownConverter = new Converter<Object>() {
            @Override
            public Object convert(String value) {
                return null;
            }
        };
        // This call is expected to throw IllegalStateException from ConfigMessages.msg.unableToAddConverter
        builder.withConverters(new Converter<?>[]{unknownConverter});
    }

    @Test
    public void testAddConverterDoesNotReplaceHigherPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConverter<String> low = new SimpleConverter<>(String.class);
        SimpleConverter<String> high = new SimpleConverter<>(String.class);

        // Add low priority first
        SmallRyeConfigBuilder.addConverter(String.class, 100, low, builder.getConverters());
        // Attempt to add with lower priority – should keep existing
        SmallRyeConfigBuilder.addConverter(String.class, 50, high, builder.getConverters());

        ConverterWithPriority cp = builder.getConverters().get(String.class);
        assertEquals(100, cp.priority);
        assertSame(low, cp.converter);
    }

    @Test
    public void testGetValidatorReturnsSetValidatorEvenWhenDiscoveredFlagIsFalse() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleValidator validator = new SimpleValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testGetValidatorTriggersDiscoveryWhenFlagSet() {
        // This test verifies that the discovery path is exercised without relying on actual ServiceLoader.
        // We set the flag and provide a validator via ServiceLoader by using the thread context class loader.
        // Because we cannot modify the real ServiceLoader content, we simply assert that no exception is thrown
        // and that the returned validator is not null (it will be ConfigValidator.EMPTY if nothing is discovered).
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        assertNotNull(validator);
    }

    /* ---------------------------------------------------------------------- */
    /* End of tests                                                          */
    /* ---------------------------------------------------------------------- */
}
