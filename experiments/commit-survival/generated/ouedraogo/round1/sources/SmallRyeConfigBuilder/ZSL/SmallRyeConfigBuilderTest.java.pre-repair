package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.Converters;
import io.smallrye.config.EnvConfigSource;
import io.smallrye.config.SysPropConfigSource;
import io.smallrye.config._private.ConfigMessages;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigBuilder}.
 *
 * The tests focus on the public API and on the internal state that can be
 * inspected through the provided getters.  No external libraries are used for
 * mocking – only real implementations that are part of the SmallRye Config
 * source tree are instantiated.
 */
public class SmallRyeConfigBuilderTest {

    @Test
    public void testAddAndSetFlags() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // default values
        assertFalse(builder.isAddDiscoveredCustomizers());
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddDefaultInterceptors());

        // set via fluent methods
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

        // toggle boolean setters
        builder.setAddDefaultSources(true);
        builder.setAddDefaultInterceptors(true);
        builder.setAddDiscoveredSources(false);
        builder.setAddDiscoveredConverters(false);

        assertTrue(builder.isAddDefaultSources());
        assertTrue(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        assertFalse(builder.isAddDiscoveredConverters());
    }

    @Test
    public void testClassLoaderConfiguration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader original = builder.getClassLoader();

        ClassLoader custom = new URLClassLoader(new java.net.URL[0], null);
        builder.forClassLoader(custom);
        assertSame(custom, builder.getClassLoader());

        // reset to original
        builder.forClassLoader(original);
        assertSame(original, builder.getClassLoader());
    }

    @Test
    public void testWithDefaultValues() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withDefaultValue("key1", "value1");
        assertEquals("value1", builder.getDefaultValues().get("key1"));

        Map<String, String> bulk = new HashMap<>();
        bulk.put("key2", "value2");
        bulk.put("key3", "value3");
        builder.withDefaultValues(bulk);
        assertEquals("value2", builder.getDefaultValues().get("key2"));
        assertEquals("value3", builder.getDefaultValues().get("key3"));
        assertEquals(3, builder.getDefaultValues().size());
    }

    @Test
    public void testProfileHandlingAndDefaultInterceptorsFlag() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // before adding a profile no default interceptors
        assertFalse(builder.isAddDefaultInterceptors());

        builder.withProfile("dev");
        assertTrue(builder.isAddDefaultInterceptors());
        assertThat(builder.getProfiles(), contains("dev"));

        builder.withProfiles(Arrays.asList("test", "prod"));
        assertThat(builder.getProfiles(), contains("dev", "test", "prod"));
    }

    @Test
    public void testSecretKeysConfiguration() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        builder.withSecretKeys("my.secret", "another.secret");
        Set<String> expected = new HashSet<>(Arrays.asList("my.secret", "another.secret"));
        assertEquals(expected, builder.secretKeys);
    }

    @Test
    public void testValidatorDiscoveryFallback() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // No validator service is present – should return EMPTY
        builder.setAddDiscoveredValidator(true);
        ConfigValidator validator = builder.getValidator();
        assertSame(ConfigValidator.EMPTY, validator);
    }

    @Test
    public void testCustomValidatorAssignment() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigValidator custom = new ConfigValidator() {
            @Override public void validateMapping(Class<?> mappingClass, String prefix, Object mappingObject) {}
            @Override public ConfigValidator EMPTY() { return ConfigValidator.EMPTY; }
        };
        builder.withValidator(custom);
        assertSame(custom, builder.getValidator());
    }

    @Test
    public void testConverterRegistrationAndPriorityReplacement() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Register a converter for String with low priority
        builder.withConverter(String.class, 100, Converters.STRING_CONVERTER);
        Map<Type, SmallRyeConfigBuilder.ConverterWithPriority> map = builder.getConverters();
        assertTrue(map.containsKey(String.class));
        SmallRyeConfigBuilder.ConverterWithPriority cpLow = map.get(String.class);
        int lowPriority = getPriorityFromConverterWithPriority(cpLow);
        assertEquals(100, lowPriority);

        // Register another converter for the same type with higher priority – should replace
        builder.withConverter(String.class, 200, Converters.STRING_CONVERTER);
        SmallRyeConfigBuilder.ConverterWithPriority cpHigh = builder.getConverters().get(String.class);
        int highPriority = getPriorityFromConverterWithPriority(cpHigh);
        assertEquals(200, highPriority);
        assertNotSame(cpLow, cpHigh);

        // Register a lower‑priority converter – should be ignored
        builder.withConverter(String.class, 150, Converters.STRING_CONVERTER);
        SmallRyeConfigBuilder.ConverterWithPriority cpAfter = builder.getConverters().get(String.class);
        assertSame(cpHigh, cpAfter);
    }

    /**
     * Helper that uses reflection to read the private {@code priority} field of
     * {@link SmallRyeConfigBuilder.ConverterWithPriority}.
     */
    private int getPriorityFromConverterWithPriority(Object cp) throws Exception {
        Field f = cp.getClass().getDeclaredField("priority");
        f.setAccessible(true);
        return (int) f.get(cp);
    }

    @Test
    public void testStaticAddConverterUtility() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Directly use the static utility method
        SmallRyeConfigBuilder.addConverter(Integer.class, 300, Converters.STRING_CONVERTER, builder.getConverters());

        SmallRyeConfigBuilder.ConverterWithPriority cp = builder.getConverters().get(Integer.class);
        assertNotNull(cp);
        assertEquals(300, getPriorityFromConverterWithPriority(cp));
    }

    @Test
    public void testGetDefaultSourcesContainsExpectedImplementations() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        List<ConfigSource> defaults = builder.getDefaultSources();
        // The list must contain at least one EnvConfigSource and one SysPropConfigSource
        boolean hasEnv = defaults.stream().anyMatch(s -> s instanceof EnvConfigSource);
        boolean hasSys = defaults.stream().anyMatch(s -> s instanceof SysPropConfigSource);
        assertTrue("EnvConfigSource should be part of default sources", hasEnv);
        assertTrue("SysPropConfigSource should be part of default sources", hasSys);
    }

    @Test
    public void testDefaultInterceptorsOrdering() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Force default interceptors creation
        builder.addDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();

        // Verify that the list is sorted according to priority (lower value = higher priority)
        List<Integer> priorities = interceptors.stream()
                .map(SmallRyeConfigBuilder.InterceptorWithPriority::getPriority)
                .collect(Collectors.toList());

        List<Integer> sorted = new ArrayList<>(priorities);
        Collections.sort(sorted);
        assertEquals(sorted, priorities);
    }

    @Test
    public void testCustomizersAreAppliedDuringBuild() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Define two customizers with distinct priorities
        SmallRyeConfigBuilderCustomizer high = new SmallRyeConfigBuilderCustomizer() {
            @Override public void configBuilder(SmallRyeConfigBuilder b) {
                b.withDefaultValue("high", "yes");
            }
            @Override public int priority() { return 200; }
        };
        SmallRyeConfigBuilderCustomizer low = new SmallRyeConfigBuilderCustomizer() {
            @Override public void configBuilder(SmallRyeConfigBuilder b) {
                b.withDefaultValue("low", "yes");
            }
            @Override public int priority() { return 100; }
        };

        builder.withCustomizers(low, high);
        SmallRyeConfig config = builder.build();

        // The customizers should have been executed, populating default values
        assertEquals("yes", config.getDefaultValues().get("low"));
        assertEquals("yes", config.getDefaultValues().get("high"));
    }

    @Test
    public void testMappingBuilderIsAccessible() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        ConfigMappingProvider.Builder mappings = builder.getMappingsBuilder();
        assertNotNull(mappings);

        // Add a dummy mapping class (use java.lang.String as a stand‑in – the builder does not validate)
        builder.withMapping(String.class, "dummy.prefix");
        // No direct way to assert inside the builder, but the call must not throw
    }

    @Test
    public void testWithSourcesAddsToInternalList() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Use a real ConfigSource implementation – EnvConfigSource is suitable
        ConfigSource env = new EnvConfigSource();
        builder.withSources(env);
        assertTrue(builder.getSources().contains(env));
    }

    @Test
    public void testWithInterceptorsAddsCorrectWrapper() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Simple interceptor implementation
        ConfigSourceInterceptor interceptor = new ConfigSourceInterceptor() {
            @Override public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                return null;
            }
        };
        builder.withInterceptors(interceptor);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size());

        // Ensure the wrapped interceptor is the same instance we supplied
        ConfigSourceInterceptor extracted = list.get(0).getInterceptor(new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { return null; }
            @Override public ConfigValue restart(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        });
        assertSame(interceptor, extracted);
    }
}
