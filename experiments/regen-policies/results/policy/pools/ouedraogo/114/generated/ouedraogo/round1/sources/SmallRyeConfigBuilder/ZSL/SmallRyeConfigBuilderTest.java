package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigValidator;


import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigValidator;
import org.eclipse.microprofile.config.spi.ConfigValidator.ConfigValidationException;
import org.junit.Test;
import jakarta.annotation.Priority;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper dummy implementations ---------- */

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

    static class DummyConfigSourceProvider implements ConfigSourceProvider {
        private final ConfigSource source;

        DummyConfigSourceProvider(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return Collections.singleton(source);
        }
    }

    static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        DummyConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }
    }

    static class DummyInterceptor implements ConfigSourceInterceptor {
        private final String id;

        DummyInterceptor(String id) {
            this.id = id;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyInterceptor{" + id + '}';
        }
    }

    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final ConfigSourceInterceptor interceptor;
        private final int priority;

        DummyInterceptorFactory(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = interceptor;
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return interceptor;
        }

        @Override
        public java.util.OptionalInt getPriority() {
            return java.util.OptionalInt.of(priority);
        }
    }

    static class DummyValidator implements ConfigValidator {
        boolean called = false;

        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) throws ConfigValidationException {
            called = true;
        }

        @Override
        public ConfigValidator EMPTY = this;
    }

    static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Priority(300)
    static class HighPriorityConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    static class DummyCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final int priority;
        private final List<String> log;

        DummyCustomizer(int priority, List<String> log) {
            this.priority = priority;
            this.log = log;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            log.add("customizer-" + priority);
        }

        @Override
        public int priority() {
            return priority;
        }
    }

    static class DummySecretKeysHandler implements SecretKeysHandler {
        private final String name;

        DummySecretKeysHandler(String name) {
            this.name = name;
        }

        @Override
        public String decode(String secret) {
            return secret;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    static class DummySecretKeysHandlerFactory implements SecretKeysHandlerFactory {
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

    /* ---------- Tests ---------- */

    @Test
    public void testFlagMethodsChainabilityAndGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        assertSame(builder, builder.addDiscoveredCustomizers());
        assertSame(builder, builder.addDiscoveredSources());
        assertSame(builder, builder.addDiscoveredConverters());
        assertSame(builder, builder.addDiscoveredInterceptors());
        assertSame(builder, builder.addDiscoveredSecretKeysHandlers());
        assertSame(builder, builder.addDiscoveredValidator());

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testWithCustomizersAndBuildAppliesInPriorityOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> callOrder = new ArrayList<>();

        // lower priority first, higher later
        builder.withCustomizers(
                new DummyCustomizer(10, callOrder),
                new DummyCustomizer(30, callOrder),
                new DummyCustomizer(20, callOrder));

        SmallRyeConfig config = builder.build();

        // Ensure that the config was built (non‑null)
        assertNotNull(config);

        // Expected order: 10,20,30 because of sorting by priority
        assertEquals(Arrays.asList("customizer-10", "customizer-20", "customizer-30"), callOrder);
    }

    @Test
    public void testWithSourcesAndProvidersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src1 = new DummyConfigSource("src1", 100, Collections.singletonMap("a", "1"));
        ConfigSource src2 = new DummyConfigSource("src2", 200, Collections.singletonMap("b", "2"));
        ConfigSource src3 = new DummyConfigSource("src3", 300, Collections.singletonMap("c", "3"));

        // add as varargs
        builder.withSources(src1);
        // add as collection
        builder.withSources(Arrays.asList(src2));
        // add via provider
        builder.withSources(new DummyConfigSourceProvider(src3));
        // add via factory
        builder.withSources(new DummyConfigSourceFactory(src1));

        // Verify direct sources list
        List<ConfigSource> sources = builder.getSources();
        // src1 added twice (once directly, once via factory) and src2 once
        assertEquals(3, sources.size());
        assertTrue(sources.contains(src1));
        assertTrue(sources.contains(src2));

        // Verify provider list
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size());
        assertTrue(providers.get(0) instanceof DummyConfigSourceProvider);
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSourceInterceptor int1 = new DummyInterceptor("int1");
        ConfigSourceInterceptor int2 = new DummyInterceptor("int2");
        ConfigSourceInterceptorFactory fac1 = new DummyInterceptorFactory(new DummyInterceptor("fac1"), 250);
        ConfigSourceInterceptorFactory fac2 = new DummyInterceptorFactory(new DummyInterceptor("fac2"), 150);

        builder.withInterceptors(int1, int2);
        builder.withInterceptorFactories(fac1, fac2);

        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals(4, interceptors.size());

        // Check that priorities are set correctly (factory priorities are used)
        List<Integer> priorities = interceptors.stream()
                .map(SmallRyeConfigBuilder.InterceptorWithPriority::getPriority)
                .collect(Collectors.toList());

        assertTrue(priorities.contains(250));
        assertTrue(priorities.contains(150));
        // default priority for plain interceptors is DEFAULT_PRIORITY (which is 0)
        assertTrue(priorities.contains(0));
    }

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler1 = new DummySecretKeysHandler("handler1");
        SecretKeysHandlerFactory factory1 = new DummySecretKeysHandlerFactory("factory1");

        builder.withSecretKeysHandlers(handler1);
        builder.withSecretKeyHandlerFactories(factory1);

        // Access internal list via reflection (since it's private)
        List<SmallRyeConfigBuilder.SecretKeysHandlerWithName> list = new ArrayList<>();
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            list = (List<SmallRyeConfigBuilder.SecretKeysHandlerWithName>) f.get(builder);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        assertEquals(2, list.size());
        Set<String> names = list.stream()
                .map(SmallRyeConfigBuilder.SecretKeysHandlerWithName::getName)
                .collect(Collectors.toSet());
        assertTrue(names.containsAll(Arrays.asList("handler1", "factory1")));
    }

    @Test
    public void testWithProfileAddsDefaultInterceptorsFlagAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertEquals(Arrays.asList("dev", "test", "prod"), builder.getProfiles());
    }

    @Test
    public void testWithSecretKeysAddsKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        // access private field via reflection
        Set<String> secretKeys = null;
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
            f.setAccessible(true);
            secretKeys = (Set<String>) f.get(builder);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
        assertNotNull(secretKeys);
        assertEquals(new HashSet<>(Arrays.asList("key1", "key2")), secretKeys);
    }

    @Test
    public void testWithDefaultValuesAndValidateUnknown() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("name1", "value1");
        Map<String, String> map = new HashMap<>();
        map.put("name2", "value2");
        builder.withDefaultValues(map);

        // validate mapping unknown adds a default value entry
        builder.withValidateUnknown(false);

        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(3, defaults.size());
        assertEquals("value1", defaults.get("name1"));
        assertEquals("value2", defaults.get("name2"));
        assertEquals("false", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testWithValidatorAndDiscoveryFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator validator = new DummyValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());

        // when discovery flag is on and no service is present, EMPTY is returned
        builder.setAddDiscoveredValidator(true);
        ConfigValidator discovered = builder.getValidator();
        assertNotNull(discovered);
        // Since we have no ServiceLoader entries, it should be EMPTY (same instance as builder's EMPTY)
        assertSame(ConfigValidator.EMPTY, discovered);
    }

    @Test
    public void testAddConverterStaticMethodPriorityLogic() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // lower priority converter for Integer
        Converter<Integer> low = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // higher priority converter for Integer
        Converter<Integer> high = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value) + 1;
            }
        };

        // add low priority via static method (default priority 100)
        SmallRyeConfigBuilder.addConverter(Integer.class, low, builder.getConverters());

        // add high priority via explicit priority 200
        SmallRyeConfigBuilder.addConverter(Integer.class, 200, high, builder.getConverters());

        SmallRyeConfigBuilder.ConverterWithPriority stored = builder.getConverters().get(Integer.class);
        assertNotNull(stored);
        assertEquals(200, stored.priority);
        assertSame(high, stored.getConverter());
    }

    @Test
    public void testGetDefaultInterceptorsCount() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> defaults = builder.getDefaultInterceptors();
        // According to the implementation there are 5 default interceptors
        assertEquals(5, defaults.size());
    }

    @Test
    public void testBooleanFlagSettersAndGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.setAddDefaultSources(false);
        builder.setAddSystemSources(true);
        builder.setAddPropertiesSources(false);
        builder.setAddDefaultInterceptors(true);
        builder.setAddDiscoveredSources(false);
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredInterceptors(false);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        builder.setAddDiscoveredValidator(false);

        assertFalse(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testMappingBuilderIgnorePath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingIgnore("foo.*");
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(Collections.singletonList("foo.*"), ignored);
    }

    @Test
    public void testClassLoaderSetter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }

    @Test
    public void testBuildCreatesConfigInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // verify that config contains the same classloader as builder
        assertSame(builder.getClassLoader(), config.getClass().getClassLoader());
    }
}
