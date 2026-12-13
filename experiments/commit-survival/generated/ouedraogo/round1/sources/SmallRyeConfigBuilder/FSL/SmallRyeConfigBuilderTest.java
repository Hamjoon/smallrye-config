package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.SmallRyeConfig;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /* ---------- Helper Classes ---------- */

    @Priority(250)
    public static class HighPriorityConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class DefaultPriorityConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    public static class SimpleInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    public static class SimpleInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new SimpleInterceptor();
        }
    }

    public static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        public DummyConfigSource(String name, int ordinal, Map<String, String> props) {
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

    public static class DummyConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        public DummyConfigSourceProvider(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    public static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        public DummyConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }
    }

    public static class SimpleSecretKeysHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return "decoded-" + secret;
        }

        @Override
        public String getName() {
            return "simple";
        }
    }

    public static class SimpleSecretKeysHandlerFactory implements SecretKeysHandlerFactory {
        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new SimpleSecretKeysHandler();
        }

        @Override
        public String getName() {
            return "factory";
        }
    }

    public static class SimpleValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            // no-op
        }

        @Override
        public ConfigValidator EMPTY = this;
    }

    public static class RecordingCustomizer implements SmallRyeConfigBuilderCustomizer {
        boolean invoked = false;

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            invoked = true;
        }

        @Override
        public int priority() {
            return 10;
        }
    }

    /* ---------- Tests ---------- */

    @Test
    public void testAddDiscoveredFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertFalse(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertFalse(builder.isAddDiscoveredValidator());

        builder.addDiscoveredCustomizers()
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
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDefaultSources(true)
                .setAddDefaultInterceptors(true)
                .setAddDiscoveredSources(true)
                .setAddDiscoveredConverters(true)
                .setAddDiscoveredInterceptors(true)
                .setAddDiscoveredSecretKeysHandlers(true)
                .setAddDiscoveredValidator(true);

        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testWithSourcesAddsConfigSource() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSource src = new DummyConfigSource("test-src", 100, Collections.singletonMap("k", "v"));
        builder.withSources(src);
        assertEquals(1, builder.getSources().size());
        assertSame(src, builder.getSources().get(0));
    }

    @Test
    public void testWithSourceProviderAddsProvider() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSource src = new DummyConfigSource("provider-src", 200, Collections.emptyMap());
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider(src);
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    @Test
    public void testWithConfigSourceFactoryAddsWrappedSource() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyConfigSource src = new DummyConfigSource("factory-src", 300, Collections.emptyMap());
        DummyConfigSourceFactory factory = new DummyConfigSourceFactory(src);
        builder.withSources(factory);
        // The factory is wrapped into a ConfigurableConfigSource, so we only verify that a source was added.
        assertEquals(1, builder.getSources().size());
    }

    @Test
    public void testConverterAdditionAndPriorityResolution() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add a converter without explicit priority – should use annotation (250)
        HighPriorityConverter highPriConv = new HighPriorityConverter();
        SmallRyeConfigBuilder.addConverter(String.class, highPriConv, builder.getConverters());
        ConverterWithPriority stored = builder.getConverters().get(String.class);
        assertNotNull(stored);
        assertEquals(250, stored.priority);

        // Add a lower priority converter for same type – should be ignored
        DefaultPriorityConverter defaultConv = new DefaultPriorityConverter();
        SmallRyeConfigBuilder.addConverter(String.class, defaultConv, builder.getConverters());
        stored = builder.getConverters().get(String.class);
        assertEquals(250, stored.priority); // unchanged

        // Add a higher priority converter explicitly via withConverter
        builder.withConverter(Integer.class, 300, defaultConv);
        stored = builder.getConverters().get(Integer.class);
        assertNotNull(stored);
        assertEquals(300, stored.priority);
    }

    @Test
    public void testWithInterceptorsAddsBothKinds() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleInterceptor interceptor = new SimpleInterceptor();
        SimpleInterceptorFactory factory = new SimpleInterceptorFactory();

        builder.withInterceptors(interceptor);
        builder.withInterceptorFactories(factory);

        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());

        // Verify that the priorities are set (default priority is 100 if not overridden)
        for (InterceptorWithPriority iwp : list) {
            assertTrue(iwp.getPriority() >= 0);
        }
    }

    @Test
    public void testInterceptorWithPriorityComparison() {
        InterceptorWithPriority low = new InterceptorWithPriority(new SimpleInterceptorFactory() {
            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(100);
            }
        });
        InterceptorWithPriority high = new InterceptorWithPriority(new SimpleInterceptorFactory() {
            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(200);
            }
        });
        assertTrue(high.compareTo(low) > 0);
        assertTrue(low.compareTo(high) < 0);
    }

    @Test
    public void testSecretKeysHandlerWithNameWrapsHandlerAndFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SimpleSecretKeysHandler handler = new SimpleSecretKeysHandler();
        SimpleSecretKeysHandlerFactory factory = new SimpleSecretKeysHandlerFactory();

        builder.withSecretKeysHandlers(handler);
        builder.withSecretKeyHandlerFactories(factory);

        List<SecretKeysHandlerWithName> list = builder.secretKeysHandlers;
        assertEquals(2, list.size());

        // Verify that we can retrieve the underlying handler name
        Set<String> names = list.stream().map(SecretKeysHandlerWithName::getName).collect(Collectors.toSet());
        assertTrue(names.contains("simple"));
        assertTrue(names.contains("factory"));
    }

    @Test
    public void testWithProfileEnablesDefaultInterceptorsAndStoresProfile() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());
    }

    @Test
    public void testWithSecretKeysStoresKeys() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        assertTrue(builder.secretKeys.containsAll(Arrays.asList("key1", "key2")));
    }

    @Test
    public void testDefaultValuesManagement() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValue("a", "1");
        Map<String, String> map = new HashMap<>();
        map.put("b", "2");
        map.put("c", "3");
        builder.withDefaultValues(map);

        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("1", defaults.get("a"));
        assertEquals("2", defaults.get("b"));
        assertEquals("3", defaults.get("c"));
    }

    @Test
    public void testValidatorHandling() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleValidator validator = new SimpleValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());

        // When discovered validator flag is false, discoverValidator() should not be called.
        builder.setAddDiscoveredValidator(false);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testCustomizersAreInvokedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        RecordingCustomizer customizer = new RecordingCustomizer();
        builder.withCustomizers(customizer);
        // Build a configuration – customizer should have been invoked.
        SmallRyeConfig config = builder.build();
        assertTrue(customizer.invoked);
        assertNotNull(config);
    }

    @Test
    public void testMappingBuilderAccess() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigMappingProvider.Builder mb = builder.getMappingsBuilder();
        assertNotNull(mb);
    }

    @Test
    public void testClassLoaderConfiguration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader custom = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
    }
}
