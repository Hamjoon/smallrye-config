package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorFactory;


import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    /*** Helper minimal implementations ***/

    // Simple ConfigSource that returns a fixed name/value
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

    // Simple ConfigSourceProvider that returns a single source
    private static class SimpleConfigSourceProvider implements ConfigSourceProvider {
        private final ConfigSource source;

        SimpleConfigSourceProvider(ConfigSource source) { this.source = source; }

        @Override public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
            return Collections.singleton(source);
        }
    }

    // Simple ConfigSourceFactory that returns a single source
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final ConfigSource source;

        SimpleConfigSourceFactory(ConfigSource source) { this.source = source; }

        @Override public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.singleton(source);
        }
    }

    // Simple Converter<String>
    private static class DummyStringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    // Converter with @Priority(250)
    @jakarta.annotation.Priority(250)
    private static class PrioritizedStringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    // Simple ConfigSourceInterceptor that does nothing
    private static class NoOpInterceptor implements ConfigSourceInterceptor {
        @Override public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

    // Simple ConfigSourceInterceptorFactory that creates NoOpInterceptor
    private static class NoOpInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new NoOpInterceptor();
        }
    }

    // Simple SecretKeysHandler
    private static class DummySecretHandler implements SecretKeysHandler {
        @Override public String decode(String secret) { return secret; }
        @Override public String getName() { return "dummy"; }
    }

    // Simple SecretKeysHandlerFactory
    private static class DummySecretHandlerFactory implements SecretKeysHandlerFactory {
        @Override public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new DummySecretHandler();
        }
        @Override public String getName() { return "dummyFactory"; }
    }

    // Simple ConfigValidator that records invocation
    private static class DummyValidator implements ConfigValidator {
        boolean validated = false;
        @Override public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {
            validated = true;
        }
        @Override public ConfigValidator EMPTY = this;
    }

    // Simple Customizer that flips a flag
    private static class FlagCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final AtomicBoolean flag;
        private final int prio;

        FlagCustomizer(AtomicBoolean flag, int prio) {
            this.flag = flag;
            this.prio = prio;
        }
        @Override public void configBuilder(SmallRyeConfigBuilder builder) {
            flag.set(true);
        }
        @Override public int priority() { return prio; }
    }

    /*** 1. Test flag setters / getters ***/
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

    /*** 2. Test addDiscovered* flag methods ***/
    @Test
    public void testAddDiscoveredFlagMethods() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.addDiscoveredCustomizers();
        builder.addDiscoveredSources();
        builder.addDiscoveredConverters();
        builder.addDiscoveredInterceptors();
        builder.addDiscoveredSecretKeysHandlers();
        builder.addDiscoveredValidator();

        assertTrue(builder.isAddDiscoveredCustomizers());
        assertTrue(builder.isAddDiscoveredSources());
        assertTrue(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertTrue(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    /*** 3. Test withCustomizers and build execution ***/
    @Test
    public void testWithCustomizersAndBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        AtomicBoolean flagA = new AtomicBoolean(false);
        AtomicBoolean flagB = new AtomicBoolean(false);
        builder.withCustomizers(
                new FlagCustomizer(flagA, 200),
                new FlagCustomizer(flagB, 100)   // lower priority, should be executed after higher priority
        );

        SmallRyeConfig config = builder.build();
        assertNotNull(config);
        assertTrue(flagA.get());
        assertTrue(flagB.get());
    }

    /*** 4. Test adding ConfigSources, ConfigSourceProvider and ConfigSourceFactory ***/
    @Test
    public void testWithSourcesAndProviders() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSource src1 = new SimpleConfigSource("src1", 100, Map.of("a", "1"));
        ConfigSource src2 = new SimpleConfigSource("src2", 200, Map.of("b", "2"));
        ConfigSourceProvider provider = new SimpleConfigSourceProvider(src2);
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(src1);

        builder.withSources(src1);
        builder.withSources(Arrays.asList(src2));
        builder.withSources(provider);
        builder.withSources(factory);

        // Verify direct sources
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size());
        assertTrue(sources.contains(src1));
        assertTrue(sources.contains(src2));

        // Verify provider list
        assertEquals(1, builder.getSourceProviders().size());
        assertSame(provider, builder.getSourceProviders().get(0));
    }

    /*** 5. Test withInterceptors and withInterceptorFactories ***/
    @Test
    public void testWithInterceptorsAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigSourceInterceptor interceptor1 = new NoOpInterceptor();
        ConfigSourceInterceptor interceptor2 = new NoOpInterceptor();

        ConfigSourceInterceptorFactory factory1 = new NoOpInterceptorFactory();
        ConfigSourceInterceptorFactory factory2 = new NoOpInterceptorFactory();

        builder.withInterceptors(interceptor1, interceptor2);
        builder.withInterceptorFactories(factory1, factory2);

        List<InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(4, list.size());

        // The first two must wrap the actual interceptors
        assertNotNull(list.get(0).getInterceptor(null));
        assertNotNull(list.get(1).getInterceptor(null));
        // The last two wrap factories
        assertNotNull(list.get(2).getInterceptor(null));
        assertNotNull(list.get(3).getInterceptor(null));
    }

    /*** 6. Test withSecretKeysHandlers and withSecretKeyHandlerFactories ***/
    @Test
    public void testSecretKeysHandlersAndFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        SecretKeysHandler handler = new DummySecretHandler();
        SecretKeysHandlerFactory factory = new DummySecretHandlerFactory();

        builder.withSecretKeysHandlers(handler);
        builder.withSecretKeyHandlerFactories(factory);

        List<SecretKeysHandlerWithName> internal = builder.secretKeysHandlers;
        assertEquals(2, internal.size());

        // Verify both are present and callable
        SecretKeysHandler retrieved1 = internal.get(0).getSecretKeysHandler(null);
        SecretKeysHandler retrieved2 = internal.get(1).getSecretKeysHandler(null);
        assertEquals("dummy", retrieved1.getName());
        assertEquals("dummyFactory", retrieved2.getName());
    }

    /*** 7. Test profile handling and default interceptors flag ***/
    @Test
    public void testWithProfileAddsDefaultInterceptors() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withProfile("dev");
        assertTrue(builder.getProfiles().contains("dev"));
        assertTrue(builder.isAddDefaultInterceptors());

        builder.withProfiles(List.of("test", "prod"));
        assertTrue(builder.getProfiles().containsAll(List.of("test", "prod")));
    }

    /*** 8. Test secret keys and default values handling ***/
    @Test
    public void testWithSecretKeysAndDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeys("key1", "key2");
        assertTrue(builder.secretKeys.containsAll(Set.of("key1", "key2")));

        builder.withDefaultValue("propA", "valA");
        builder.withDefaultValues(Map.of("propB", "valB"));
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("valA", defaults.get("propA"));
        assertEquals("valB", defaults.get("propB"));
    }

    /*** 9. Test mapping and ignored paths ***/
    @Test
    public void testMappingAndIgnoredPaths() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Dummy class for mapping
        class DummyMapping {}
        ConfigClass cfgClass = ConfigMappings.ConfigClass.configClass(DummyMapping.class, "dummy");

        builder.withMapping(cfgClass);
        assertTrue(builder.getMappingsBuilder().getMappings().contains(cfgClass));

        builder.withMappingIgnore("ignore.*");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains("ignore.*"));
    }

    /*** 10. Test withValidateUnknown adds corresponding default value ***/
    @Test
    public void testWithValidateUnknown() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withValidateUnknown(false);
        assertEquals("false", builder.getDefaultValues()
                .get(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN));
    }

    /*** 11. Test withValidator and discoverValidator flag ***/
    @Test
    public void testValidatorDiscovery() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        DummyValidator validator = new DummyValidator();
        builder.withValidator(validator);
        assertSame(validator, builder.getValidator());

        // When discovery flag is set, getValidator should call discoverValidator()
        builder.setAddDiscoveredValidator(true);
        ConfigValidator discovered = builder.getValidator(); // will be ConfigValidator.EMPTY because ServiceLoader finds none
        assertNotNull(discovered);
    }

    /*** 12. Test converters handling, priority, and static addConverter ***/
    @Test
    public void testConvertersPriorityAndOverride() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add a converter with default priority (100)
        Converter<String> conv1 = new DummyStringConverter();
        builder.withConverter(String.class, 100, conv1);
        ConverterWithPriority cp1 = builder.getConverters().get(String.class);
        assertNotNull(cp1);
        assertEquals(100, cp1.priority);

        // Add a higher‑priority converter (250) via withConverter – should replace
        Converter<String> conv2 = new PrioritizedStringConverter();
        builder.withConverter(String.class, 250, conv2);
        ConverterWithPriority cp2 = builder.getConverters().get(String.class);
        assertNotNull(cp2);
        assertEquals(250, cp2.priority);
        assertSame(conv2, cp2.getConverter());

        // Use the static helper with an even higher priority (300)
        SmallRyeConfigBuilder.addConverter(String.class, 300, conv1,
                builder.getConverters());
        ConverterWithPriority cp3 = builder.getConverters().get(String.class);
        assertEquals(300, cp3.priority);
        assertSame(conv1, cp3.getConverter());

        // Attempt to add a lower priority (200) – should NOT replace the 300 entry
        SmallRyeConfigBuilder.addConverter(String.class, 200, conv2,
                builder.getConverters());
        ConverterWithPriority cp4 = builder.getConverters().get(String.class);
        assertEquals(300, cp4.priority);
        assertSame(conv1, cp4.getConverter());
    }

    /*** 13. Test withClassLoader ***/
    @Test
    public void testForClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader custom = new ClassLoader() {};
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());
    }

    /*** 14. Test getDefaultSources, getSystemSources, getPropertiesSources (protected) via subclass ***/
    private static class TestableBuilder extends SmallRyeConfigBuilder {
        List<ConfigSource> exposeDefaultSources() { return super.getDefaultSources(); }
        List<ConfigSource> exposeSystemSources() { return super.getSystemSources(); }
        List<ConfigSource> exposePropertiesSources() { return super.getPropertiesSources(); }
    }

    @Test
    public void testProtectedSourceMethods() {
        TestableBuilder builder = new TestableBuilder();

        // System sources should always contain at least SysPropConfigSource and EnvConfigSource
        List<ConfigSource> sys = builder.exposeSystemSources();
        assertTrue(sys.stream().anyMatch(s -> s instanceof SysPropConfigSource));
        assertTrue(sys.stream().anyMatch(s -> s instanceof EnvConfigSource));

        // Properties sources may be empty on the test classpath – just verify the method runs without error
        List<ConfigSource> props = builder.exposePropertiesSources();
        assertNotNull(props);

        // Default sources combine both
        List<ConfigSource> def = builder.exposeDefaultSources();
        assertTrue(def.containsAll(sys));
        assertTrue(def.containsAll(props));
    }

    /*** 15. Test default interceptors list order and priority values ***/
    @Test
    public void testGetDefaultInterceptorsOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        List<InterceptorWithPriority> defaults = builder.getDefaultInterceptors();
        // There should be 5 default interceptors as defined in the source
        assertEquals(5, defaults.size());

        // Verify that priorities are in increasing order after sorting (compareTo)
        List<Integer> priorities = defaults.stream()
                .map(InterceptorWithPriority::getPriority)
                .collect(Collectors.toList());

        List<Integer> sorted = new ArrayList<>(priorities);
        Collections.sort(sorted);
        assertEquals(sorted, priorities);
    }
}
