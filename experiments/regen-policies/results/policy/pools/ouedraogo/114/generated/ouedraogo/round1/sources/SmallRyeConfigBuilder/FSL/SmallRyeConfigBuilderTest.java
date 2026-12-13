package io.smallrye.config;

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
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntFunction;
import java.util.OptionalInt;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilderTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                               */
    /* --------------------------------------------------------------------- */

    // Minimal ConfigSource implementation
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties = new HashMap<>();

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String name) {
            return properties.get(name);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        void put(String key, String value) {
            properties.put(key, value);
        }
    }

    // Minimal ConfigSourceProvider implementation
    static class SimpleConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        SimpleConfigSourceProvider(ConfigSource... sources) {
            this.sources = Arrays.asList(sources);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return sources;
        }
    }

    // Minimal ConfigSourceInterceptor implementation
    static class NoOpInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    // Minimal ConfigSourceInterceptorFactory implementation
    static class FixedPriorityInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final int priority;

        FixedPriorityInterceptorFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new NoOpInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    // Simple Converter implementations with different @Priority values
    @Priority(50)
    static class LowPriorityStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value.toUpperCase();
        }
    }

    @Priority(200)
    static class HighPriorityStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value.toLowerCase();
        }
    }

    // Simple Integer converter without @Priority (defaults to 100)
    static class DefaultPriorityIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Simple SecretKeysHandler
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

    // Simple SecretKeysHandlerFactory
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

    // Simple ConfigSourceFactory returning an empty list
    static class EmptyConfigSourceFactory implements ConfigSourceFactory {
        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.empty();
        }
    }

    // Simple ConfigValidator implementation
    static class NoOpValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            // no validation
        }

        @Override
        public ConfigValidator EMPTY() {
            return this;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests                                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddDiscoveredFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDiscoveredCustomizers()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .addDiscoveredSecretKeysHandlers()
                .addDiscoveredValidator();

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testSetAddFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(true)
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

    @Test
    public void testWithSourcesVarargsAndProvider() {
        SimpleConfigSource src1 = new SimpleConfigSource("src1", 100);
        SimpleConfigSource src2 = new SimpleConfigSource("src2", 200);
        SimpleConfigSourceProvider provider = new SimpleConfigSourceProvider(src2);

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(src1)
                .withSources(provider);

        assertThat(builder.getSources(), contains(src1));
        assertThat(builder.getSourceProviders(), contains(provider));
    }

    @Test
    public void testWithConfigSourceFactory() {
        EmptyConfigSourceFactory factory = new EmptyConfigSourceFactory();
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(factory);

        // The builder should wrap the factory into a ConfigurableConfigSource
        assertEquals(1, builder.getSources().size());
        assertTrue(builder.getSources().get(0).getClass().getSimpleName().contains("ConfigurableConfigSource"));
    }

    @Test
    public void testWithInterceptorsAndFactories() {
        NoOpInterceptor interceptor = new NoOpInterceptor();
        FixedPriorityInterceptorFactory factory = new FixedPriorityInterceptorFactory(123);

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withInterceptors(interceptor)
                .withInterceptorFactories(factory);

        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());

        // Verify that the interceptor added directly has default priority (as per factory logic)
        InterceptorWithPriority direct = list.stream()
                .filter(i -> i.getInterceptor(null).getClass() == NoOpInterceptor.class)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Direct interceptor not found"));
        assertThat(direct.getPriority(), is(InterceptorWithPriority.DEFAULT_PRIORITY));

        // Verify that the factory‑based interceptor respects the supplied priority
        InterceptorWithPriority fromFactory = list.stream()
                .filter(i -> i.getPriority() == 123)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Factory interceptor not found"));
        assertThat(fromFactory.getPriority(), is(123));
    }

    @Test
    public void testWithConvertersPriorityResolution() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withConverters(new Converter<?>[]{
                        new LowPriorityStringConverter(),
                        new HighPriorityStringConverter(),
                        new DefaultPriorityIntegerConverter()
                });

        Map<Type, ConverterWithPriority> map = builder.getConverters();

        // String type should be bound to the high‑priority converter
        ConverterWithPriority stringConv = map.get(String.class);
        assertNotNull(stringConv);
        assertTrue(stringConv.getConverter() instanceof HighPriorityStringConverter);

        // Integer type should be bound to the default‑priority converter
        ConverterWithPriority intConv = map.get(Integer.class);
        assertNotNull(intConv);
        assertTrue(intConv.getConverter() instanceof DefaultPriorityIntegerConverter);
    }

    @Test
    public void testWithConverterMethodAndStaticAddConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // use the instance method
        builder.withConverter(String.class, 300, new HighPriorityStringConverter());

        // use the static helper
        SmallRyeConfigBuilder.addConverter(Integer.class, 400, new DefaultPriorityIntegerConverter(),
                builder.getConverters());

        Map<Type, ConverterWithPriority> map = builder.getConverters();

        ConverterWithPriority stringConv = map.get(String.class);
        assertNotNull(stringConv);
        assertEquals(300, stringConv.priority);
        assertTrue(stringConv.getConverter() instanceof HighPriorityStringConverter);

        ConverterWithPriority intConv = map.get(Integer.class);
        assertNotNull(intConv);
        assertEquals(400, intConv.priority);
        assertTrue(intConv.getConverter() instanceof DefaultPriorityIntegerConverter);
    }

    @Test
    public void testWithProfileEnablesDefaultInterceptorsAndStoresProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withProfile("dev,prod");

        assertTrue(builder.isAddDefaultInterceptors());
        assertThat(builder.getProfiles(), containsInAnyOrder("dev", "prod"));
    }

    @Test
    public void testWithSecretKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeys("keyA", "keyB", "keyA"); // duplicate should be ignored

        // The internal set is not exposed directly, but we can verify through reflection
        Set<String> secretKeys = (Set<String>) getPrivateField(builder, "secretKeys");
        assertThat(secretKeys, containsInAnyOrder("keyA", "keyB"));
        assertEquals(2, secretKeys.size());
    }

    @Test
    public void testWithDefaultValuesAndValidateUnknown() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("my.prop", "value1")
                .withDefaultValues(Collections.singletonMap("my.other", "value2"))
                .withValidateUnknown(false);

        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("value1", defaults.get("my.prop"));
        assertEquals("value2", defaults.get("my.other"));
        assertEquals("false", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    @Test
    public void testMappingIgnorePath() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withMappingIgnore("foo.*")
                .withMappingIgnore("bar.**");

        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertThat(ignored, containsInAnyOrder("foo.*", "bar.**"));
    }

    @Test
    public void testValidatorDiscoveryReturnsEmptyWhenNoService() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDiscoveredValidator(true);

        ConfigValidator validator = builder.getValidator();
        assertNotNull(validator);
        // The builder falls back to ConfigValidator.EMPTY when no service is found
        assertSame(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testCustomizersAreAppliedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        AtomicBoolean customizerCalled = new AtomicBoolean(false);
        SmallRyeConfigBuilderCustomizer customizer = new SmallRyeConfigBuilderCustomizer() {
            @Override
            public void configBuilder(SmallRyeConfigBuilder b) {
                b.withDefaultValue("custom.key", "customValue");
                customizerCalled.set(true);
            }

            @Override
            public int priority() {
                return 5;
            }
        };

        builder.withCustomizers(customizer);
        // build should invoke the customizer
        builder.build();

        assertTrue(customizerCalled.get());
        assertEquals("customValue", builder.getDefaultValues().get("custom.key"));
    }

    @Test
    public void testSecretKeysHandlersRegistration() {
        SimpleSecretKeysHandler handler = new SimpleSecretKeysHandler("handler1");
        SimpleSecretKeysHandlerFactory factory = new SimpleSecretKeysHandlerFactory("factory1");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeysHandlers(handler)
                .withSecretKeyHandlerFactories(factory);

        List<SecretKeysHandlerWithName> list = (List<SecretKeysHandlerWithName>) getPrivateField(builder, "secretKeysHandlers");
        assertEquals(2, list.size());

        // Verify that the names are correctly stored
        Set<String> names = new HashSet<>();
        for (SecretKeysHandlerWithName w : list) {
            names.add(w.getName());
        }
        assertThat(names, containsInAnyOrder("handler1", "factory1"));
    }

    @Test
    public void testClassLoaderConfiguration() {
        ClassLoader custom = Thread.currentThread().getContextClassLoader();
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .forClassLoader(custom);

        assertSame(custom, builder.getClassLoader());
    }

    /* --------------------------------------------------------------------- */
    /* Utility to access private fields via reflection                      */
    /* --------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
