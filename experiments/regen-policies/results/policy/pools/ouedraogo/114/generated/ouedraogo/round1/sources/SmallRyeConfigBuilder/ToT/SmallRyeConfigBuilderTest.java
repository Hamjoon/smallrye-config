package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.ConverterWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config._private.ConfigMessages;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntFunction;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilderTest {

    // -----------------------------------------------------------------------
    // Helper / stub implementations
    // -----------------------------------------------------------------------

    /** Simple Converter that parses an Integer from a String. */
    @Priority(200)
    static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /** Converter without a @Priority annotation – default priority should be 100. */
    static class NoPriorityStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Dummy ConfigSourceInterceptor that always returns null. */
    static class DummyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    /** Dummy factory returning the DummyInterceptor and exposing a custom priority. */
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

    /** Simple SecretKeysHandler that just returns the same string. */
    static class EchoSecretHandler implements SecretKeysHandler {
        @Override
        public String decode(String secret) {
            return secret;
        }

        @Override
        public String getName() {
            return "echo";
        }
    }

    /** Simple SecretKeysHandlerFactory that creates EchoSecretHandler instances. */
    static class EchoSecretHandlerFactory implements SecretKeysHandlerFactory {
        @Override
        public SecretKeysHandler getSecretKeysHandler(ConfigSourceContext context) {
            return new EchoSecretHandler();
        }

        @Override
        public String getName() {
            return "echoFactory";
        }
    }

    /** Minimal ConfigSourceInterceptorContext implementation for tests. */
    static class SimpleInterceptorContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        void put(String name, ConfigValue value) {
            values.put(name, value);
        }
    }

    /** Minimal ConfigValue implementation for tests. */
    static class SimpleConfigValue implements ConfigValue {
        private final String name;
        private final String value;

        SimpleConfigValue(String name, String value) {
            this.name = name;
            this.value = value;
        }

        @Override public String getName() { return name; }
        @Override public String getValue() { return value; }
        @Override public String getRawValue() { return value; }
        @Override public String getSourceName() { return "test"; }
        @Override public int getSourceOrdinal() { return 100; }
    }

    /** Simple customizer that flips a flag when invoked. */
    static class FlagCustomizer implements SmallRyeConfigBuilderCustomizer {
        private final AtomicBoolean called = new AtomicBoolean(false);
        private final int priority;

        FlagCustomizer(int priority) {
            this.priority = priority;
        }

        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            called.set(true);
        }

        @Override
        public int priority() {
            return priority;
        }

        boolean wasCalled() {
            return called.get();
        }
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------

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
    public void testDiscoverSourcesConvertersAndInterceptorsReturnEmptyWhenNoSPI() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // No ServiceLoader implementations are present in the test classpath,
        // therefore the discovery methods should return empty collections.
        assertTrue(builder.discoverSources().isEmpty());
        assertTrue(builder.discoverConverters().isEmpty());
        assertTrue(builder.discoverInterceptors().isEmpty());

        // The validator discovery returns the EMPTY singleton when nothing is found.
        ConfigValidator validator = builder.discoverValidator();
        assertSame(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testDefaultSourcesContainSystemAndProperties() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        List<ConfigSource> defaultSources = builder.getDefaultSources();

        // At least the three system sources (SysProp, Env, DotEnv) must be present.
        // The exact concrete classes are not part of the public API, so we only
        // check the size is >= 3.
        assertTrue("Expected at least 3 default sources", defaultSources.size() >= 3);
    }

    @Test
    public void testWithProfileEnablesDefaultInterceptorsAndStoresProfile() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());

        // The profile string is converted via ConfigMappingLoader.convertProfile (comma‑separated list)
        // In the current implementation the conversion simply returns a list with the original string
        // when no commas are present. Hence we expect a single entry "dev".
        List<String> profiles = builder.getProfiles();
        assertEquals(1, profiles.size());
        assertEquals("dev", profiles.get(0));
    }

    @Test
    public void testWithProfilesAddsAllProvidedProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withProfiles(Arrays.asList("test", "prod"));
        List<String> profiles = builder.getProfiles();
        assertEquals(2, profiles.size());
        assertTrue(profiles.containsAll(Arrays.asList("test", "prod")));
    }

    @Test
    public void testWithSecretKeysAddsKeysToSet() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeys("key1", "key2");
        // secretKeys field is package‑private, but we can indirectly test via the interceptor that
        // will be created later. For simplicity we just verify that the builder's internal set
        // contains the expected values using reflection.
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> secretKeys = (Set<String>) f.get(builder);
            assertEquals(new HashSet<>(Arrays.asList("key1", "key2")), secretKeys);
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testWithDefaultValueAndWithDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withDefaultValue("my.prop", "123");
        builder.withDefaultValues(Map.of("other.prop", "abc", "my.prop", "shouldNotOverride"));
        Map<String, String> defaults = builder.getDefaultValues();

        // "my.prop" must keep the first value (123) because withDefaultValues uses putIfAbsent.
        assertEquals("123", defaults.get("my.prop"));
        assertEquals("abc", defaults.get("other.prop"));
    }

    @Test
    public void testAddConverterStaticMethodAndPriorityResolution() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // 1) Add a converter without explicit priority – should pick up @Priority(200)
        IntegerConverter intConv = new IntegerConverter();
        Type intType = Converters.getConverterType(intConv.getClass());
        SmallRyeConfigBuilder.addConverter(intType, intConv, builder.getConverters());

        ConverterWithPriority stored = builder.getConverters().get(intType);
        assertNotNull(stored);
        assertSame(intConv, stored.getConverter());

        // 2) Add a lower‑priority converter for the same type – it must NOT replace the stored one.
        NoPriorityStringConverter stringConv = new NoPriorityStringConverter();
        Type stringType = Converters.getConverterType(stringConv.getClass());
        // Force a low priority (50) via the overloaded method
        SmallRyeConfigBuilder.addConverter(stringType, 50, stringConv, builder.getConverters());

        // Adding again with a higher priority (150) should replace the previous entry.
        SmallRyeConfigBuilder.addConverter(stringType, 150, stringConv, builder.getConverters());
        ConverterWithPriority storedString = builder.getConverters().get(stringType);
        assertEquals(150, storedString.priority);
    }

    @Test
    public void testWithConverterOverridesPriority() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First add a converter with default priority (from @Priority = 200)
        builder.withConverter(Integer.class, 200, new IntegerConverter());
        Type intType = Integer.class;
        ConverterWithPriority stored = builder.getConverters().get(intType);
        assertEquals(200, stored.priority);

        // Now add a lower priority – should NOT replace
        builder.withConverter(Integer.class, 100, new IntegerConverter());
        stored = builder.getConverters().get(intType);
        assertEquals(200, stored.priority);

        // Higher priority – should replace
        builder.withConverter(Integer.class, 300, new IntegerConverter());
        stored = builder.getConverters().get(intType);
        assertEquals(300, stored.priority);
    }

    @Test
    public void testInterceptorWithPriorityComparison() {
        InterceptorWithPriority low = new InterceptorWithPriority(new DummyInterceptorFactory(100));
        InterceptorWithPriority high = new InterceptorWithPriority(new DummyInterceptorFactory(500));

        assertTrue(high.compareTo(low) > 0);
        assertTrue(low.compareTo(high) < 0);
        assertEquals(0, low.compareTo(new InterceptorWithPriority(new DummyInterceptorFactory(100))));
    }

    @Test
    public void testGetDefaultInterceptorsIncludesAllBuiltInFactories() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<InterceptorWithPriority> defaults = builder.getDefaultInterceptors();

        // The builder adds exactly five built‑in interceptor factories.
        assertEquals(5, defaults.size());

        // Verify that the priorities are in the expected order (ascending)
        List<Integer> priorities = new ArrayList<>();
        for (InterceptorWithPriority iwp : defaults) {
            priorities.add(iwp.getPriority());
        }
        List<Integer> sorted = new ArrayList<>(priorities);
        Collections.sort(sorted);
        assertEquals(sorted, priorities);
    }

    @Test
    public void testValidatorDiscoveryWhenFlagSet() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        // No ServiceLoader implementations -> should return EMPTY
        assertSame(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testCustomizersAreInvokedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        FlagCustomizer customizer1 = new FlagCustomizer(10);
        FlagCustomizer customizer2 = new FlagCustomizer(20); // higher priority

        builder.withCustomizers(customizer1, customizer2);
        SmallRyeConfig config = builder.build();

        assertNotNull(config);
        // Both customizers should have been called; the higher‑priority one first,
        // but we only need to verify they were called.
        assertTrue(customizer1.wasCalled());
        assertTrue(customizer2.wasCalled());
    }

    @Test
    public void testSecretKeysHandlerRegistrationAndRetrieval() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeysHandlers(new EchoSecretHandler());
        builder.withSecretKeyHandlerFactories(new EchoSecretHandlerFactory());

        // Verify that the internal list holds the wrappers
        try {
            java.lang.reflect.Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerWithName> list = (List<SecretKeysHandlerWithName>) f.get(builder);
            assertEquals(2, list.size());

            // Resolve the actual handlers via the wrapper API
            SecretKeysHandler handler1 = list.get(0).getSecretKeysHandler(null);
            SecretKeysHandler handler2 = list.get(1).getSecretKeysHandler(null);
            assertEquals("echo", handler1.getName());
            assertEquals("echoFactory", handler2.getName());
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testSettersAndGettersForAddFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.setAddDefaultSources(true);
        builder.setAddSystemSources(true);
        builder.setAddPropertiesSources(false);
        builder.setAddDefaultInterceptors(false);
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredConverters(false);
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredSecretKeysHandlers(false);
        builder.setAddDiscoveredValidator(true);

        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddSystemSources());
        assertFalse(builder.isAddPropertiesSources());
        assertFalse(builder.isAddDefaultInterceptors());
        assertTrue(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
        assertTrue(builder.isAddDiscoveredInterceptors());
        assertFalse(builder.isAddDiscoveredSecretKeysHandlers());
        assertTrue(builder.isAddDiscoveredValidator());
    }

    @Test
    public void testMappingBuilderIgnoresPathAndStoresMapping() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        MappingBuilder mb = builder.getMappingsBuilder();

        // Use a dummy class as mapping – it does not need to be a real @ConfigMapping
        class DummyMapping {}
        mb.mapping(DummyMapping.class, "dummy.prefix");
        mb.ignoredPath("ignore.this");

        Map<Class<?>, Set<String>> mappings = mb.getMappings();
        List<String> ignored = mb.getIgnoredPaths();

        assertTrue(mappings.containsKey(DummyMapping.class));
        assertTrue(mappings.get(DummyMapping.class).contains("dummy.prefix"));
        assertTrue(ignored.contains("ignore.this"));
    }
}
