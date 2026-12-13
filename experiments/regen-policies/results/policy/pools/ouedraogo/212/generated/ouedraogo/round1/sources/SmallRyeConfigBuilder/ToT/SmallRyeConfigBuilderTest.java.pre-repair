package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.Customizer;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import jakarta.annotation.Priority;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilderTest {

    /* ---------------------------------------------------------------------- */
    /* Helper dummy implementations                                            */
    /* ---------------------------------------------------------------------- */

    static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        DummyConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public String getValue(String name) {
            return props.get(name);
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

        DummyConfigSourceProvider(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return sources;
        }
    }

    static class DummyConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;

        DummyConfigSourceFactory(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(10);
        }
    }

    static class DummyConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value == null ? null : value.toUpperCase();
        }
    }

    @Priority(150)
    static class HighPriorityConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    static class DummyInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final int priority;

        DummyInterceptorFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    static class DummyValidator implements ConfigValidator {
        @Override
        public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            // no‑op
        }
    }

    static class DummySecretKeysHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return "decoded:" + secret;
        }

        @Override
        public String getName() {
            return "dummy";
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

    static class SimpleInterceptorContext implements ConfigSourceInterceptorContext {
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

    /* ---------------------------------------------------------------------- */
    /* 1. addConverter – priority handling                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddConverterRespectsPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // low priority converter for String (priority = 100 by default)
        builder.withConverter(String.class, 100, new DummyConverter());

        // higher priority converter for String (priority = 200)
        Converter<String> high = new DummyConverter() {
            @Override
            public String convert(String value) {
                return "high:" + value;
            }
        };
        builder.withConverter(String.class, 200, high);

        // lower priority should NOT replace
        Converter<String> low = new DummyConverter() {
            @Override
            public String convert(String value) {
                return "low:" + value;
            }
        };
        builder.withConverter(String.class, 50, low);

        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        SmallRyeConfigBuilder.ConverterWithPriority stored = map.get(String.class);
        assertNotNull(stored);
        assertEquals(200, stored.priority);
        // verify the stored converter is the high‑priority instance
        assertSame(high, stored.getConverter());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. MappingBuilder – defaults and ignored paths                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMappingBuilderAddsDefaultsAndIgnoredPaths() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // create a ConfigClass with a property default
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "defaultVal");
        ConfigClass cfgClass = new ConfigClass(Object.class, "") {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // invoke mapping
        builder.withMapping(cfgClass);

        // defaultValues should now contain the mapping property
        assertEquals("defaultVal", builder.getDefaultValues().get("my.prop"));

        // because prefix is empty, ignored path should be "*"
        Set<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertTrue(ignored.contains("*"));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. withProfile – profile handling and default interceptor flag         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithProfileEnablesDefaultInterceptorsAndStoresProfile() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");

        assertTrue("addDefaultInterceptors flag must be true after withProfile()", builder.isAddDefaultInterceptors());
        assertThat(builder.getProfiles(), contains("dev"));
    }

    /* ---------------------------------------------------------------------- */
    /* 4. InterceptorWithPriority – ordering semantics                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testInterceptorWithPriorityOrdering() {
        InterceptorWithPriority low = new InterceptorWithPriority(new DummyInterceptorFactory(100));
        InterceptorWithPriority high = new InterceptorWithPriority(new DummyInterceptorFactory(200));

        List<InterceptorWithPriority> list = new ArrayList<>();
        list.add(low);
        list.add(high);
        Collections.sort(list); // should order by priority ascending

        assertSame(low, list.get(0));
        assertSame(high, list.get(1));
        assertTrue(high.compareTo(low) > 0);
    }

    /* ---------------------------------------------------------------------- */
    /* 5. withValidator – custom validator handling                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithValidatorOverridesDefault() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        DummyValidator validator = new DummyValidator();

        builder.withValidator(validator);
        assertSame("Validator set via withValidator must be returned", validator, builder.getValidator());

        // ensure that discovery flag does NOT replace it
        builder.setAddDiscoveredValidator(true);
        assertSame("When custom validator is set, discovery must not override it", validator, builder.getValidator());
    }

    /* ---------------------------------------------------------------------- */
    /* 6. Boolean flag setters/getters                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testBooleanFlagSettersAndGetters() {
        SmallRyeConfigBuilder b = new SmallRyeConfigBuilder();

        b.setAddDefaultSources(true);
        b.setAddSystemSources(true);
        b.setAddPropertiesSources(true);
        b.setAddDefaultInterceptors(true);
        b.setAddDiscoveredSources(true);
        b.setAddDiscoveredConverters(true);
        b.setAddDiscoveredInterceptors(true);
        b.setAddDiscoveredSecretKeysHandlers(true);
        b.setAddDiscoveredValidator(true);

        assertTrue(b.isAddDefaultSources());
        assertTrue(b.isAddSystemSources());
        assertTrue(b.isAddPropertiesSources());
        assertTrue(b.isAddDefaultInterceptors());
        assertTrue(b.isAddDiscoveredSources());
        assertTrue(b.isAddDiscoveredConverters());
        assertTrue(b.isAddDiscoveredInterceptors());
        assertTrue(b.isAddDiscoveredSecretKeysHandlers());
        assertTrue(b.isAddDiscoveredValidator());
    }

    /* ---------------------------------------------------------------------- */
    /* 7. withSources – various overloads                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithSourcesOverloads() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src1 = new DummyConfigSource("src1", 100, Map.of("a", "1"));
        ConfigSource src2 = new DummyConfigSource("src2", 200, Map.of("b", "2"));
        builder.withSources(src1, src2);
        assertEquals(2, builder.getSources().size());

        // collection overload
        List<ConfigSource> collection = List.of(
                new DummyConfigSource("c1", 300, Map.of("c", "3")),
                new DummyConfigSource("c2", 400, Map.of("d", "4"))
        );
        builder.withSources(collection);
        assertEquals(4, builder.getSources().size());

        // provider overload
        ConfigSourceProvider provider = new DummyConfigSourceProvider(
                new DummyConfigSource("p1", 500, Map.of("e", "5"))
        );
        builder.withSources(provider);
        assertEquals(1, builder.getSourceProviders().size());

        // factory overload
        ConfigSourceFactory factory = new DummyConfigSourceFactory(
                new DummyConfigSource("f1", 600, Map.of("f", "6"))
        );
        builder.withSources(factory);
        assertEquals(5, builder.getSources().size()); // factory adds one more source
    }

    /* ---------------------------------------------------------------------- */
    /* 8. withInterceptors and withInterceptorFactories                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSourceInterceptor interceptor = new DummyInterceptor();
        builder.withInterceptors(interceptor);
        assertEquals(1, builder.getInterceptors().size());

        ConfigSourceInterceptorFactory factory = new DummyInterceptorFactory(123);
        builder.withInterceptorFactories(factory);
        assertEquals(2, builder.getInterceptors().size());
    }

    /* ---------------------------------------------------------------------- */
    /* 9. withSecretKeysHandlers and withSecretKeyHandlerFactories              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSecretKeysHandlersRegistration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler = new DummySecretKeysHandler();
        builder.withSecretKeysHandlers(handler);
        assertEquals(1, builder.secretKeysHandlers.size());

        SecretKeysHandlerFactory factory = new DummySecretKeysHandlerFactory();
        builder.withSecretKeyHandlerFactories(factory);
        assertEquals(2, builder.secretKeysHandlers.size());
    }

    /* ---------------------------------------------------------------------- */
    /* 10. withValidateUnknown – default value injection                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithValidateUnknownAddsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withValidateUnknown(false);
        String key = SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN;
        assertTrue(builder.getDefaultValues().containsKey(key));
        assertEquals("false", builder.getDefaultValues().get(key));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. build – produces a SmallRyeConfig instance without customizers      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testBuildCreatesSmallRyeConfig() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addSystemSources()
                .addPropertiesSources();

        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // basic sanity: config must contain the built‑in profile property list (may be empty)
        assertNotNull(config.getProfiles());
    }

    /* ---------------------------------------------------------------------- */
    /* 12. MappingBuilder – mappingInstance handling                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMappingInstanceStoresInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ConfigClass cfgClass = new ConfigClass(String.class, "pref");

        String instance = "myInstance";
        builder.getMappingsBuilder().mappingInstance(cfgClass, instance);

        Map<ConfigClass, Object> instances = builder.getMappingsBuilder().getMappingsInstances();
        assertEquals(1, instances.size());
        assertSame(instance, instances.get(cfgClass));
    }

    /* ---------------------------------------------------------------------- */
    /* 13. MappingBuilder – ignoredPath validation                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIgnoredPathAddsToBuilder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingIgnore("foo.bar");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains("foo.bar"));
    }

    /* ---------------------------------------------------------------------- */
    /* 14. withConverters (array) – type detection fallback                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testWithConvertersArrayAddsConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        Converter<Integer> intConv = new HighPriorityConverter();
        builder.withConverters(new Converter<?>[]{intConv});

        // The converter type for HighPriorityConverter is Integer (via Converters.getConverterType)
        // Since we cannot inspect the internal resolution, we just ensure a converter was stored.
        assertFalse(builder.getConverters().isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /* 15. getDefaultSources – should contain system and property sources     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetDefaultSourcesContainsSystemAndProperties() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<ConfigSource> defaults = builder.getDefaultSources();

        // At least the system sources (SysPropConfigSource & EnvConfigSource) should be present.
        assertTrue("Default sources should contain at least two entries", defaults.size() >= 2);
        List<String> names = defaults.stream().map(ConfigSource::getName).collect(Collectors.toList());
        assertThat(names, hasItem(containsString("sys"))); // SysPropConfigSource name contains "sys"
        assertThat(names, hasItem(containsString("env"))); // EnvConfigSource name contains "env"
    }
}
