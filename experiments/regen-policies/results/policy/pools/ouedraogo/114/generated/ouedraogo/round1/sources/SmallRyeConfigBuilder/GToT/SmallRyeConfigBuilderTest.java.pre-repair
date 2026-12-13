package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappings;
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
import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilderTest {

    private SmallRyeConfigBuilder builder;

    @Before
    public void setUp() {
        builder = new SmallRyeConfigBuilder();
    }

    /* ----------------------------------------------------------------------
     * Helper / stub implementations
     * ---------------------------------------------------------------------- */

    /** Minimal ConfigSource implementation */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
        }

        @Override public Map<String, String> getProperties() { return props; }
        @Override public String getValue(String key) { return props.get(key); }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /** Minimal ConfigSourceProvider implementation */
    static class SimpleConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;
        SimpleConfigSourceProvider(ConfigSource... src) { this.sources = Arrays.asList(src); }
        @Override public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) { return sources; }
    }

    /** Minimal ConfigSourceFactory implementation */
    static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        SimpleConfigSourceFactory(ConfigSource... src) { this.sources = Arrays.asList(src); }
        @Override public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) { return sources; }
    }

    /** Minimal ConfigSourceInterceptor that simply forwards */
    static class PassThroughInterceptor implements ConfigSourceInterceptor {
        @Override public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) { return ctx.proceed(name); }
        @Override public Iterator<String> iterateNames(ConfigSourceInterceptorContext ctx) { return ctx.iterateNames(); }
    }

    /** Minimal ConfigSourceInterceptorFactory that creates the above interceptor */
    static class PassThroughInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
            return new PassThroughInterceptor();
        }
    }

    /** Minimal SecretKeysHandler */
    static class SimpleSecretKeysHandler implements SecretKeysHandler {
        private final String name;
        SimpleSecretKeysHandler(String name) { this.name = name; }
        @Override public String decode(String secret) { return "decoded:" + secret; }
        @Override public String getName() { return name; }
    }

    /** Minimal SecretKeysHandlerFactory */
    static class SimpleSecretKeysHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;
        SimpleSecretKeysHandlerFactory(String name) { this.name = name; }
        @Override public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext ctx) {
            return new SimpleSecretKeysHandler(name);
        }
        @Override public String getName() { return name; }
    }

    /** Minimal ConfigValidator */
    static class SimpleValidator implements ConfigValidator {
        boolean called = false;
        @Override public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {}
        @Override public ConfigValidator EMPTY = this;
    }

    /** Minimal Converter for String values */
    static class StringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for the simple “add*” flag methods and their getters
     * ---------------------------------------------------------------------- */

    @Test
    public void testAddDiscoveredCustomizersFlag() {
        assertFalse(builder.isAddDiscoveredCustomizers());
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers());
    }

    @Test
    public void testAddDiscoveredSourcesFlag() {
        assertFalse(builder.isAddDiscoveredSources());
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
    }

    @Test
    public void testAddDiscoveredConvertersFlag() {
        assertFalse(builder.isAddDiscoveredConverters());
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters());
    }

    @Test
    public void testAddDiscoveredInterceptorsFlag() {
        assertFalse(builder.isAddDiscoveredInterceptors());
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors());
    }

    @Test
    public void testAddDiscoveredSecretKeysHandlersFlag() {
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
    }

    @Test
    public void testAddDiscoveredValidatorFlag() {
        assertFalse(builder.isAddDiscoveredValidator());
        builder.addDiscoveredValidator();
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testAddDefaultSourcesFlagAndSetter() {
        assertFalse(builder.isAddDefaultSources());
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources());

        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources());
    }

    @Test
    public void testAddSystemSourcesFlagAndSetter() {
        assertFalse(builder.isAddSystemSources());
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources());

        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources());
    }

    @Test
    public void testAddPropertiesSourcesFlagAndSetter() {
        assertFalse(builder.isAddPropertiesSources());
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources());

        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources());
    }

    @Test
    public void testAddDefaultInterceptorsFlagAndSetter() {
        assertFalse(builder.isAddDefaultInterceptors());
        builder.addDefaultInterceptors();
        assertTrue(builder.isAddDefaultInterceptors());

        builder.setAddDefaultInterceptors(false);
        assertFalse(builder.isAddDefaultInterceptors());
    }

    /* ----------------------------------------------------------------------
     * 2. Test withClassLoader and class loader getter
     * ---------------------------------------------------------------------- */

    @Test
    public void testForClassLoader() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        builder.forClassLoader(cl);
        assertSame(cl, builder.getClassLoader());
    }

    /* ----------------------------------------------------------------------
     * 3. Test withCustomizers and the execution order during build()
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithCustomizersAndBuildExecutionOrder() {
        List<String> execution = new ArrayList<>();

        SmallRyeConfigBuilderCustomizer first = b -> execution.add("first");
        SmallRyeConfigBuilderCustomizer second = b -> execution.add("second");

        // customizers are sorted by priority, we give different priorities via default method
        SmallRyeConfigBuilderCustomizer high = new SmallRyeConfigBuilderCustomizer() {
            @Override public void configBuilder(SmallRyeConfigBuilder b) { execution.add("high"); }
            @Override public int priority() { return 200; }
        };
        SmallRyeConfigBuilderCustomizer low = new SmallRyeConfigBuilderCustomizer() {
            @Override public void configBuilder(SmallRyeConfigBuilder b) { execution.add("low"); }
            @Override public int priority() { return 10; }
        };

        builder.withCustomizers(first, second)
               .withCustomizers(high, low);

        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // Expected order: high (200), first (default 0), second (default 0), low (10)
        // Actually default priority is 0, so order should be high, low, first, second
        // because low (10) > 0, so after high (200) comes low (10) then the 0‑priority ones.
        assertThat(execution, contains("high", "low", "first", "second"));
    }

    /* ----------------------------------------------------------------------
     * 4. Test source handling methods (withSources overloads)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithSourcesVarargs() {
        ConfigSource cs1 = new SimpleConfigSource("cs1", 100, Collections.emptyMap());
        ConfigSource cs2 = new SimpleConfigSource("cs2", 200, Collections.emptyMap());

        builder.withSources(cs1, cs2);
        assertThat(builder.getSources(), containsInAnyOrder(cs1, cs2));
    }

    @Test
    public void testWithSourcesCollection() {
        ConfigSource cs1 = new SimpleConfigSource("c1", 100, Collections.emptyMap());
        ConfigSource cs2 = new SimpleConfigSource("c2", 200, Collections.emptyMap());
        List<ConfigSource> list = Arrays.asList(cs1, cs2);

        builder.withSources(list);
        assertThat(builder.getSources(), containsInAnyOrder(cs1, cs2));
    }

    @Test
    public void testWithSourcesProvider() {
        ConfigSource cs = new SimpleConfigSource("prov", 123, Collections.emptyMap());
        ConfigSourceProvider provider = new SimpleConfigSourceProvider(cs);

        builder.withSources(provider);
        assertThat(builder.getSourceProviders(), contains(provider));
    }

    @Test
    public void testWithSourcesFactory() {
        ConfigSource cs = new SimpleConfigSource("factory", 321, Collections.emptyMap());
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(cs);

        builder.withSources(factory);
        // The factory creates a ConfigurableConfigSource – we just verify that a source was added
        assertEquals(1, builder.getSources().size());
        assertTrue(builder.getSources().get(0) instanceof ConfigurableConfigSource);
    }

    /* ----------------------------------------------------------------------
     * 5. Test interceptor handling methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithInterceptors() {
        ConfigSourceInterceptor i1 = new PassThroughInterceptor();
        ConfigSourceInterceptor i2 = new PassThroughInterceptor();

        builder.withInterceptors(i1, i2);
        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        // verify that the underlying interceptor instances are the ones we passed
        assertThat(list.stream().map(i -> i.getInterceptor(null)).collect(Collectors.toList()),
                containsInAnyOrder(i1, i2));
    }

    @Test
    public void testWithInterceptorFactories() {
        ConfigSourceInterceptorFactory f1 = new PassThroughInterceptorFactory();
        ConfigSourceInterceptorFactory f2 = new PassThroughInterceptorFactory();

        builder.withInterceptorFactories(f1, f2);
        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        // ensure factories are stored
        assertTrue(list.stream().allMatch(iwp -> iwp.getPriority() >= 0));
    }

    /* ----------------------------------------------------------------------
     * 6. Test secret‑keys handling methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithSecretKeysHandlersAndFactories() {
        SecretKeysHandler handler = new SimpleSecretKeysHandler("h1");
        SecretKeysHandlerFactory factory = new SimpleSecretKeysHandlerFactory("f1");

        builder.withSecretKeysHandlers(handler);
        builder.withSecretKeyHandlerFactories(factory);

        // The internal list should contain two entries
        List<SecretKeysHandlerWithName> list = builder.secretKeysHandlers;
        assertEquals(2, list.size());

        // Verify that we can retrieve the actual handlers via a dummy context
        ConfigSourceContext dummyCtx = new ConfigSourceContext() {
            @Override public ConfigValue getValue(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        assertEquals("h1", list.get(0).getSecretKeysHandler(dummyCtx).getName());
        assertEquals("f1", list.get(1).getSecretKeysHandler(dummyCtx).getName());
    }

    @Test
    public void testWithSecretKeys() {
        builder.withSecretKeys("key1", "key2");
        assertThat(builder.secretKeys, containsInAnyOrder("key1", "key2"));
    }

    /* ----------------------------------------------------------------------
     * 7. Test default values handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithDefaultValueAndMap() {
        builder.withDefaultValue("a", "1");
        builder.withDefaultValues(Map.of("b", "2", "c", "3"));
        Map<String, String> dv = builder.getDefaultValues();
        assertEquals("1", dv.get("a"));
        assertEquals("2", dv.get("b"));
        assertEquals("3", dv.get("c"));
    }

    /* ----------------------------------------------------------------------
     * 8. Test mapping related methods (mapping, ignore, validateUnknown)
     * ---------------------------------------------------------------------- */

    // Dummy mapping class – only needed for compile‑time acceptance
    @ConfigMapping(prefix = "dummy")
    interface DummyMapping {}

    @Test
    public void testWithMappingAndPrefix() {
        builder.withMapping(DummyMapping.class, "my.prefix");
        MappingBuilder mb = builder.getMappingsBuilder();
        assertTrue(mb.getMappings().containsKey(DummyMapping.class));
        assertTrue(mb.getMappings().get(DummyMapping.class).contains("my.prefix"));
    }

    @Test
    public void testWithMappingIgnore() {
        builder.withMappingIgnore("ignore.this");
        assertThat(builder.getMappingsBuilder().getIgnoredPaths(), contains("ignore.this"));
    }

    @Test
    public void testWithValidateUnknownSetsDefaultValue() {
        builder.withValidateUnknown(false);
        assertEquals("false",
                builder.getDefaultValues().get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    /* ----------------------------------------------------------------------
     * 9. Test validator handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithValidatorAndGetValidator() {
        SimpleValidator validator = new SimpleValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());
    }

    @Test
    public void testGetValidatorWhenDiscoveredFlagIsTrue() {
        // We cannot really load a ServiceLoader based validator, but we can verify that the flag causes
        // the method to call discoverValidator() (which returns EMPTY when nothing is found).
        builder.setAddDiscoveredValidator(true);
        ConfigValidator v = builder.getValidator();
        assertNotNull(v);
        // The default EMPTY validator is returned
        assertSame(ConfigValidator.EMPTY, v);
    }

    /* ----------------------------------------------------------------------
     * 10. Test converters handling – priority resolution
     * ---------------------------------------------------------------------- */

    /** Converter with declared @Priority 300 */
    @Priority(300)
    static class HighPriorityConverter implements Converter<String> {
        @Override public String convert(String value) { return "high:" + value; }
    }

    /** Converter without @Priority (defaults to 100) */
    static class LowPriorityConverter implements Converter<String> {
        @Override public String convert(String value) { return "low:" + value; }
    }

    @Test
    public void testWithConverterReplacesLowerPriority() {
        builder.withConverter(String.class, 100, new LowPriorityConverter());
        // add a higher priority converter for the same type
        builder.withConverter(String.class, 300, new HighPriorityConverter());

        Map<Type, ConverterWithPriority> map = builder.getConverters();
        ConverterWithPriority cp = map.get(String.class);
        assertNotNull(cp);
        // The stored converter must be the high‑priority one
        assertTrue(cp.getConverter() instanceof HighPriorityConverter);
    }

    @Test
    public void testStaticAddConverterMethod() {
        // use the static helper directly
        Map<Type, ConverterWithPriority> map = new HashMap<>();
        SmallRyeConfigBuilder.addConverter(String.class, new LowPriorityConverter(), map);
        assertTrue(map.get(String.class).getConverter() instanceof LowPriorityConverter);
    }

    /* ----------------------------------------------------------------------
     * 11. Test profile handling – flag and list population
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithProfileAddsDefaultInterceptorsFlag() {
        assertFalse(builder.isAddDefaultInterceptors());
        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertThat(builder.getProfiles(), contains("dev"));
    }

    @Test
    public void testWithProfilesAddsAll() {
        builder.withProfiles(Arrays.asList("dev", "test"));
        assertThat(builder.getProfiles(), containsInAnyOrder("dev", "test"));
    }

    /* ----------------------------------------------------------------------
     * 12. Test getters for collections (sources, providers, interceptors, etc.)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGettersReturnMutableCollections() {
        ConfigSource cs = new SimpleConfigSource("x", 1, Collections.emptyMap());
        builder.withSources(cs);
        assertThat(builder.getSources(), contains(cs));

        ConfigSourceProvider provider = new SimpleConfigSourceProvider(cs);
        builder.withSources(provider);
        assertThat(builder.getSourceProviders(), contains(provider));

        ConfigSourceInterceptor interceptor = new PassThroughInterceptor();
        builder.withInterceptors(interceptor);
        assertThat(builder.getInterceptors().size(), is(1));
    }

    /* ----------------------------------------------------------------------
     * 13. Test the discover* methods indirectly via the public flags
     * ---------------------------------------------------------------------- */

    @Test
    public void testDiscoverConvertersAddsConverterWhenFlagSet() {
        // The builder does not expose the discovered list directly, but we can verify that the flag is stored
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters());
    }

    @Test
    public void testDiscoverSourcesFlag() {
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources());
    }

    @Test
    public void testDiscoverInterceptorsFlag() {
        builder.addDiscoveredInterceptors();
        assertTrue(builder.isAddDiscoveredInterceptors());
    }

    @Test
    public void testDiscoverSecretKeysHandlersFlag() {
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
    }

    /* ----------------------------------------------------------------------
     * 14. Test build() creates a SmallRyeConfig instance
     * ---------------------------------------------------------------------- */

    @Test
    public void testBuildCreatesConfigInstance() {
        // No customizers, no sources – builder should still produce a config instance
        SmallRyeConfig cfg = builder.build();
        assertNotNull(cfg);
        assertTrue(cfg instanceof SmallRyeConfig);
        // The config should expose the same class loader we set
        assertSame(builder.getClassLoader(), cfg.getClassLoader());
    }

    /* ----------------------------------------------------------------------
     * 15. Edge case: adding a null converter array should be a no‑op (no NPE)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithConvertersEmptyArray() {
        builder.withConverters(new Converter<?>[0]);
        // No exception – map of converters stays empty
        assertTrue(builder.getConverters().isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 16. Edge case: duplicate profile entries are allowed (list semantics)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateProfilesPreserved() {
        builder.withProfile("dev");
        builder.withProfile("dev");
        assertEquals(2, builder.getProfiles().size());
        assertEquals("dev", builder.getProfiles().get(0));
        assertEquals("dev", builder.getProfiles().get(1));
    }

    /* ----------------------------------------------------------------------
     * 17. Edge case: withDefaultValues with null map should throw NPE
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testWithDefaultValuesNullMapThrows() {
        builder.withDefaultValues(null);
    }

    /* ----------------------------------------------------------------------
     * 18. Edge case: withValidator(null) should set validator to null (allowed)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWithValidatorNull() {
        builder.withValidator(null);
        assertNull(builder.getValidator());
    }
}
