package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigSourcesTest {

    /** Simple ConfigSource that also implements ConfigValueConfigSource */
    static class SimpleConfigSource implements ConfigSource, ConfigValueConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            String value = getValue(propertyName);
            if (value == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(propertyName)
                    .withValue(value)
                    .withRawValue(value)
                    .withConfigSourceName(getName())
                    .withConfigSourceOrdinal(getOrdinal())
                    .build();
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            Map<String, ConfigValue> result = new HashMap<>();
            for (String key : properties.keySet()) {
                result.put(key, getConfigValue(key));
            }
            return result;
        }
    }

    /** Minimal ConfigSourceInterceptorContext implementation for testing */
    static class TestContext implements ConfigSourceInterceptorContext {
        private final ConfigValue fallbackValue;
        private final Iterator<String> nameIterator;

        TestContext(ConfigValue fallbackValue, Iterator<String> nameIterator) {
            this.fallbackValue = fallbackValue;
            this.nameIterator = nameIterator;
        }

        @Override
        public ConfigValue proceed(String name) {
            return fallbackValue;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Helper to create a ConfigSourceWithPriority – assumes a public constructor (ConfigSource source, int priority) */
    private ConfigSourceWithPriority createCsp(ConfigSource source, int priority) {
        // The SmallRyeConfig.ConfigSourceWithPriority class is public static and has a public constructor
        // taking a ConfigSource and its priority. If the constructor signature differs, reflection can be used.
        return new ConfigSourceWithPriority(source, priority);
    }

    @Test
    public void testConstructorFiltersByNegativeFlag() {
        // Positive priority source (should be kept when negative == false)
        SimpleConfigSource positiveSource = new SimpleConfigSource(
                "positive", 100, Map.of("pos.key", "posVal"));
        ConfigSourceWithPriority posCsp = createCsp(positiveSource, 100);

        // Negative priority source (should be kept when negative == true)
        SimpleConfigSource negativeSource = new SimpleConfigSource(
                "negative", -10, Map.of("neg.key", "negVal"));
        ConfigSourceWithPriority negCsp = createCsp(negativeSource, -10);

        // Build SmallRyeConfigSources with negative = false → only positive source kept
        SmallRyeConfigSources positiveOnly = new SmallRyeConfigSources(
                List.of(posCsp, negCsp), false);
        assertFalse("negative flag should be false", positiveOnly.negative());

        // The internal list is private; we verify behaviour via getValue()
        ConfigValue result = positiveOnly.getValue(
                new TestContext(null, Collections.emptyIterator()), "pos.key");
        assertNotNull("Value from positive source must be found", result);
        assertEquals("posVal", result.getValue());
        assertEquals("positive", result.getConfigSourceName());

        // Verify that a key only present in the negative source is not found and falls back to context
        ConfigValue fallback = ConfigValue.builder().withName("missing").withValue("fallback").build();
        ConfigValue missing = positiveOnly.getValue(
                new TestContext(fallback, Collections.emptyIterator()), "neg.key");
        assertSame("Should fallback to context value", fallback, missing);
    }

    @Test
    public void testConstructorFiltersWhenNegativeTrue() {
        // Positive priority source (should be ignored when negative == true)
        SimpleConfigSource positiveSource = new SimpleConfigSource(
                "positive", 200, Map.of("pos.key", "posVal"));
        ConfigSourceWithPriority posCsp = createCsp(positiveSource, 200);

        // Negative priority source (should be kept)
        SimpleConfigSource negativeSource = new SimpleConfigSource(
                "negative", -5, Map.of("neg.key", "negVal"));
        ConfigSourceWithPriority negCsp = createCsp(negativeSource, -5);

        SmallRyeConfigSources negativeOnly = new SmallRyeConfigSources(
                List.of(posCsp, negCsp), true);
        assertTrue("negative flag should be true", negativeOnly.negative());

        // Positive key should not be found, fallback to context
        ConfigValue fallback = ConfigValue.builder().withName("fallback").withValue("fallbackVal").build();
        ConfigValue resultPos = negativeOnly.getValue(
                new TestContext(fallback, Collections.emptyIterator()), "pos.key");
        assertSame("Positive key should fall back", fallback, resultPos);

        // Negative key should be found
        ConfigValue resultNeg = negativeOnly.getValue(
                new TestContext(null, Collections.emptyIterator()), "neg.key");
        assertNotNull(resultNeg);
        assertEquals("negVal", resultNeg.getValue());
        assertEquals("negative", resultNeg.getConfigSourceName());
    }

    @Test
    public void testGetValueReturnsFirstMatchAndSetsPosition() {
        // Two sources with overlapping keys; first source should win and position be 0
        SimpleConfigSource first = new SimpleConfigSource(
                "first", 300, Map.of("common", "firstVal"));
        SimpleConfigSource second = new SimpleConfigSource(
                "second", 400, Map.of("common", "secondVal"));
        ConfigSourceWithPriority csp1 = createCsp(first, 300);
        ConfigSourceWithPriority csp2 = createCsp(second, 400);

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                List.of(csp1, csp2), false);

        ConfigValue result = sources.getValue(
                new TestContext(null, Collections.emptyIterator()), "common");

        assertNotNull(result);
        assertEquals("firstVal", result.getValue());
        assertEquals(0, result.getConfigSourcePosition());
        assertEquals("first", result.getConfigSourceName());
    }

    @Test
    public void testIterateNamesCombinesContextAndConfigSources() {
        SimpleConfigSource source = new SimpleConfigSource(
                "src", 100, Map.of("a", "1", "b", "2"));
        ConfigSourceWithPriority csp = createCsp(source, 100);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                List.of(csp), false);

        List<String> contextNames = List.of("c1", "c2");
        Iterator<String> combined = sources.iterateNames(
                new TestContext(null, contextNames.iterator()));

        List<String> collected = new ArrayList<>();
        while (combined.hasNext()) {
            collected.add(combined.next());
        }

        // Expected order: context names first, then source property names (order of Set is undefined,
        // so we assert that all expected elements are present)
        assertTrue(collected.containsAll(contextNames));
        assertTrue(collected.containsAll(List.of("a", "b")));
        assertEquals(contextNames.size() + 2, collected.size());
    }

    @Test
    public void testIterateNamesSkipsEmptyConfigSource() {
        // ConfigSource that returns empty property names
        SimpleConfigSource emptySource = new SimpleConfigSource(
                "empty", 100, Collections.emptyMap());
        ConfigSourceWithPriority emptyCsp = createCsp(emptySource, 100);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                List.of(emptyCsp), false);

        Iterator<String> iterator = sources.iterateNames(
                new TestContext(null, Collections.emptyIterator()));

        assertFalse("Iterator should have no elements", iterator.hasNext());
    }

    @Test
    public void testWrapperWrapsNonConfigValueConfigSource() {
        SimpleConfigSource plain = new SimpleConfigSource(
                "plain", 10, Map.of("k", "v"));
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(plain);
        assertNotNull(wrapped);
        assertTrue("Wrapped instance should be a ConfigValueConfigSourceWrapper",
                wrapped instanceof ConfigValueConfigSourceWrapper);
        // Ensure the wrapper delegates correctly
        ConfigValue cv = wrapped.getConfigValue("k");
        assertNotNull(cv);
        assertEquals("v", cv.getValue());
        assertEquals("plain", cv.getConfigSourceName());
    }

    @Test
    public void testWrapperReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a ConfigValueConfigSource directly (SimpleConfigSource implements it)
        SimpleConfigSource cvs = new SimpleConfigSource(
                "cvs", 20, Map.of("x", "y"));
        ConfigValueConfigSource already = cvs; // implements the interface
        ConfigValueConfigSource result = ConfigValueConfigSourceWrapper.wrap(already);
        // Should be the same instance, not a new wrapper
        assertSame("Should return the same instance when already a ConfigValueConfigSource", already, result);
    }
}
