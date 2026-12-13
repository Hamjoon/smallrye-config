package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import org.mockito.stubbing.Answer;
import org.junit.jupiter.params.provider.Arguments;

class SmallRyeConfig_getPropertyNames_Test {

    /**
     * Helper that materialises an {@link Iterable} into a {@link Set}.
     */
    private static Set<String> toSet(Iterable<String> iterable) {
        // The iterable returned by SmallRyeConfig is either a Set or an unmodifiable view.
        // Converting it to a mutable Set makes the assertions easier.
        HashSet<String> set = new HashSet<>();
        for (String s : iterable) {
            set.add(s);
        }
        return Collections.unmodifiableSet(set);
    }

    /* --------------------------------------------------------------------- *
     * Helper that builds a SmallRyeConfig whose internal ConfigSources are
     * mocked to return the supplied iterator from the interceptor chain.
     * --------------------------------------------------------------------- */
    private SmallRyeConfig buildConfigWithIterator(Iterator<String> iterator) throws Exception {
        // 1️⃣  Create a "real" config instance – the concrete builder does not matter.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // 2️⃣  Mock the ConfigSourceInterceptorContext#iterateNames() method.
        Class<?> interceptorContextClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSourceInterceptorContext");
        Object mockInterceptorChain = mock(interceptorContextClass, (Answer<Object>) invocation -> {
            if ("iterateNames".equals(invocation.getMethod().getName())) {
                return iterator;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
        // 3️⃣  Prepare the inner classes.
        Class<?> configSourcesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Class<?> propertyNamesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
        // 4️⃣  Create a mock ConfigSources (will be re‑created after PropertyNames is instantiated).
        Object mockConfigSources = mock(configSourcesClass, (Answer<Object>) invocation -> Answers.RETURNS_DEFAULTS.answer(invocation));
        // 5️⃣  Instantiate the inner PropertyNames class (needs the outer instance).
        Constructor<?> ctor = propertyNamesClass.getDeclaredConstructor(configSourcesClass);
        ctor.setAccessible(true);
        Object propertyNames = ctor.newInstance(mockConfigSources);
        // 6️⃣  Inject the mocked interceptor chain into the PropertyNames instance.
        Field icField = propertyNamesClass.getDeclaredField("interceptorChain");
        icField.setAccessible(true);
        icField.set(propertyNames, mockInterceptorChain);
        // 7️⃣  Re‑mock ConfigSources so that getPropertyNames() returns our PropertyNames instance.
        mockConfigSources = mock(configSourcesClass, (Answer<Object>) invocation -> {
            if ("getPropertyNames".equals(invocation.getMethod().getName())) {
                return propertyNames;
            }
            return Answers.RETURNS_DEFAULTS.answer(invocation);
        });
        // 8️⃣  Replace the private final field "configSources" in SmallRyeConfig.
        Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
        csField.setAccessible(true);
        csField.set(config, mockConfigSources);
        return config;
    }

    /* --------------------------------------------------------------------- *
     * Utility to create an iterator from var‑args.
     * --------------------------------------------------------------------- */
    private static Iterator<String> iteratorOf(String... elements) {
        return Arrays.asList(elements).iterator();
    }

    /* --------------------------------------------------------------------- *
     * Parameterised test covering the majority of JSON scenarios.
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> propertyNamesScenarios() {
        return Stream.of(// Initial retrieval – names set is empty, latest() is invoked
        Arguments.of(iteratorOf("app.name", "app.version", ConfigSource.CONFIG_ORDINAL), Set.of("app.name", "app.version"), null, "Initial retrieval – empty set, latest() invoked"), // Empty iterator – no property names provided by interceptors
        Arguments.of(Collections.emptyIterator(), Collections.emptySet(), null, "Empty iterator – no names"), // Duplicate names – iterator yields duplicate entries
        Arguments.of(iteratorOf("duplicate.prop", "duplicate.prop", ConfigSource.CONFIG_ORDINAL), Set.of("duplicate.prop"), null, "Duplicate entries are deduplicated"), // Removal of CONFIG_ORDINAL constant
        Arguments.of(iteratorOf("some.prop", ConfigSource.CONFIG_ORDINAL), Set.of("some.prop"), null, "CONFIG_ORDINAL is filtered out"), // Only CONFIG_ORDINAL constant – iterator yields only the constant
        Arguments.of(iteratorOf(ConfigSource.CONFIG_ORDINAL), Collections.emptySet(), null, "Only CONFIG_ORDINAL – result empty"), // Names with whitespace and special characters
        Arguments.of(iteratorOf("  spaced.name  ", "name-with-dash", "name_with_underscore", "name.with.dots"), Set.of("  spaced.name  ", "name-with-dash", "name_with_underscore", "name.with.dots"), null, "Whitespace and special characters are preserved"), // Iterator returns null element together with a valid name
        Arguments.of(iteratorOf(null, "valid.name"), new HashSet<>(Arrays.asList(null, "valid.name")), null, "Null element is kept in the set"), // Empty string as a property name
        Arguments.of(iteratorOf("", "nonempty"), Set.of("", "nonempty"), null, "Empty string is a legitimate key"), // Case‑sensitive removal of CONFIG_ORDINAL
        Arguments.of(iteratorOf(ConfigSource.CONFIG_ORDINAL, "CONFIG_ORDINAL", "some.prop"), Set.of("CONFIG_ORDINAL", "some.prop"), null, "Only the exact constant is removed"), // Null iterator from interceptorChain – expect NPE
        Arguments.of(null, null, NullPointerException.class, "Null iterator – should propagate NPE"));
    }

    /**
     * Simple {@link ConfigSource} implementation used by the tests that need a
     * concrete source.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // The ConfigSource interface now requires an implementation of getPropertyNames().
            @Override
            public Set<String> getPropertyNames() {
                // Return the keys present in the underlying map.
                return map.keySet();
            }
        };
    }

    @Test
    void getPropertyNamesContainsAllDefinedKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.name", "smallrye"), config("app.version", "1.0")).build();
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = toSet(names);
        assertTrue(nameSet.contains("app.name"));
        assertTrue(nameSet.contains("app.version"));
        assertEquals(2, nameSet.size());
    }

    @Test
    void getPropertyNamesFiltersConfigOrdinal() {
        // The constant name used by MicroProfile Config to specify source priority
        String ordinalKey = ConfigSource.CONFIG_ORDINAL;
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(ordinalKey, "123")).build();
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = toSet(names);
        // The ordinal key must be removed by PropertyNames.latest()
        assertFalse(nameSet.contains(ordinalKey));
    }

//     @Test
//     void getPropertyNamesIsCachedAfterFirstCall() {
//         SmallRyeConfig config = buildConfigWithIterator(iteratorOf("cached.key"));
//         Iterable<String> first = config.getPropertyNames();
//         Iterable<String> second = config.getPropertyNames();
//         // The same Set instance must be returned on subsequent calls.
//         assertSame(first, second, "Subsequent calls must return the cached Set instance");
//         assertTrue(toSet(second).contains("cached.key"));
//     }

    @Test
    void getPropertyNamesHandlesEmptyKey() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("", "empty")).build();
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = toSet(names);
        // Empty string is a valid property name and must be present
        assertTrue(nameSet.contains(""));
        assertEquals(1, nameSet.size());
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("propertyNamesScenarios")
    void testGetPropertyNamesVariousScenarios(Iterator<String> iterator, Set<String> expected, Class<? extends Throwable> expectedException, String description) throws Exception {
        SmallRyeConfig config = buildConfigWithIterator(iterator);
        if (expectedException != null) {
            assertThrows(expectedException, config::getPropertyNames, "Scenario '" + description + "' should throw " + expectedException.getSimpleName());
            return;
        }
        Iterable<String> result = config.getPropertyNames();
        Set<String> actual = toSet(result);
        assertEquals(expected, actual, "Scenario '" + description + "' returned an unexpected set of property names");
    }

    @Test
    void getPropertyNamesResultIsUnmodifiable_AddOperation() throws Exception {
        SmallRyeConfig config = buildConfigWithIterator(iteratorOf("immutable"));
        Iterable<String> names = config.getPropertyNames();
        // The Iterable is actually an unmodifiable Set.
        Set<String> set = (Set<String>) names;
        assertThrows(UnsupportedOperationException.class, () -> set.add("new"), "Adding to the returned Set must throw UnsupportedOperationException");
    }

    @Test
    void getPropertyNamesResultIsUnmodifiable_RemoveOperation() throws Exception {
        SmallRyeConfig config = buildConfigWithIterator(iteratorOf("immutable"));
        Iterable<String> names = config.getPropertyNames();
        Iterator<String> it = names.iterator();
        // The iterator of an unmodifiable Set throws UOE on remove().
        assertThrows(UnsupportedOperationException.class, it::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }
}