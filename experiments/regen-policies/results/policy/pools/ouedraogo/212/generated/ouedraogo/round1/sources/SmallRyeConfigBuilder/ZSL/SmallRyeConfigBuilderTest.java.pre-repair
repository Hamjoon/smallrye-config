package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.ConfigMappings.ConfigClass;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper stub implementations ---------- */

    // Simple ConfigSource implementation
    static class TestConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        TestConfigSource(String name, int ordinal, Map<String, String> properties) {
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

    // Simple ConfigSourceProvider implementation
    static class TestConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        TestConfigSourceProvider(List<ConfigSource> sources) {
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    // Simple ConfigSourceFactory implementation
    static class TestConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        TestConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(150);
        }
    }

    // Simple ConfigSourceInterceptor implementation
    static class TestInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // just return null for simplicity
            return null;
        }
    }

    // Simple ConfigSourceInterceptorFactory implementation
    static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final int priority;

        TestInterceptorFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new TestInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    // Simple Converter implementation with @Priority
    @Priority(200)
    static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Simple Converter without @Priority (default 100)
    static class StringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Simple ConfigValidator implementation
    static class TestValidator implements ConfigValidator {
        private final AtomicInteger callCount = new AtomicInteger();

        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            callCount.incrementAndGet();
        }

        @Override
        public ConfigValidator EMPTY() {
            return ConfigValidator.EMPTY;
        }

        int getCallCount() {
            return callCount.get();
        }
    }

    // Simple SecretKeysHandler implementation
    static class SimpleSecretHandler implements SecretKeysHandler {
        private final String name;

        SimpleSecretHandler(String name) {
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

    // Simple SecretKeysHandlerFactory implementation
    static class SimpleSecretHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;

        SimpleSecretHandlerFactory(String name) {
            this.name = name;
        }

        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new SimpleSecretHandler(name);
        }

        @Override
        public String getName() {
            return name;
        }
    }

    // Simple ConfigBuilderCustomizer implementation
    static class TestCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final int priority;
        private final List<String> called = new ArrayList<>();

        TestCustomizer(int priority) {
            this.priority = priority;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            called.add("called");
        }

        @Override
        public int priority() {
            return priority;
        }

        List<String> getCalls() {
            return called;
        }
    }

    /* ---------- Tests ---------- */

    @Test
    public void testWithCustomizersAreOrderedByPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        TestCustomizer low = new TestCustomizer(10);
        TestCustomizer high = new TestCustomizer(100);
        builder.withCustomizers(low, high);

        // Build should invoke customizers in priority order (high first)
        SmallRyeConfig config = builder.build();

        // Both customizers should have been called
        assertEquals(1, low.getCalls().size());
        assertEquals(1, high.getCalls().size());

        // Verify ordering by checking the order they appear in the internal list after sorting
        // (We cannot access the internal list directly, but we can infer ordering by side‑effects)
        // The higher‑priority customizer runs first, so its side‑effect should appear before the low one.
        // We'll simulate this by having each customizer add a marker to a shared list.
        List<String> markers = new ArrayList<>();
        TestCustomizer first = new TestCustomizer(200) {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                markers.add("first");
            }
        };
        TestCustomizer second = new TestCustomizer(100) {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                markers.add("second");
            }
        };
        SmallRyeConfigBuilder b2 = new SmallRyeConfigBuilder().withCustomizers(first, second);
        b2.build();
        assertEquals(Arrays.asList("first", "second"), markers);
    }

    @Test
    public void testWithConvertersAndPriorityResolution() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add a low‑priority String converter (default priority 100)
        builder.withConverters(new Converter<?>[]{ new StringConverter() });

        // Verify that the map contains String.class with priority 100
        Map<Type, ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class));
        assertEquals(100, getPriorityFromMap(map, String.class));

        // Add a higher‑priority Integer converter (priority 200 via @Priority)
        builder.withConverters(new Converter<?>[]{ new IntegerConverter() });

        // Verify that Integer.class is present with priority 200
        assertTrue(map.containsKey(Integer.class));
        assertEquals(200, getPriorityFromMap(map, Integer.class));

        // Add another Integer converter with lower priority (50) and ensure it does NOT replace the existing one
        Converter<Integer> lowPriIntConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return -1;
            }
        };
        // Manually invoke the static helper to simulate low‑priority addition
        SmallRyeConfigBuilder.addConverter(Integer.class, 50, lowPriIntConverter, map);
        // The stored converter should still be the one with priority 200
        assertEquals(200, getPriorityFromMap(map, Integer.class));
    }

    private int getPriorityFromMap(Map<Type, ConverterWithPriority> map, Type type) {
        ConverterWithPriority cp = map.get(type);
        try {
            java.lang.reflect.Field f = ConverterWithPriority.class.getDeclaredField("priority");
            f.setAccessible(true);
            return f.getInt(cp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testProfilesAndDefaultInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        builder.withProfiles(Arrays.asList("test", "prod"));

        List<String> profiles = builder.getProfiles();
        // The conversion keeps the same strings (the actual conversion logic is not under test)
        assertTrue(profiles.containsAll(Arrays.asList("dev", "test", "prod")));

        // Adding a profile should automatically enable default interceptors
        assertTrue(builder.isAddDefaultInterceptors());
    }

    @Test
    public void testSecretKeysAreStored() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");

        // Use reflection to access the private secretKeys field
        java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretKeys = (Set<String>) f.get(builder);
        assertEquals(new HashSet<>(Arrays.asList("key1", "key2")), secretKeys);
    }

    @Test
    public void testDefaultValuesManagement() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("foo", "bar");
        Map<String, String> map = new HashMap<>();
        map.put("hello", "world");
        builder.withDefaultValues(map);

        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("bar", defaults.get("foo"));
        assertEquals("world", defaults.get("hello"));
        assertEquals(2, defaults.size());
    }

    @Test
    public void testMappingBuilderAddsMappingAndIgnoresPath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MappingBuilder mb = builder.getMappingsBuilder();

        // Use a simple class as a mapping target
        class DummyConfig { }

        ConfigClass configClass = ConfigClass.configClass(DummyConfig.class, "dummy");
        builder.withMapping(configClass);
        mb.ignoredPath("ignored.path");

        // Verify the mapping is registered
        Set<ConfigClass> mappings = mb.getMappings();
        assertTrue(mappings.contains(configClass));

        // Verify the ignored path is stored
        Set<String> ignored = mb.getIgnoredPaths();
        assertTrue(ignored.contains("ignored.path"));
    }

    @Test
    public void testFlagSettersAndGetters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.setAddDefaultSources(true);
        builder.setAddSystemSources(true);
        builder.setAddPropertiesSources(true);
        builder.setAddDefaultInterceptors(true);
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        builder.setAddDiscoveredValidator(true);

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

    @Test
    public void testWithSourcesAndProviders() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src1 = new TestConfigSource("src1", 100, Collections.singletonMap("a", "1"));
        ConfigSource src2 = new TestConfigSource("src2", 200, Collections.singletonMap("b", "2"));
        builder.withSources(src1, src2);

        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size());
        assertTrue(sources.contains(src1));
        assertTrue(sources.contains(src2));

        ConfigSourceProvider provider = new TestConfigSourceProvider(Collections.singletonList(src1));
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        TestInterceptor interceptor = new TestInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());

        TestInterceptorFactory factory = new TestInterceptorFactory(250);
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());

        // Verify that priorities are stored correctly
        List<InterceptorWithPriority> list = builder.getInterceptors();
        int p1 = list.get(0).getPriority();
        int p2 = list.get(1).getPriority();
        // One of them should be 250 (from the factory) and the other default (100)
        assertTrue(p1 == 250 || p2 == 250);
    }

    @Test
    public void testSecretKeysHandlersRegistration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler = new SimpleSecretHandler("myHandler");
        SecretKeysHandlerFactory factory = new SimpleSecretHandlerFactory("myFactory");

        builder.withSecretKeysHandlers(handler);
        builder.withSecretKeyHandlerFactories(factory);

        // Use reflection to access the private list
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerWithName> list = (List<SecretKeysHandlerWithName>) f.get(builder);
            assertEquals(2, list.size());

            // Verify names are correctly exposed
            Set<String> names = new HashSet<>();
            for (SecretKeysHandlerWithName w : list) {
                names.add(w.getName());
            }
            assertTrue(names.contains("myHandler"));
            assertTrue(names.contains("myFactory"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testGetDefaultInterceptorsContainsExpectedFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The default interceptors are built lazily; just call the method
        List<InterceptorWithPriority> defaults = builder.getDefaultInterceptors();

        // There should be 5 default interceptors as defined in the source
        assertEquals(5, defaults.size());

        // Verify that priorities follow the expected ordering (lower number = higher priority)
        List<Integer> priorities = new ArrayList<>();
        for (InterceptorWithPriority iwp : defaults) {
            priorities.add(iwp.getPriority());
        }

        // Ensure the list is sorted according to the order they were added (not necessarily sorted by priority)
        // Check that each expected priority value is present
        assertTrue(priorities.contains(Priorities.LIBRARY + 200));      // profile interceptor
        assertTrue(priorities.contains(Priorities.LIBRARY + 200 - 1));  // relocate interceptor
        assertTrue(priorities.contains(Priorities.LIBRARY + 300));      // expression interceptor
        assertTrue(priorities.contains(Priorities.LIBRARY + 100));      // secret keys interceptor
        assertTrue(priorities.contains(Priorities.LIBRARY + 250));      // logging interceptor
    }

    @Test
    public void testValidatorRetrievalWithoutDiscovery() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        TestValidator validator = new TestValidator();
        builder.withValidator(validator);

        // Discovery flag is false, so the builder should return the explicitly set validator
        ConfigValidator result = builder.getValidator();
        assertSame(validator, result);
    }

    @Test
    public void testClassLoaderConfiguration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }
}
