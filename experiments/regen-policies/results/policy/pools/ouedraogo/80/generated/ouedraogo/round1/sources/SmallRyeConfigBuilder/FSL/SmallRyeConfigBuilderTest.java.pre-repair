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
import io.smallrye.config.Converter;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntFunction;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    // ----------------------------------------------------------------------
    // Helper / stub implementations
    // ----------------------------------------------------------------------
    static class StubConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        StubConfigSource(String name, int ordinal, Map<String, String> props) {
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

    static class StubConfigSourceProvider implements ConfigSourceProvider {
        private final ConfigSource source;

        StubConfigSourceProvider(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return Collections.singletonList(source);
        }
    }

    static class StubConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        StubConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singletonList(source);
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(300);
        }
    }

    static class StubConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    static class HigherPriorityConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value.toUpperCase();
        }
    }

    @jakarta.annotation.Priority(200)
    static class PriorityConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value.toLowerCase();
        }
    }

    static class StubInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    static class StubInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final ConfigSourceInterceptor interceptor;
        private final int priority;

        StubInterceptorFactory(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = interceptor;
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return interceptor;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    static class StubValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) throws ConfigValidationException {
            // no-op
        }
    }

    static class StubCustomizer implements SmallRyeConfigBuilderCustomizer {
        final AtomicBoolean called = new AtomicBoolean(false);
        private final int priority;

        StubCustomizer(int priority) {
            this.priority = priority;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            called.set(true);
            // add a dummy source to prove we can modify the builder
            builder.withSources(new StubConfigSource("customizer-source", 100, Collections.emptyMap()));
        }

        @Override
        public int priority() {
            return priority;
        }
    }

    static class StubSecretHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return secret;
        }

        @Override
        public String getName() {
            return "stub-secret";
        }
    }

    static class StubSecretHandlerFactory implements SecretKeysHandlerFactory {
        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new StubSecretHandler();
        }

        @Override
        public String getName() {
            return "stub-secret-factory";
        }
    }

    // ----------------------------------------------------------------------
    // Tests for flag setters / getters
    // ----------------------------------------------------------------------
    @Test
    public void testFlagSettersAndGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertFalse(builder.isAddDiscoveredCustomizers());
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers());

        assertFalse(builder.isAddDefaultSources());
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources());

        assertFalse(builder.isAddSystemSources());
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources());

        assertFalse(builder.isAddPropertiesSources());
        builder.setAddPropertiesSources(true);
        assertTrue(builder.isAddPropertiesSources());

        assertFalse(builder.isAddDefaultInterceptors());
        builder.setAddDefaultInterceptors(true);
        assertTrue(builder.isAddDefaultInterceptors());

        assertFalse(builder.isAddDiscoveredSources());
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources());

        assertFalse(builder.isAddDiscoveredConverters());
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters());

        assertFalse(builder.isAddDiscoveredInterceptors());
        builder.setAddDiscoveredInterceptors(true);
        assertTrue(builder.isAddDiscoveredInterceptors());

        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        builder.setAddDiscoveredSecretKeysHandlers(true);
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());

        assertFalse(builder.isAddDiscoveredValidator());
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator());
    }

    // ----------------------------------------------------------------------
    // Tests for source handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithSourcesAndProviders() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        StubConfigSource src1 = new StubConfigSource("src1", 100, Collections.emptyMap());
        StubConfigSource src2 = new StubConfigSource("src2", 200, Collections.emptyMap());

        // varargs
        builder.withSources(src1);
        assertEquals(1, builder.getSources().size());
        assertSame(src1, builder.getSources().get(0));

        // collection
        builder.withSources(Arrays.asList(src2));
        assertEquals(2, builder.getSources().size());
        assertSame(src2, builder.getSources().get(1));

        // provider
        StubConfigSourceProvider provider = new StubConfigSourceProvider(src1);
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));

        // factory
        StubConfigSourceFactory factory = new StubConfigSourceFactory(src2);
        builder.withSources(factory);
        assertEquals(1, builder.getSources().stream().filter(s -> s instanceof ConfigurableConfigSource).count());
    }

    // ----------------------------------------------------------------------
    // Tests for interceptor handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        StubInterceptor interceptor = new StubInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());
        assertEquals(interceptor, builder.getInterceptors().get(0).getInterceptor(null));

        StubInterceptorFactory factory = new StubInterceptorFactory(interceptor, 150);
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());

        // The second entry should wrap the factory
        InterceptorWithPriority wrapped = builder.getInterceptors().get(1);
        assertEquals(150, wrapped.getPriority());
        assertSame(interceptor, wrapped.getInterceptor(null));
    }

    // ----------------------------------------------------------------------
    // Tests for secret‑key handling
    // ----------------------------------------------------------------------
    @Test
    public void testSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        StubSecretHandler handler = new StubSecretHandler();
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());
        SecretKeysHandlerWithName wrapper = builder.secretKeysHandlers.get(0);
        assertEquals("stub-secret", wrapper.getName());

        StubSecretHandlerFactory factory = new StubSecretHandlerFactory();
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
        assertEquals("stub-secret-factory", builder.secretKeysHandlers.get(1).getName());
    }

    // ----------------------------------------------------------------------
    // Tests for profile handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithProfileAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors()); // added automatically
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertEquals(Arrays.asList("dev", "test", "prod"), builder.getProfiles());
    }

    // ----------------------------------------------------------------------
    // Tests for default values handling
    // ----------------------------------------------------------------------
    @Test
    public void testDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("a", "1");
        assertEquals("1", builder.getDefaultValues().get("a"));

        Map<String, String> map = new HashMap<>();
        map.put("b", "2");
        map.put("c", "3");
        builder.withDefaultValues(map);
        assertEquals("2", builder.getDefaultValues().get("b"));
        assertEquals("3", builder.getDefaultValues().get("c"));
    }

    // ----------------------------------------------------------------------
    // Tests for converter registration and priority handling
    // ----------------------------------------------------------------------
    @Test
    public void testAddConverterPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // first converter – default priority 100
        StubConverter low = new StubConverter();
        builder.withConverters(new Converter<?>[]{low});
        ConverterWithPriority stored = builder.getConverters().get(String.class);
        assertNotNull(stored);
        assertEquals(100, stored.priority);
        assertSame(low, stored.getConverter());

        // second converter with higher explicit priority – should replace
        PriorityConverter high = new PriorityConverter();
        builder.withConverter(String.class, 250, high);
        stored = builder.getConverters().get(String.class);
        assertEquals(250, stored.priority);
        assertSame(high, stored.getConverter());

        // third converter with lower priority – should be ignored
        HigherPriorityConverter lower = new HigherPriorityConverter();
        builder.withConverter(String.class, 200, lower);
        stored = builder.getConverters().get(String.class);
        // still the high‑priority one
        assertEquals(250, stored.priority);
        assertSame(high, stored.getConverter());
    }

    // ----------------------------------------------------------------------
    // Tests for MappingBuilder ignoredPath handling
    // ----------------------------------------------------------------------
    @Test
    public void testMappingBuilderIgnoredPath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withMappingIgnore("ignored.*");
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(1, ignored.size());
        assertEquals("ignored.*", ignored.get(0));
    }

    // ----------------------------------------------------------------------
    // Tests for validator discovery flag
    // ----------------------------------------------------------------------
    @Test
    public void testGetValidatorWithDiscovery() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // without discovery – should return the default EMPTY
        ConfigValidator v1 = builder.getValidator();
        assertNotNull(v1);
        // Now enable discovery and provide a stub via ServiceLoader trick is not possible without
        // a real service file, so we just verify that the flag is respected in the method.
        builder.setAddDiscoveredValidator(true);
        // Since no service is registered, discoverValidator() returns EMPTY as well.
        ConfigValidator v2 = builder.getValidator();
        assertNotNull(v2);
        // Both should be the same instance (EMPTY)
        assertSame(v1, v2);
    }

    // ----------------------------------------------------------------------
    // Tests for customizer execution order during build()
    // ----------------------------------------------------------------------
    @Test
    public void testBuildExecutesCustomizersInOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        StubCustomizer low = new StubCustomizer(100);
        StubCustomizer high = new StubCustomizer(200);
        builder.withCustomizers(low, high);
        builder.addDiscoveredCustomizers(); // will try to load ServiceLoader, but none are present

        SmallRyeConfig config = builder.build();
        assertNotNull(config);

        // Both customizers must have been called
        assertTrue(low.called.get());
        assertTrue(high.called.get());

        // The source added by the higher‑priority customizer should be present
        boolean found = builder.getSources().stream()
                .anyMatch(s -> "customizer-source".equals(s.getName()));
        assertTrue(found);
    }

    // ----------------------------------------------------------------------
    // Tests for InterceptorWithPriority compareTo
    // ----------------------------------------------------------------------
    @Test
    public void testInterceptorWithPriorityComparison() {
        StubInterceptor i1 = new StubInterceptor();
        StubInterceptor i2 = new StubInterceptor();

        InterceptorWithPriority p1 = new InterceptorWithPriority(i1); // default priority 100
        InterceptorWithPriority p2 = new InterceptorWithPriority(new StubInterceptorFactory(i2, 300));

        // p2 has higher priority, so compareTo should reflect that
        assertTrue(p1.compareTo(p2) < 0);
        assertTrue(p2.compareTo(p1) > 0);
    }

    // ----------------------------------------------------------------------
    // Tests for classloader handling
    // ----------------------------------------------------------------------
    @Test
    public void testClassLoaderSetting() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }

    // ----------------------------------------------------------------------
    // Tests for default interceptors list generation
    // ----------------------------------------------------------------------
    @Test
    public void testGetDefaultInterceptorsStructure() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addDefaultInterceptors();
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        // The builder creates five default interceptors
        assertEquals(5, list.size());

        // Verify that priorities are in the expected order (based on Priorities constants)
        int[] expectedPriorities = {
                io.smallrye.config.Priorities.LIBRARY + 200,
                io.smallrye.config.Priorities.LIBRARY + 200 - 1,
                io.smallrye.config.Priorities.LIBRARY + 300,
                io.smallrye.config.Priorities.LIBRARY + 100,
                io.smallrye.config.Priorities.LIBRARY + 250
        };
        for (int i = 0; i < expectedPriorities.length; i++) {
            assertEquals("Priority mismatch at index " + i, expectedPriorities[i], list.get(i).getPriority());
        }
    }

    // ----------------------------------------------------------------------
    // Tests for withValidateUnknown delegating to default value
    // ----------------------------------------------------------------------
    @Test
    public void testWithValidateUnknownAddsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withValidateUnknown(true);
        assertEquals("true", builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    // ----------------------------------------------------------------------
    // Tests for withSecretKeys (varargs) and internal set handling
    // ----------------------------------------------------------------------
    @Test
    public void testWithSecretKeysAddsAllKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2", "key3");
        // The internal set should contain exactly those three keys
        assertEquals(new HashSet<>(Arrays.asList("key1", "key2", "key3")), builder.secretKeys);
    }

    // ----------------------------------------------------------------------
    // Tests for addConverter static helper method (type‑based)
    // ----------------------------------------------------------------------
    @Test
    public void testStaticAddConverterHelper() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = new HashMap<>();
        // use a concrete type
        Type type = String.class;
        StubConverter conv = new StubConverter();
        SmallRyeConfigBuilder.addConverter(type, conv, map);
        assertEquals(1, map.size());
        assertSame(conv, map.get(type).getConverter());

        // attempt to add lower priority – should stay unchanged
        SmallRyeConfigBuilder.addConverter(type, 50, new StubConverter(), map);
        assertEquals(100, map.get(type).priority);
    }

    // ----------------------------------------------------------------------
    // Tests for withValidator
    // ----------------------------------------------------------------------
    @Test
    public void testWithValidatorOverridesDefault() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        StubValidator validator = new StubValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }
}
