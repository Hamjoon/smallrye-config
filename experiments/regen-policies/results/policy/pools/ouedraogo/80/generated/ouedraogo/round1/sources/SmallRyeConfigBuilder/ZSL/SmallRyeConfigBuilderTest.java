package io.smallrye.config;
import io.smallrye.config._private.ConfigMessages;


import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigValidator;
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
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigMessages;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper classes used throughout the tests ---------- */

    // Minimal ConfigSource implementation – only the methods required by the builder are needed.
    private static class DummyConfigSource implements ConfigSource {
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

    // Minimal ConfigSourceProvider returning a single dummy source.
    private static class DummyConfigSourceProvider implements ConfigSourceProvider {
        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return Collections.singletonList(new DummyConfigSource("provider-source", 100));
        }
    }

    // Minimal ConfigSourceFactory returning empty iterable.
    private static class DummyConfigSourceFactory implements ConfigSourceFactory {
        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }
    }

    // Minimal ConfigSourceInterceptor – does nothing.
    private static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    // Minimal ConfigSourceInterceptorFactory – returns a DummyInterceptor.
    private static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    // Minimal ConfigSourceInterceptorContext – all methods return null / empty.
    private static class DummyInterceptorContext implements ConfigSourceInterceptorContext {
        @Override
        public ConfigValue proceed(String name) {
            return null;
        }

        @Override
        public ConfigValue restart(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    // Minimal ConfigSourceContext – not used by the builder logic in our tests.
    private static class DummySourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    // Minimal SecretKeysHandler.
    private static class DummySecretKeysHandler implements SecretKeysHandler {
        private final String name;

        DummySecretKeysHandler(String name) {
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

    // Minimal SecretKeysHandlerFactory.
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

    // Minimal ConfigValidator.
    private static class DummyValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            // no-op
        }

        @Override
        public ConfigValidator EMPTY() {
            return this;
        }
    }

    // Simple Converter that converts strings to integers.
    @Priority(150)
    private static class StringToIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Another converter with lower priority (to test priority handling).
    private static class LowerPriorityStringToIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value) + 1;
        }
    }

    // Dummy class used for mapping tests – it does not have any special annotations.
    private static class DummyMapping {
        // empty
    }

    /* ---------- Test cases ---------- */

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

    @Test
    public void testWithSourcesVarargsAndCollection() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyConfigSource source1 = new DummyConfigSource("src1", 100);
        DummyConfigSource source2 = new DummyConfigSource("src2", 200);
        builder.withSources(source1, source2);
        assertEquals(2, builder.getSources().size());
        assertTrue(builder.getSources().contains(source1));
        assertTrue(builder.getSources().contains(source2));

        List<ConfigSource> extra = Arrays.asList(
                new DummyConfigSource("src3", 300),
                new DummyConfigSource("src4", 400)
        );
        builder.withSources(extra);
        assertEquals(4, builder.getSources().size());
        assertTrue(builder.getSources().containsAll(extra));
    }

    @Test
    public void testWithSourceProvider() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider();
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithConfigSourceFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSourceFactory factory = new DummyConfigSourceFactory();
        builder.withSources(factory);
        // The factory is wrapped into ConfigurableConfigSource – we only verify that a source was added.
        assertEquals(1, builder.getSources().size());
        assertTrue(builder.getSources().get(0) instanceof ConfigurableConfigSource);
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());
        assertEquals(interceptor.getClass(), builder.getInterceptors().get(0).factory.getClass());

        DummyInterceptorFactory factory = new DummyInterceptorFactory();
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());
        // The second entry should be created from the factory.
        InterceptorWithPriority second = builder.getInterceptors().get(1);
        assertSame(factory, second.factory);
    }

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummySecretKeysHandler handler = new DummySecretKeysHandler("handler1");
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());
        assertEquals("handler1", builder.secretKeysHandlers.get(0).getName());

        DummySecretKeysHandlerFactory factory = new DummySecretKeysHandlerFactory("factory1");
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
        assertEquals("factory1", builder.secretKeysHandlers.get(1).getName());
    }

    @Test
    public void testWithDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("key1", "value1");
        assertEquals("value1", builder.getDefaultValues().get("key1"));

        Map<String, String> map = new HashMap<>();
        map.put("key2", "value2");
        map.put("key3", "value3");
        builder.withDefaultValues(map);
        assertEquals("value2", builder.getDefaultValues().get("key2"));
        assertEquals("value3", builder.getDefaultValues().get("key3"));
        assertEquals(3, builder.getDefaultValues().size());
    }

    @Test
    public void testWithProfileAddsDefaultInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());
    }

    @Test
    public void testWithProfilesAddsDefaultInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withProfiles(Arrays.asList("prod", "test"));
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Arrays.asList("prod", "test"), builder.getProfiles());
    }

    @Test
    public void testWithSecretKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("keyA", "keyB");
        assertTrue(builder.secretKeys.contains("keyA"));
        assertTrue(builder.secretKeys.contains("keyB"));
        assertEquals(2, builder.secretKeys.size());
    }

    @Test
    public void testWithMappingAddsMappingAndDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use a dummy class as mapping – the internal logic should still store it.
        builder.withMapping(DummyMapping.class, "dummy.prefix");
        SmallRyeConfigBuilder.MappingBuilder mb = builder.getMappingsBuilder();

        // Verify that the mapping is present.
        assertTrue(mb.getMappings().containsKey(DummyMapping.class));
        assertTrue(mb.getMappings().get(DummyMapping.class).contains("dummy.prefix"));

        // The mapping builder may add ignored paths – we simply ensure the list is not null.
        assertNotNull(mb.getIgnoredPaths());
    }

    @Test
    public void testWithValidateUnknownSetsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withValidateUnknown(true);
        assertEquals("true", builder.getDefaultValues()
                .get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testWithValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator validator = new DummyValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testWithConvertersAddsAndPrioritisesConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First converter – priority derived from @Priority (150)
        StringToIntegerConverter highPri = new StringToIntegerConverter();
        builder.withConverters(new Converter<?>[]{highPri});

        // Second converter – default priority 100
        LowerPriorityStringToIntegerConverter lowPri = new LowerPriorityStringToIntegerConverter();
        builder.withConverters(new Converter<?>[]{lowPri});

        // The map should contain a single entry for Integer.class with the higher priority converter.
        Type targetType = Converters.getConverterType(highPri.getClass());
        assertNotNull(targetType);
        ConverterWithPriority stored = builder.getConverters().get(targetType);
        assertNotNull(stored);
        assertSame(highPri, stored.getConverter());
    }

    @Test
    public void testWithConverterMethodOverridesPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add a low priority converter manually.
        LowerPriorityStringToIntegerConverter lowPri = new LowerPriorityStringToIntegerConverter();
        builder.withConverter(Integer.class, 50, lowPri);

        // Add a higher priority converter using the method.
        StringToIntegerConverter highPri = new StringToIntegerConverter();
        builder.withConverter(Integer.class, 200, highPri);

        Type key = Integer.class;
        ConverterWithPriority stored = builder.getConverters().get(key);
        assertNotNull(stored);
        assertSame(highPri, stored.getConverter());
    }

    @Test
    public void testStaticAddConverterUtilityMethod() {
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = new HashMap<>();

        StringToIntegerConverter high = new StringToIntegerConverter();
        LowerPriorityStringToIntegerConverter low = new LowerPriorityStringToIntegerConverter();

        // Add low priority first.
        SmallRyeConfigBuilder.addConverter(Integer.class, low, map);
        // Add high priority – should replace.
        SmallRyeConfigBuilder.addConverter(Integer.class, high, map);

        SmallRyeConfigBuilder.ConverterWithPriority result = map.get(Integer.class);
        assertNotNull(result);
        assertSame(high, result.getConverter());
    }

    @Test
    public void testGetValidatorWithDiscoveredFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // No discovered validator – should return EMPTY (which is the default).
        assertSame(ConfigValidator.EMPTY, builder.getValidator());

        // Set a custom validator and verify it is returned.
        DummyValidator custom = new DummyValidator();
        builder.withValidator(custom);
        assertSame(custom, builder.getValidator());

        // Enable discovered validator flag – ServiceLoader will find none, so EMPTY is returned.
        builder.setAddDiscoveredValidator(true);
        assertSame(ConfigValidator.EMPTY, builder.getValidator());
    }

    @Test
    public void testGetDefaultSourcesIncludesSystemAndProperties() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> defaults = builder.getDefaultSources();

        // The method should never return null.
        assertNotNull(defaults);
        // At least the system sources (SysPropConfigSource, EnvConfigSource) are expected.
        // The exact number may vary depending on the runtime environment, so we just assert non‑empty.
        assertTrue(defaults.size() >= 2);
    }

    @Test
    public void testDiscoverSourcesReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> discovered = builder.discoverSources();
        // In the isolated test environment there should be no services.
        assertNotNull(discovered);
        assertTrue(discovered.isEmpty());
    }

    @Test
    public void testDiscoverConvertersReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<Converter<?>> converters = builder.discoverConverters();
        assertNotNull(converters);
        assertTrue(converters.isEmpty());
    }

    @Test
    public void testDiscoverInterceptorsReturnsEmptyWhenNoServices() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<InterceptorWithPriority> interceptors = builder.discoverInterceptors();
        assertNotNull(interceptors);
        assertTrue(interceptors.isEmpty());
    }

    @Test
    public void testGetDefaultInterceptorsOrderAndPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default interceptors list is built lazily.
        List<InterceptorWithPriority> defaults = builder.getDefaultInterceptors();

        // Verify that we have the expected number of default interceptors (5 as per the source).
        assertEquals(5, defaults.size());

        // Verify that priorities are in ascending order after sorting.
        List<Integer> priorities = new ArrayList<>();
        for (InterceptorWithPriority iwp : defaults) {
            priorities.add(iwp.getPriority());
        }
        List<Integer> sorted = new ArrayList<>(priorities);
        Collections.sort(sorted);
        assertEquals(sorted, priorities);
    }

    @Test
    public void testCustomizersAreAppliedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        final AtomicBoolean invoked = new AtomicBoolean(false);
        SmallRyeConfigBuilderCustomizer customizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                // Add a source to prove the customizer was called.
                b.withSources(new DummyConfigSource("customizer-source", 999));
                invoked.set(true);
            }

            @Override
            public int priority() {
                return 10;
            }
        };

        builder.withCustomizers(customizer);
        // Build should invoke the customizer.
        SmallRyeConfig config = builder.build();
        assertTrue("Customizer should have been invoked", invoked.get());

        // The source added by the customizer must be present in the final builder state.
        assertTrue(builder.getSources().stream()
                .anyMatch(s -> "customizer-source".equals(s.getName())));
        // Ensure the build process itself does not throw.
        assertNotNull(config);
    }

    @Test
    public void testClassLoaderIsSetCorrectly() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }
}
