package io.smallrye.config;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;


import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigSourcesTest {

    /* -------------------------------------------------------------
     * Helper classes – simple concrete implementations of the library
     * interfaces that are needed for the tests.
     * ------------------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation backed by a map. */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation. */
    static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> overrides;
        private final Iterator<String> nameIterator;

        SimpleContext(Map<String, ConfigValue> overrides, Collection<String> names) {
            this.overrides = overrides != null ? new HashMap<>(overrides) : Collections.emptyMap();
            this.nameIterator = names != null ? names.iterator() : Collections.emptyIterator();
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return the override value if present, otherwise null.
            return overrides.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Simple {@link ConfigValueConfigSource} that delegates to a {@link ConfigSource}. */
    static class SimpleConfigValueConfigSource implements ConfigValueConfigSource {
        private final ConfigSource delegate;

        SimpleConfigValueConfigSource(ConfigSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            String value = delegate.getValue(propertyName);
            if (value == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(propertyName)
                    .withValue(value)
                    .withRawValue(value)
                    .withConfigSourceName(delegate.getName())
                    .withConfigSourceOrdinal(delegate.getOrdinal())
                    .build();
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            Map<String, ConfigValue> result = new HashMap<>();
            for (String name : delegate.getPropertyNames()) {
                ConfigValue cv = getConfigValue(name);
                if (cv != null) {
                    result.put(name, cv);
                }
            }
            return result;
        }

        @Override
        public Map<String, String> getProperties() {
            return delegate.getProperties();
        }

        @Override
        public String getValue(String propertyName) {
            return delegate.getValue(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return delegate.getPropertyNames();
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public int getOrdinal() {
            return delegate.getOrdinal();
        }
    }

    /* -------------------------------------------------------------
     * 1.  Public methods of SmallRyeConfigSources (including the wrapper)
     * ------------------------------------------------------------- */

    // SmallRyeConfigSources
    //   - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    //   - Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    //   - boolean negative()
    // ConfigValueConfigSourceWrapper (static inner class)
    //   - ConfigValue getConfigValue(String propertyName)
    //   - Map<String, ConfigValue> getConfigValueProperties()
    //   - Map<String, String> getProperties()
    //   - String getValue(String propertyName)
    //   - Set<String> getPropertyNames()
    //   - String getName()
    //   - int getOrdinal()
    //   - static ConfigValueConfigSource wrap(ConfigSource configSource)

    /* -------------------------------------------------------------
     * 2.  Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetValueFoundInFirstConfigSource() throws Exception {
        // Arrange – a config source that contains the property "foo" → "bar"
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, props);
        ConfigValueConfigSource cvSource = new SimpleConfigValueConfigSource(source);

        // ConfigSourceWithPriority – the real class has a public ctor (ConfigSource, int)
        // Use reflection to create it, because the constructor is not shown in the snippet.
        Class<?> cspClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSourceWithPriority");
        Object csp = cspClass.getConstructor(ConfigSource.class, int.class)
                .newInstance(source, 100);

        @SuppressWarnings("unchecked")
        List<ConfigSourceWithPriority> list = Collections.singletonList((ConfigSourceWithPriority) csp);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, false);

        // Context – no fallback value
        SimpleContext context = new SimpleContext(Collections.emptyMap(), Collections.emptyList());

        // Act
        ConfigValue result = sources.getValue(context, "foo");

        // Assert
        assertNotNull(result);
        assertEquals("foo", result.getName());
        assertEquals("bar", result.getValue());
        assertEquals("test-source", result.getConfigSourceName());
        assertEquals(0, result.getConfigSourcePosition()); // first source → position 0
    }

    @Test
    public void testGetValueFallsBackToContextWhenNotPresent() throws Exception {
        // Arrange – a config source that does **not** contain "missing"
        SimpleConfigSource source = new SimpleConfigSource("empty-source", 200, Collections.emptyMap());
        ConfigValueConfigSource cvSource = new SimpleConfigValueConfigSource(source);
        Class<?> cspClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSourceWithPriority");
        Object csp = cspClass.getConstructor(ConfigSource.class, int.class)
                .newInstance(source, 200);
        @SuppressWarnings("unchecked")
        List<ConfigSourceWithPriority> list = Collections.singletonList((ConfigSourceWithPriority) csp);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, false);

        // Context – supplies a fallback ConfigValue
        ConfigValue fallback = ConfigValue.builder()
                .withName("missing")
                .withValue("fallback")
                .withRawValue("fallback")
                .withConfigSourceName("fallback-context")
                .withConfigSourceOrdinal(0)
                .build();
        Map<String, ConfigValue> overrides = Collections.singletonMap("missing", fallback);
        SimpleContext context = new SimpleContext(overrides, Collections.emptyList());

        // Act
        ConfigValue result = sources.getValue(context, "missing");

        // Assert – should be the fallback supplied by the context
        assertNotNull(result);
        assertEquals("fallback", result.getValue());
        assertEquals("fallback-context", result.getConfigSourceName());
    }

    @Test
    public void testNegativeFlagFiltersCorrectly() throws Exception {
        // Positive‑priority source (should be ignored when negative==true)
        SimpleConfigSource positive = new SimpleConfigSource("positive", 10,
                Collections.singletonMap("key", "pos"));
        // Negative‑priority source (should be kept when negative==true)
        SimpleConfigSource negative = new SimpleConfigSource("negative", -10,
                Collections.singletonMap("key", "neg"));

        Class<?> cspClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSourceWithPriority");
        Object posCsp = cspClass.getConstructor(ConfigSource.class, int.class)
                .newInstance(positive, 10);
        Object negCsp = cspClass.getConstructor(ConfigSource.class, int.class)
                .newInstance(negative, -10);

        @SuppressWarnings("unchecked")
        List<ConfigSourceWithPriority> list = Arrays.asList(
                (ConfigSourceWithPriority) posCsp,
                (ConfigSourceWithPriority) negCsp);

        // Build the interceptor with negative==true → only the negative‑priority source stays
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, true);
        assertTrue(sources.negative());

        SimpleContext context = new SimpleContext(Collections.emptyMap(), Collections.emptyList());

        ConfigValue result = sources.getValue(context, "key");
        assertNotNull(result);
        // The value must come from the *negative* source
        assertEquals("neg", result.getValue());
        assertEquals("negative", result.getConfigSourceName());
    }

    @Test
    public void testIterateNamesCombinesContextAndConfigSources() throws Exception {
        // Context supplies "c1"
        SimpleContext context = new SimpleContext(Collections.emptyMap(),
                Collections.singletonList("c1"));

        // Config source supplies "s1" and "s2"
        Map<String, String> props = new LinkedHashMap<>();
        props.put("s1", "v1");
        props.put("s2", "v2");
        SimpleConfigSource source = new SimpleConfigSource("src", 300, props);
        Class<?> cspClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSourceWithPriority");
        Object csp = cspClass.getConstructor(ConfigSource.class, int.class)
                .newInstance(source, 300);
        @SuppressWarnings("unchecked")
        List<ConfigSourceWithPriority> list = Collections.singletonList((ConfigSourceWithPriority) csp);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, false);

        Iterator<String> it = sources.iterateNames(context);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected order: first the names from the context, then the names from the source
        assertThat(collected, contains("c1", "s1", "s2"));
    }

    /* -------------------------------------------------------------
     * 3.  Edge‑case / exception tests for the wrapper class
     * ------------------------------------------------------------- */

    @Test
    public void testWrapperReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Build a ConfigValueConfigSource directly
        SimpleConfigSource source = new SimpleConfigSource("src", 0, Collections.emptyMap());
        SimpleConfigValueConfigSource cvSource = new SimpleConfigValueConfigSource(source);

        // Wrap – should return the same instance because it already implements the interface
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(cvSource);
        assertSame(cvSource, wrapped);
    }

    @Test
    public void testWrapperCreatesWrapperForPlainConfigSource() {
        SimpleConfigSource source = new SimpleConfigSource("plain", 1,
                Collections.singletonMap("p", "v"));
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(source);
        assertNotNull(wrapped);
        // The wrapper must delegate correctly
        ConfigValue cv = wrapped.getConfigValue("p");
        assertNotNull(cv);
        assertEquals("v", cv.getValue());
        assertEquals("plain", cv.getConfigSourceName());
    }

    @Test
    public void testWrapperGetConfigValueReturnsNullWhenPropertyMissing() {
        SimpleConfigSource source = new SimpleConfigSource("empty", 5, Collections.emptyMap());
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(source);
        ConfigValue cv = wrapped.getConfigValue("does-not-exist");
        assertNull(cv);
    }

    @Test
    public void testWrapperExposesUnderlyingMetadata() {
        SimpleConfigSource source = new SimpleConfigSource("meta", 42,
                Collections.singletonMap("k", "v"));
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(source);

        assertEquals("meta", wrapped.getName());
        assertEquals(42, wrapped.getOrdinal());
        assertEquals("v", wrapped.getValue("k"));
        assertEquals(Collections.singleton("k"), wrapped.getPropertyNames());
        assertEquals(Collections.singletonMap("k", "v"), wrapped.getProperties());
    }
}
