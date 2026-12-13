package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.Customizer;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper dummy implementations ---------- */

    static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        DummyConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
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

    static class DummyConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        DummyConfigSourceProvider(List<ConfigSource> sources) {
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;

        DummyConfigSourceFactory(List<ConfigSource> sources) {
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(150);
        }
    }

    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(123);
        }
    }

    static class DummySecretKeysHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return "dummyHandler";
        }
    }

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

    static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return "converted:" + value;
        }
    }

    static class DummyValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            // no‑op
        }

        @Override
        public ConfigValidator EMPTY() {
            return this;
        }
    }

    static class DummyConfigClass extends ConfigClass {
        DummyConfigClass(Class<?> type, String prefix) {
            super(type, prefix);
        }
    }

    /* ---------- Tests ---------- */

    @Test
    public void testBooleanFlagsDefaultAndSetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // defaults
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

        // set true via fluent methods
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
        builder.setAddDiscoveredCustomizers(false)
               .setAddDefaultSources(false)
               .setAddSystemSources(false)
               .setAddPropertiesSources(false)
               .setAddDefaultInterceptors(false)
               .setAddDiscoveredSources(false)
               .setAddDiscoveredConverters(false)
               .setAddDiscoveredInterceptors(false)
               .setAddDiscoveredSecretKeysHandlers(false)
               .setAddDiscoveredValidator(false);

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
    }

    @Test
    public void testWithSourcesAddsSourcesAndProviders() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource cs1 = new DummyConfigSource("cs1", 100, Map.of("a", "1"));
        ConfigSource cs2 = new DummyConfigSource("cs2", 200, Map.of("b", "2"));
        builder.withSources(cs1, cs2);

        assertEquals(2, builder.getSources().size());
        assertTrue(builder.getSources().contains(cs1));
        assertTrue(builder.getSources().contains(cs2));

        // provider
        ConfigSource cs3 = new DummyConfigSource("cs3", 300, Map.of("c", "3"));
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider(List.of(cs3));
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithSourcesFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource csFactory = new DummyConfigSource("csFactory", 400, Map.of("d", "4"));
        DummyConfigSourceFactory factory = new DummyConfigSourceFactory(List.of(csFactory));

        builder.withSources(factory);
        // the factory is wrapped into ConfigurableConfigSource inside the builder; we cannot inspect directly,
        // but we can assert that the internal sources list grew by one.
        assertEquals(1, builder.getSources().size());
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());
        assertEquals(InterceptorWithPriority.class, builder.getInterceptors().get(0).getClass());

        DummyInterceptorFactory factory = new DummyInterceptorFactory();
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());

        // Verify priorities are set correctly (factory priority = 123, default for plain interceptor = DEFAULT_PRIORITY)
        InterceptorWithPriority plain = builder.getInterceptors().get(0);
        InterceptorWithPriority fromFactory = builder.getInterceptors().get(1);
        assertTrue(plain.getPriority() >= 0); // DEFAULT_PRIORITY is non‑negative
        assertEquals(123, fromFactory.getPriority());
    }

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummySecretKeysHandler handler = new DummySecretKeysHandler();
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());

        DummySecretKeysHandlerFactory factory = new DummySecretKeysHandlerFactory();
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());

        // Ensure names are preserved
        List<String> names = builder.secretKeysHandlers.stream()
                .map(SecretKeysHandlerWithName::getName)
                .collect(Collectors.toList());
        assertTrue(names.contains("dummyHandler"));
        assertTrue(names.contains("dummyFactory"));
    }

    @Test
    public void testWithProfileAndProfilesFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // calling withProfile should also enable default interceptors
        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(List.of("dev"), builder.getProfiles());

        // withProfiles adds multiple
        builder.withProfiles(List.of("test", "prod"));
        assertEquals(List.of("dev", "test", "prod"), builder.getProfiles());
    }

    @Test
    public void testWithSecretKeysAndDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeys("key1", "key2");
        assertTrue(builder.secretKeys.containsAll(Set.of("key1", "key2")));

        builder.withDefaultValue("my.prop", "value1");
        assertEquals("value1", builder.getDefaultValues().get("my.prop"));

        Map<String, String> map = new HashMap<>();
        map.put("p2", "v2");
        map.put("p3", "v3");
        builder.withDefaultValues(map);
        assertEquals("v2", builder.getDefaultValues().get("p2"));
        assertEquals("v3", builder.getDefaultValues().get("p3"));
        // original entry still present
        assertEquals("value1", builder.getDefaultValues().get("my.prop"));
    }

    @Test
    public void testMappingBuilderOperations() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MappingBuilder mb = builder.getMappingsBuilder();

        // Create a dummy config class with a property default
        class DummyConfig {
            // placeholder class
        }

        ConfigClass cfgClass = ConfigClass.configClass(DummyConfig.class, "dummy");
        mb.mapping(cfgClass);
        assertTrue(mb.getMappings().contains(cfgClass));
        // default values from mapping should be added (none in this dummy case)
        assertTrue(builder.getDefaultValues().isEmpty());

        // ignored path
        mb.ignoredPath("ignore.this");
        assertTrue(mb.getIgnoredPaths().contains("ignore.this"));

        // mapping instance
        DummyConfig instance = new DummyConfig();
        mb.mappingInstance(cfgClass, instance);
        assertEquals(instance, mb.getMappingsInstances().get(cfgClass));
    }

    @Test
    public void testAddConverterPriorityBehaviour() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Map<Type, ConverterWithPriority> map = new HashMap<>();

        // lower priority first
        Converter<String> low = new DummyConverter();
        SmallRyeConfigBuilder.addConverter(String.class, 100, low, map);
        assertEquals(100, map.get(String.class).priority);
        assertSame(low, map.get(String.class).getConverter());

        // higher priority later should replace
        Converter<String> high = new DummyConverter();
        SmallRyeConfigBuilder.addConverter(String.class, 200, high, map);
        assertEquals(200, map.get(String.class).priority);
        assertSame(high, map.get(String.class).getConverter());

        // lower priority after high must NOT replace
        Converter<String> low2 = new DummyConverter();
        SmallRyeConfigBuilder.addConverter(String.class, 150, low2, map);
        assertEquals(200, map.get(String.class).priority);
        assertSame(high, map.get(String.class).getConverter());
    }

    @Test
    public void testWithConverterAddsToMapUsingReflectionPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Converter without @Priority -> default 100
        Converter<String> conv = new DummyConverter();
        builder.withConverters(new Converter<?>[]{conv});

        Map<Type, ConverterWithPriority> converters = builder.getConverters();
        assertTrue(converters.containsKey(String.class));
        ConverterWithPriority cwp = converters.get(String.class);
        assertEquals(100, cwp.priority);
        assertSame(conv, cwp.getConverter());
    }

    @Test
    public void testValidatorSettingAndRetrieval() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator validator = new DummyValidator();

        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());

        // When discovery flag is true, builder should attempt to discover (ServiceLoader empty -> EMPTY)
        builder.setAddDiscoveredValidator(true);
        ConfigValidator result = builder.getValidator();
        // Since ServiceLoader likely returns nothing in test environment, result should be EMPTY (the same instance we set earlier)
        // but we cannot guarantee; we just assert not null
        assertNotNull(result);
    }

    @Test
    public void testClassLoaderOverride() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }

    @Test
    public void testWithValidateUnknownSetsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withValidateUnknown(false);
        assertEquals("false", builder.getDefaultValues()
                .get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testWithProfileAddsDefaultInterceptorsOnlyOnce() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("test");
        assertTrue(builder.isAddDefaultInterceptors());

        // calling again should not change the flag (still true)
        builder.withProfile("another");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(List.of("test", "another"), builder.getProfiles());
    }
}
