package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SmallRyeConfigSourcesTest {

    @Mock
    ConfigSourceInterceptorContext contextMock;

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Very small concrete ConfigSource implementation used only for the
     * {@code ConfigValueConfigSourceWrapper} tests. It stores a name, an ordinal
     * and a map of properties.
     */
    private static class SimpleConfigSource implements org.eclipse.microprofile.config.spi.ConfigSource {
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

    // -------------------------------------------------------------------------
    // Test data
    // -------------------------------------------------------------------------

    private ConfigValue expectedValueFromSource;
    private ConfigValueConfigSource sourceWithValue;
    private ConfigValueConfigSource sourceWithoutValue;

    @Before
    public void setUp() {
        // Build a ConfigValue that a real ConfigSource would return
        expectedValueFromSource = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .build();

        // First source: returns a ConfigValue for "my.prop"
        sourceWithValue = mock(ConfigValueConfigSource.class);
        when(sourceWithValue.getConfigValue("my.prop")).thenReturn(expectedValueFromSource);
        when(sourceWithValue.getPropertyNames()).thenReturn(Set.of("my.prop"));

        // Second source: returns null for any property (simulates missing property)
        sourceWithoutValue = mock(ConfigValueConfigSource.class);
        when(sourceWithoutValue.getConfigValue(anyString())).thenReturn(null);
        when(sourceWithoutValue.getPropertyNames()).thenReturn(Collections.emptySet());

        // Context default behaviour (used in tests that do not override it)
        when(contextMock.proceed(anyString())).thenReturn(null);
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
    }

    // -------------------------------------------------------------------------
    // Tests for constructor filtering based on priority / negative flag
    // -------------------------------------------------------------------------

    @Test
    public void constructorFiltersAccordingToNegativeFlag() {
        // Mock two ConfigSourceWithPriority objects: one negative, one positive
        ConfigSourceWithPriority negativePriority = mock(ConfigSourceWithPriority.class);
        ConfigSourceWithPriority positivePriority = mock(ConfigSourceWithPriority.class);

        when(negativePriority.priority()).thenReturn(-5);
        when(positivePriority.priority()).thenReturn(10);

        // Both return the same stub ConfigSource (the wrapper will ignore the
        // actual type – we only care about the filtering logic)
        ConfigSource dummySource = mock(ConfigSource.class);
        when(negativePriority.getSource()).thenReturn(dummySource);
        when(positivePriority.getSource()).thenReturn(dummySource);

        // Build the SmallRyeConfigSources with negative = true, i.e. keep only
        // sources whose priority < 0
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(negativePriority, positivePriority), true);

        // Internally the list should contain exactly one element (the wrapped
        // negative‑priority source)
        assertThat(getInternalListSize(configSources), is(1));
        // Verify that the stored source indeed comes from the negative‑priority object
        ConfigValueConfigSource stored = getInternalListElement(configSources, 0);
        assertSame(dummySource, unwrapIfWrapped(stored));
    }

    @Test
    public void constructorKeepsOnlyNonNegativeWhenFlagIsFalse() {
        ConfigSourceWithPriority negativePriority = mock(ConfigSourceWithPriority.class);
        ConfigSourceWithPriority zeroPriority = mock(ConfigSourceWithPriority.class);
        ConfigSourceWithPriority positivePriority = mock(ConfigSourceWithPriority.class);

        when(negativePriority.priority()).thenReturn(-1);
        when(zeroPriority.priority()).thenReturn(0);
        when(positivePriority.priority()).thenReturn(5);

        ConfigSource dummySource = mock(ConfigSource.class);
        when(negativePriority.getSource()).thenReturn(dummySource);
        when(zeroPriority.getSource()).thenReturn(dummySource);
        when(positivePriority.getSource()).thenReturn(dummySource);

        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(negativePriority, zeroPriority, positivePriority), false);

        // Expected: zero and positive priorities (0 is not < 0, therefore kept)
        assertThat(getInternalListSize(configSources), is(2));
        // Ensure the first stored element corresponds to the zero‑priority source
        ConfigValueConfigSource first = getInternalListElement(configSources, 0);
        assertSame(dummySource, unwrapIfWrapped(first));
    }

    // -------------------------------------------------------------------------
    // Tests for getValue()
    // -------------------------------------------------------------------------

    @Test
    public void getValueReturnsFirstMatchingConfigValueAndSetsPosition() {
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(wrap(sourceWithValue), wrap(sourceWithoutValue)), false);

        ConfigValue result = configSources.getValue(contextMock, "my.prop");

        // The value must be the one supplied by the first source
        assertThat(result.getName(), is("my.prop"));
        assertThat(result.getValue(), is("123"));
        // Position must be 0 because it came from the first source in the list
        assertThat(result.getConfigSourcePosition(), is(0));
        // Context.proceed must NOT have been called
        verify(contextMock, never()).proceed(anyString());
    }

    @Test
    public void getValueFallsBackToContextWhenNoSourceProvidesValue() {
        // Both sources return null for the requested key
        ConfigValueConfigSource empty1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource empty2 = mock(ConfigValueConfigSource.class);
        when(empty1.getConfigValue(anyString())).thenReturn(null);
        when(empty2.getConfigValue(anyString())).thenReturn(null);

        ConfigValue fallback = ConfigValue.builder()
                .withName("fallback")
                .withValue("fallbackValue")
                .build();
        when(contextMock.proceed("missing.prop")).thenReturn(fallback);

        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(wrap(empty1), wrap(empty2)), false);

        ConfigValue result = configSources.getValue(contextMock, "missing.prop");

        assertSame(fallback, result);
        verify(contextMock, times(1)).proceed("missing.prop");
    }

    // -------------------------------------------------------------------------
    // Tests for iterateNames()
    // -------------------------------------------------------------------------

    @Test
    public void iterateNamesCombinesContextAndConfigSourcesInCorrectOrder() {
        // Context iterator supplies ["c1"]
        Iterator<String> ctxIter = List.of("c1").iterator();
        when(contextMock.iterateNames()).thenReturn(ctxIter);

        // First source provides ["a","b"]; second source provides none
        ConfigValueConfigSource src1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource src2 = mock(ConfigValueConfigSource.class);
        when(src1.getPropertyNames()).thenReturn(Set.of("a", "b"));
        when(src2.getPropertyNames()).thenReturn(Collections.emptySet());

        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(wrap(src1), wrap(src2)), false);

        Iterator<String> it = configSources.iterateNames(contextMock);

        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected order: context first, then source1's properties
        assertThat(collected, contains("c1", "a", "b"));
    }

    @Test
    public void iterateNamesHandlesEmptyContextAndEmptySourcesGracefully() {
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());

        ConfigValueConfigSource emptySrc = mock(ConfigValueConfigSource.class);
        when(emptySrc.getPropertyNames()).thenReturn(Collections.emptySet());

        SmallRyeConfigSources configSources = new SmallRyeConfigSources(
                List.of(wrap(emptySrc)), false);

        Iterator<String> it = configSources.iterateNames(contextMock);
        assertFalse(it.hasNext());
    }

    // -------------------------------------------------------------------------
    // Tests for negative()
    // -------------------------------------------------------------------------

    @Test
    public void negativeReturnsConstructorFlag() {
        SmallRyeConfigSources negativeTrue = new SmallRyeConfigSources(Collections.emptyList(), true);
        SmallRyeConfigSources negativeFalse = new SmallRyeConfigSources(Collections.emptyList(), false);
        assertTrue(negativeTrue.negative());
        assertFalse(negativeFalse.negative());
    }

    // -------------------------------------------------------------------------
    // Tests for ConfigValueConfigSourceWrapper
    // -------------------------------------------------------------------------

    @Test
    public void wrapperCreatesConfigValueFromUnderlyingConfigSource() {
        Map<String, String> props = Map.of("my.prop", "myValue");
        SimpleConfigSource simple = new SimpleConfigSource("simpleSource", 300, props);

        ConfigValueConfigSourceWrapper wrapper = new ConfigValueConfigSourceWrapper(simple);

        ConfigValue cv = wrapper.getConfigValue("my.prop");
        assertNotNull(cv);
        assertThat(cv.getName(), is("my.prop"));
        assertThat(cv.getValue(), is("myValue"));
        assertThat(cv.getConfigSourceName(), is("simpleSource"));
        assertThat(cv.getConfigSourceOrdinal(), is(300));
    }

    @Test
    public void wrapperReturnsNullWhenPropertyMissing() {
        SimpleConfigSource simple = new SimpleConfigSource("emptySource", 100, Collections.emptyMap());
        ConfigValueConfigSourceWrapper wrapper = new ConfigValueConfigSourceWrapper(simple);
        assertNull(wrapper.getConfigValue("no.such.prop"));
    }

    @Test
    public void wrapperDelegatesOtherMethods() {
        SimpleConfigSource simple = new SimpleConfigSource("delegator", 42,
                Map.of("k1", "v1", "k2", "v2"));
        ConfigValueConfigSourceWrapper wrapper = new ConfigValueConfigSourceWrapper(simple);

        assertEquals("delegator", wrapper.getName());
        assertEquals(42, wrapper.getOrdinal());
        assertEquals("v1", wrapper.getValue("k1"));
        assertEquals(Set.of("k1", "k2"), wrapper.getPropertyNames());
        assertEquals(Map.of("k1", "v1", "k2", "v2"), wrapper.getProperties());
    }

    // -------------------------------------------------------------------------
    // Utility methods to access the private list inside SmallRyeConfigSources
    // -------------------------------------------------------------------------

    private static int getInternalListSize(SmallRyeConfigSources src) {
        try {
            var field = SmallRyeConfigSources.class.getDeclaredField("configSources");
            field.setAccessible(true);
            List<?> list = (List<?>) field.get(src);
            return list.size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static ConfigValueConfigSource getInternalListElement(SmallRyeConfigSources src, int index) {
        try {
            var field = SmallRyeConfigSources.class.getDeclaredField("configSources");
            field.setAccessible(true);
            List<?> list = (List<?>) field.get(src);
            return (ConfigValueConfigSource) list.get(index);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static ConfigSource unwrapIfWrapped(ConfigValueConfigSource cvs) {
        // The wrapper is the only concrete class we know; otherwise we return as‑is
        if (cvs instanceof ConfigValueConfigSourceWrapper) {
            return ((ConfigValueConfigSourceWrapper) cvs).configSource;
        }
        return null;
    }

    private static ConfigValueConfigSource wrap(ConfigValueConfigSource source) {
        // The constructor of SmallRyeConfigSources expects a list of ConfigValueConfigSource,
        // not the wrapper – we can pass the source directly because the constructor does
        // not perform additional wrapping.
        return source;
    }
}
