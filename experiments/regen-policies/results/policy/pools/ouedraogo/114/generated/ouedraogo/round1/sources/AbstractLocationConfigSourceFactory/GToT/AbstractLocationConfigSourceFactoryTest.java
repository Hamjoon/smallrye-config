package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public methods.</li>
 *   <li>Basic functional verification of {@code getConfigSources}.</li>
 *   <li>Edge‑case handling when the configuration value is {@code null},
 *       empty or contains whitespace.</li>
 *   <li>Verification that the ordinal supplied by {@link ConfigValue}
 *       is correctly forwarded.</li>
 * </ul>
 */
public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigValue} implementation used in the tests. */
    private static class SimpleConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        SimpleConfigValue(String value, int ordinal) {
            this.value = value;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getRawValue() {
            return value;
        }

        @Override
        public int getConfigSourceOrdinal() {
            return ordinal;
        }

        @Override
        public ConfigSource getConfigSource() {
            return null;
        }
    }

    /** Simple {@link ConfigSourceContext} implementation used in the tests. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        SimpleConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The only name we care about is SMALLRYE_CONFIG_LOCATIONS.
            return configValue;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Dummy {@link ConfigSource} used as a return value from the test factory. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that
     * overrides the abstract methods and also captures the arguments passed to
     * {@code loadConfigSources(String[] locations, int ordinal)} so that the
     * test can assert correct delegation.
     */
    private static class TestLocationConfigSourceFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        final AtomicReference<String[]> capturedLocations = new AtomicReference<>();
        final AtomicReference<Integer> capturedOrdinal = new AtomicReference<>();

        @Override
        protected String[] getFileExtensions() {
            // Not used in the current tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used because we override loadConfigSources(String[] …)
            return new DummyConfigSource("unused");
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture arguments
            capturedLocations.set(locations);
            capturedOrdinal.set(ordinal);
            // Return a deterministic list so the test can verify the result.
            List<ConfigSource> list = new ArrayList<>();
            for (String loc : locations) {
                list.add(new DummyConfigSource("source-for-" + loc));
            }
            return list;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Public method extraction (for documentation / sanity check)          */
    /* ---------------------------------------------------------------------- */

    /**
     * Verifies that the only public method declared in
     * {@link AbstractLocationConfigSourceFactory} is {@code getConfigSources}.
     * (The class also inherits {@code getPriority} as a default method from the
     * {@link ConfigSourceFactory} interface, but it is not overridden here.)
     */
    @Test
    public void testPublicMethodExtraction() {
        // Use reflection to list public methods declared directly in the class.
        java.lang.reflect.Method[] methods = AbstractLocationConfigSourceFactory.class.getDeclaredMethods();
        List<String> publicSignatures = new ArrayList<>();
        for (java.lang.reflect.Method m : methods) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                publicSignatures.add(m.toString());
            }
        }
        // Expect exactly one public method: Iterable<ConfigSource> getConfigSources(ConfigSourceContext)
        assertThat(publicSignatures, hasSize(1));
        assertThat(publicSignatures.get(0),
                containsString("java.lang.Iterable<org.eclipse.microprofile.config.spi.ConfigSource> getConfigSources(io.smallrye.config.ConfigSourceContext)"));
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Basic functional tests                                                */
    /* ---------------------------------------------------------------------- */

    /**
     * When the configuration property {@code SMALLRYE_CONFIG_LOCATIONS} is absent
     * (i.e. {@code ConfigValue#getValue()} returns {@code null}), the factory
     * must return an empty {@link Iterable}.
     */
    @Test
    public void testGetConfigSources_NoValueReturnsEmpty() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        ConfigValue value = new SimpleConfigValue(null, 100);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull("Result must never be null", result);
        assertThat(result, iterableWithSize(0));
        // No delegation to loadConfigSources should have happened
        assertNull("loadConfigSources should not be invoked when value is null",
                factory.capturedLocations.get());
    }

    /**
     * When a non‑null, comma‑separated list of locations is supplied,
     * {@code getConfigSources} must delegate to {@code loadConfigSources(String[],
     * int)} with the correctly split and trimmed locations and the ordinal
     * supplied by {@link ConfigValue#getConfigSourceOrdinal()}.
     */
    @Test
    public void testGetConfigSources_DelegatesCorrectly() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        // Provide two locations with surrounding whitespace to test trimming.
        ConfigValue value = new SimpleConfigValue("  file:/a.properties , classpath:/b.properties  ", 250);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the factory captured the expected arguments.
        String[] captured = factory.capturedLocations.get();
        assertNotNull("Locations array should have been captured", captured);
        assertThat(captured, arrayContaining("file:/a.properties", "classpath:/b.properties"));
        assertEquals("Ordinal should be forwarded unchanged", Integer.valueOf(250), factory.capturedOrdinal.get());

        // Verify that the returned Iterable matches the list produced by the overridden method.
        List<ConfigSource> expected = Arrays.asList(
                new DummyConfigSource("source-for-file:/a.properties"),
                new DummyConfigSource("source-for-classpath:/b.properties"));
        assertThat(result, containsInAnyOrder(expected.toArray()));
    }

    /**
     * An empty string value should be interpreted as an empty location list.
     * The factory must therefore call {@code loadConfigSources} with an empty
     * array and return whatever that method yields (empty in our test subclass).
     */
    @Test
    public void testGetConfigSources_EmptyStringReturnsEmptyList() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        ConfigValue value = new SimpleConfigValue("", 10);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        String[] captured = factory.capturedLocations.get();
        assertNotNull("Locations array must be captured even for empty string", captured);
        assertThat(captured, arrayWithSize(0));
        assertEquals(Integer.valueOf(10), factory.capturedOrdinal.get());

        // Our overridden method returns an empty list for zero locations.
        assertThat(result, iterableWithSize(0));
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Edge‑case / exception scenarios                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * The underlying {@code newArrayConverter} splits on commas. Supplying
     * duplicate locations should result in duplicate {@link ConfigSource}
     * instances (the factory does not de‑duplicate). This test confirms that
     * the duplication is preserved.
     */
    @Test
    public void testGetConfigSources_DuplicateLocationsPreserved() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        ConfigValue value = new SimpleConfigValue("file:/dup.properties, file:/dup.properties", 5);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        String[] captured = factory.capturedLocations.get();
        assertNotNull(captured);
        assertThat(captured, arrayContaining("file:/dup.properties", "file:/dup.properties"));

        // Expect two distinct ConfigSource objects (same name but different instances)
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(2));
        assertNotSame(list.get(0), list.get(1));
    }

    /**
     * If the ordinal supplied by {@link ConfigValue} is negative, the factory
     * should still forward it unchanged. The test verifies that no validation
     * is performed inside {@code getConfigSources}.
     */
    @Test
    public void testGetConfigSources_NegativeOrdinalForwarded() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        ConfigValue value = new SimpleConfigValue("classpath:/neg.properties", -42);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        factory.getConfigSources(ctx);

        assertEquals(Integer.valueOf(-42), factory.capturedOrdinal.get());
    }

    /**
     * The {@code failOnMissingFile()} method is protected but part of the
     * contract of {@link AbstractLocationConfigSourceLoader}. This test simply
     * asserts that the implementation returns {@code true} as documented.
     */
    @Test
    public void testFailOnMissingFile_ReturnsTrue() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        assertTrue("failOnMissingFile should return true", factory.failOnMissingFile());
    }
}
