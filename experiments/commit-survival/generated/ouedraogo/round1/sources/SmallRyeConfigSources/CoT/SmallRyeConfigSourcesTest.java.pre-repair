package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigSourcesTest {

    /** -----------------------------------------------------------------------
     *  Helper: a minimal ConfigSource implementation used in the tests.
     *  --------------------------------------------------------------------- */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper: creates a ConfigSourceWithPriority instance.
     *  The real SmallRyeConfig.ConfigSourceWithPriority class is not shown,
     *  but in the library it has a public constructor that accepts a ConfigSource
     *  and an int priority and a method getSource().
     *  --------------------------------------------------------------------- */
    private static ConfigSourceWithPriority cswp(ConfigSource source, int priority) {
        // The constructor signature is inferred from the library source.
        return new ConfigSourceWithPriority(source, priority);
    }

    /** -----------------------------------------------------------------------
     *  Public methods of SmallRyeConfigSources (extracted):
     *
     *  1. SmallRyeConfigSources(List<ConfigSourceWithPriority> configSourcesWithPriorities)
     *  2. ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *  3. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *
     *  Inner static class ConfigValueConfigSourceWrapper (public methods):
     *  - ConfigValue getConfigValue(String propertyName)
     *  - Map<String, ConfigValue> getConfigValueProperties()
     *  - Map<String, String> getProperties()
     *  - String getValue(String propertyName)
     *  - Set<String> getPropertyNames()
     *  - String getName()
     *  - int getOrdinal()
     *  - static ConfigValueConfigSource wrap(ConfigSource configSource)
     *  --------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Basic functionality test: a property is found in the first source.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetValueFoundInFirstSource() {
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "SmallRye");
        ConfigSource source = new SimpleConfigSource("source1", 100, props);
        ConfigSourceWithPriority withPriority = cswp(source, 100);

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority));

        // context is not used by the implementation, we can pass null
        ConfigValue value = sources.getValue(null, "app.name");

        assertNotNull("ConfigValue should not be null when property exists", value);
        assertEquals("app.name", value.getName());
        assertEquals("SmallRye", value.getValue());
        // Position should be 0 because it is the first (and only) source
        assertEquals(0, value.getConfigSourcePosition());
        // The source name/ordinal should match the underlying ConfigSource
        assertEquals("source1", value.getConfigSourceName());
        assertEquals(100, value.getConfigSourceOrdinal());
    }

    /** -----------------------------------------------------------------------
     *  Basic functionality test: property is not present in any source.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetValueNotFoundReturnsNull() {
        ConfigSource empty = new SimpleConfigSource("empty", 200, Collections.emptyMap());
        ConfigSourceWithPriority withPriority = cswp(empty, 200);

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority));

        ConfigValue value = sources.getValue(null, "missing.prop");
        assertNull("ConfigValue should be null when property does not exist", value);
    }

    /** -----------------------------------------------------------------------
     *  Test that iterateNames returns the union of all property names from every
     *  wrapped ConfigSource, handling null property name sets safely.
     *  --------------------------------------------------------------------- */
    @Test
    public void testIterateNamesUnion() {
        Map<String, String> p1 = new HashMap<>();
        p1.put("a", "1");
        p1.put("b", "2");
        ConfigSource s1 = new SimpleConfigSource("s1", 100, p1);

        Map<String, String> p2 = new HashMap<>();
        p2.put("b", "22"); // duplicate on purpose
        p2.put("c", "3");
        ConfigSource s2 = new SimpleConfigSource("s2", 200, p2);

        List<ConfigSourceWithPriority> list = Arrays.asList(
                cswp(s1, 100),
                cswp(s2, 200));

        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);
        Iterator<String> it = sources.iterateNames(null);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        assertEquals("Union should contain exactly three distinct names", 3, names.size());
        assertTrue(names.containsAll(Arrays.asList("a", "b", "c")));
    }

    /** -----------------------------------------------------------------------
     *  Edge case: SmallRyeConfigSources constructed with an empty list.
     *  getValue must return null and iterateNames must be empty.
     *  --------------------------------------------------------------------- */
    @Test
    public void testEmptyConfigSources() {
        SmallRyeConfigSources sources = new SmallRyeConfigSources(Collections.emptyList());

        assertNull("getValue must return null when there are no sources",
                sources.getValue(null, "any"));

        Iterator<String> it = sources.iterateNames(null);
        assertFalse("Iterator should have no elements when there are no sources", it.hasNext());
    }

    /** -----------------------------------------------------------------------
     *  Verify that ConfigValueConfigSourceWrapper.wrap returns the original
     *  instance when the argument already implements ConfigValueConfigSource.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWrapperWrapReturnsSameWhenAlreadyConfigValueConfigSource() {
        // Create a ConfigValueConfigSource directly via the wrapper (it implements the interface)
        ConfigSource source = new SimpleConfigSource("wrapped", 300, Collections.singletonMap("x", "y"));
        ConfigValueConfigSource original = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);

        // Wrap again – should return the same instance (no double‑wrapping)
        ConfigValueConfigSource again = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(original);
        assertSame("wrap should return the same instance if already a ConfigValueConfigSource",
                original, again);
    }

    /** -----------------------------------------------------------------------
     *  Test ConfigValueConfigSourceWrapper.getConfigValue returns a ConfigValue
     *  when the underlying ConfigSource contains the requested property and
     *  returns null otherwise.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWrapperGetConfigValue() {
        Map<String, String> props = new HashMap<>();
        props.put("key1", "value1");
        ConfigSource source = new SimpleConfigSource("testSource", 400, props);
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);

        ConfigValue cv = wrapper.getConfigValue("key1");
        assertNotNull(cv);
        assertEquals("key1", cv.getName());
        assertEquals("value1", cv.getValue());
        assertEquals("testSource", cv.getConfigSourceName());
        assertEquals(400, cv.getConfigSourceOrdinal());

        // missing key
        assertNull("Should return null for unknown property", wrapper.getConfigValue("unknown"));
    }

    /** -----------------------------------------------------------------------
     *  Test that ConfigValueConfigSourceWrapper correctly forwards getProperties,
     *  getPropertyNames, getName and getOrdinal.
     *  --------------------------------------------------------------------- */
    @Test
    public void testWrapperForwardingMethods() {
        Map<String, String> props = new HashMap<>();
        props.put("p", "v");
        ConfigSource source = new SimpleConfigSource("forwardSource", 123, props);
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);

        assertEquals("forwardSource", wrapper.getName());
        assertEquals(123, wrapper.getOrdinal());
        assertEquals(props, wrapper.getProperties());
        assertEquals(props.keySet(), wrapper.getPropertyNames());
    }
}
