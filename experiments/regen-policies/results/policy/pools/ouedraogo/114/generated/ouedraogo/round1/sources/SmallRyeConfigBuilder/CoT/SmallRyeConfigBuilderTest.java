package io.smallrye.config;
import io.smallrye.config._private.ConfigMessages;


import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.Converter;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigMessages;
import io.smallrye.config.SmallRyeConfig;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.lang.reflect.Field;
import java.util.OptionalInt;

/**
 * Unit tests for {@link SmallRyeConfigBuilder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public mutator methods (add…, set…, with…)</li>
 *   <li>Getter methods and the effect of the mutators on internal state</li>
 *   <li>Edge‑case handling such as priority resolution for converters</li>
 *   <li>Interaction with customizers and the {@code build()} method</li>
 * </ul>
 */
public class SmallRyeConfigBuilderTest {

    /* -------------------------------------------------------------
     *  Simple helper implementations used by the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props;
        }

        @Override public Map<String, String> getProperties() { return props; }
        @Override public String getValue(String propertyName) { return props.get(propertyName); }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /** Minimal {@link ConfigSourceProvider} implementation. */
    private static class SimpleConfigSourceProvider implements ConfigSourceProvider {
        private final List<ConfigSource> sources;

        SimpleConfigSourceProvider(ConfigSource... src) {
            this.sources = Arrays.asList(src);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return sources;
        }
    }

    /** Minimal {@link ConfigSourceFactory} implementation. */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        SimpleConfigSourceFactory(ConfigSource source) {
            this.source = source;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singletonList(source);
        }
    }

    /** Minimal {@link ConfigSourceInterceptor} implementation. */
    private static class SimpleInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null; // no transformation – used only to verify registration
        }
    }

    /** Minimal {@link ConfigSourceInterceptorFactory} implementation. */
    private static class SimpleInterceptorFactory implements ConfigSourceInterceptorFactory {
        private final int priority;

        SimpleInterceptorFactory(int priority) {
            this.priority = priority;
        }

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new SimpleInterceptor();
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    /** Minimal {@link SecretKeysHandler} implementation. */
    private static class SimpleSecretKeyHandler implements SecretKeysHandler {
        private final String name;

        SimpleSecretKeyHandler(String name) {
            this.name = name;
        }

        @Override public String decode(String secret) { return secret; }
        @Override public String getName() { return name; }
    }

    /** Minimal {@link SecretKeysHandlerFactory} implementation. */
    private static class SimpleSecretKeyHandlerFactory implements SecretKeysHandlerFactory {
        private final String name;

        SimpleSecretKeyHandlerFactory(String name) {
            this.name = name;
        }

        @Override public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new SimpleSecretKeyHandler(name);
        }

        @Override public String getName() { return name; }
    }

    /** Simple {@link Converter} that returns the supplied string unchanged. */
    private static class IdentityStringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /** Customizer used to verify that {@code build()} invokes customizers in priority order. */
    private static class RecordingCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final int priority;
        private final List<Integer> callOrder;
        private final AtomicInteger counter;

        RecordingCustomizer(int priority, List<Integer> callOrder, AtomicInteger counter) {
            this.priority = priority;
            this.callOrder = callOrder;
            this.counter = counter;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            callOrder.add(priority);
            counter.incrementAndGet();
        }

        @Override
        public int priority() {
            return priority;
        }
    }

    /* -------------------------------------------------------------
     *  1. Tests for the “addDiscovered*” flag setters
     * ------------------------------------------------------------- */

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

    /* -------------------------------------------------------------
     *  2. Tests for the explicit “setAdd*” mutators
     * ------------------------------------------------------------- */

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

    /* -------------------------------------------------------------
     *  3. Test for class‑loader mutation
     * ------------------------------------------------------------- */

    @Test
    public void testForClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader custom = new ClassLoader() { };
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
    }

    /* -------------------------------------------------------------
     *  4. Test customizer registration and execution order
     * ------------------------------------------------------------- */

    @Test
    public void testWithCustomizersAndBuildExecutionOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        List<Integer> callOrder = new ArrayList<>();
        AtomicInteger callCount = new AtomicInteger();

        // lower priority = 10, higher priority = 100
        builder.withCustomizers(
                new RecordingCustomizer(10, callOrder, callCount),
                new RecordingCustomizer(100, callOrder, callCount));

        // Build the configuration – this triggers the customizer processing
        SmallRyeConfig config = builder.build();

        // Verify both customizers have been invoked
        assertEquals(2, callCount.get());

        // Verify they were called in *descending* priority order (100 then 10)
        assertEquals(Arrays.asList(100, 10), callOrder);
        assertNotNull(config);
    }

    /* -------------------------------------------------------------
     *  5. Tests for source handling (var‑args, collection, provider, factory)
     * ------------------------------------------------------------- */

    @Test
    public void testWithSourcesVarargs() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src = new SimpleConfigSource("test", 100, Collections.emptyMap());

        builder.withSources(src);
        List<ConfigSource> list = builder.getSources();

        assertEquals(1, list.size());
        assertSame(src, list.get(0));
    }

    @Test
    public void testWithSourcesCollection() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src1 = new SimpleConfigSource("c1", 100, Collections.emptyMap());
        SimpleConfigSource src2 = new SimpleConfigSource("c2", 200, Collections.emptyMap());

        builder.withSources(Arrays.asList(src1, src2));
        List<ConfigSource> list = builder.getSources();

        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList(src1, src2)));
    }

    @Test
    public void testWithSourceProvider() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src = new SimpleConfigSource("prov", 150, Collections.emptyMap());
        SimpleConfigSourceProvider provider = new SimpleConfigSourceProvider(src);

        builder.withSources(provider);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();

        assertEquals(1, providers.size());
        assertSame(provider, providers.get(0));
    }

    @Test
    public void testWithConfigSourceFactory() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleConfigSource src = new SimpleConfigSource("factory", 120, Collections.emptyMap());
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(src);

        builder.withSources(factory);
        // The factory is wrapped into a ConfigurableConfigSource – we just verify that a source has been added
        assertEquals(1, builder.getSources().size());
    }

    /* -------------------------------------------------------------
     *  6. Tests for interceptor registration
     * ------------------------------------------------------------- */

    @Test
    public void testWithInterceptors() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleInterceptor interceptor = new SimpleInterceptor();

        builder.withInterceptors(interceptor);
        List<InterceptorWithPriority> list = builder.getInterceptors();

        assertEquals(1, list.size());
        // The stored interceptor should produce the same instance when asked for it
        ConfigSourceInterceptorFactory factory = new ConfigSourceInterceptorFactory() {
            @Override public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
                return interceptor;
            }
        };
        // sanity check: the priority of the wrapper defaults to DEFAULT_PRIORITY (100)
        assertEquals(InterceptorWithPriority.DEFAULT_PRIORITY, list.get(0).getPriority());
    }

    @Test
    public void testWithInterceptorFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SimpleInterceptorFactory factory = new SimpleInterceptorFactory(250);

        builder.withInterceptorFactories(factory);
        List<InterceptorWithPriority> list = builder.getInterceptors();

        assertEquals(1, list.size());
        assertEquals(250, list.get(0).getPriority());
    }

    /* -------------------------------------------------------------
     *  7. Tests for secret‑key handling registration
     * ------------------------------------------------------------- */

    @Test
    public void testWithSecretKeysHandlersAndFactories() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SimpleSecretKeyHandler handler = new SimpleSecretKeyHandler("handler1");
        SimpleSecretKeyHandlerFactory factory = new SimpleSecretKeyHandlerFactory("factory1");

        builder.withSecretKeysHandlers(handler);
        builder.withSecretKeyHandlerFactories(factory);

        // The internal list is private – we reach it via reflection
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandlerWithName> internal = (List<SecretKeysHandlerWithName>) f.get(builder);

        assertEquals(2, internal.size());

        // Verify that the names are correctly stored
        List<String> names = internal.stream()
                .map(SecretKeysHandlerWithName::getName)
                .collect(Collectors.toList());

        assertTrue(names.containsAll(Arrays.asList("handler1", "factory1")));
    }

    /* -------------------------------------------------------------
     *  8. Tests for profile handling
     * ------------------------------------------------------------- */

    @Test
    public void testWithProfileAddsDefaultInterceptorFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(Collections.singletonList("dev"), builder.getProfiles());
    }

    @Test
    public void testWithProfilesAddsAllProvided() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        List<String> profiles = Arrays.asList("test", "prod");
        builder.withProfiles(profiles);
        assertTrue(builder.isAddDefaultInterceptors());
        assertEquals(profiles, builder.getProfiles());
    }

    /* -------------------------------------------------------------
     *  9. Tests for secret‑key set handling
     * ------------------------------------------------------------- */

    @Test
    public void testWithSecretKeys() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeys("my.secret", "another.secret");

        // secretKeys is a private Set<String>
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> secretSet = (Set<String>) f.get(builder);

        assertEquals(new HashSet<>(Arrays.asList("my.secret", "another.secret")), secretSet);
    }

    /* -------------------------------------------------------------
     * 10. Tests for default‑value handling
     * ------------------------------------------------------------- */

    @Test
    public void testWithDefaultValueAndValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("key1", "val1");
        Map<String, String> map = builder.getDefaultValues();
        assertEquals("val1", map.get("key1"));

        Map<String, String> extra = new HashMap<>();
        extra.put("key2", "val2");
        extra.put("key3", "val3");
        builder.withDefaultValues(extra);
        assertEquals("val2", map.get("key2"));
        assertEquals("val3", map.get("key3"));
    }

    /* -------------------------------------------------------------
     * 11. Test for mapping‑ignore handling (no external dependencies)
     * ------------------------------------------------------------- */

    @Test
    public void testWithMappingIgnore() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withMappingIgnore("foo.*");
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();

        assertTrue(ignored.contains("foo.*"));
    }

    /* -------------------------------------------------------------
     * 12. Test for validate‑unknown flag (adds a default value entry)
     * ------------------------------------------------------------- */

    @Test
    public void testWithValidateUnknownAddsDefaultValue() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withValidateUnknown(false);
        Map<String, String> defaults = builder.getDefaultValues();

        assertEquals("false", defaults.get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    /* -------------------------------------------------------------
     * 13. Test for explicit validator registration and discovery flag
     * ------------------------------------------------------------- */

    @Test
    public void testWithValidatorAndDiscoveredValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // custom validator
        ConfigValidator custom = new ConfigValidator() {
            @Override public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {}
            @Override public ConfigValidator EMPTY() { return this; }
        };
        builder.withValidator(custom);
        assertSame(custom, builder.getValidator());

        // discovery flag – no service providers, so EMPTY should be returned
        builder.setAddDiscoveredValidator(true);
        ConfigValidator discovered = builder.getValidator();
        assertSame(ConfigValidator.EMPTY, discovered);
    }

    /* -------------------------------------------------------------
     * 14. Test for converter registration with explicit priority handling
     * ------------------------------------------------------------- */

    @Test
    public void testWithConverterAndPriorityResolution() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First converter for String with low priority
        Converter<String> low = new IdentityStringConverter();
        builder.withConverter(String.class, 50, low);
        assertEquals(50, getConverterPriority(builder, String.class));

        // Second converter for String with higher priority – should replace the previous one
        Converter<String> high = new IdentityStringConverter();
        builder.withConverter(String.class, 150, high);
        assertEquals(150, getConverterPriority(builder, String.class));
    }

    private int getConverterPriority(SmallRyeConfigBuilder builder, Class<?> type) {
        SmallRyeConfigBuilder.ConverterWithPriority cp = builder.getConverters().get(type);
        try {
            Field f = SmallRyeConfigBuilder.ConverterWithPriority.class.getDeclaredField("priority");
            f.setAccessible(true);
            return f.getInt(cp);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------------
     * 15. Test that addDefaultSources flag works together with the
     *     getDefaultSources() protected method (indirect verification).
     * ------------------------------------------------------------- */

    @Test
    public void testAddDefaultSourcesFlagDoesNotAffectPublicStateDirectly() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultSources());

        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources());
    }

    /* -------------------------------------------------------------
     * 16. Test that the builder can be used to build a SmallRyeConfig
     *     instance without throwing exceptions.
     * ------------------------------------------------------------- */

    @Test
    public void testBuildCreatesConfigInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addSystemSources()
                .addPropertiesSources()
                .addDefaultInterceptors();

        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        // The config should contain the default sources (system + properties)
        // We only assert that the config reports at least one source.
        assertTrue(config.getConfigSources().iterator().hasNext());
    }
}
