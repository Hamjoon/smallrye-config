package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
// added import
// import org.eclipse.microprofile.config.spi.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedOptionalValues_Test {

    private SmallRyeConfig config;

    /**
     * Simple {@link ConfigSource} backed by a {@link Map}.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final String name;

        SimpleMapConfigSource(Map<String, String> map, String name) {
            this.map = Collections.unmodifiableMap(new HashMap<>(map));
            this.name = name;
        }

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
            return name;
        }

        @Override
        public int getOrdinal() {
            // default ordinal for a map‑based source
            return 100;
        }

        // New method required by ConfigSource in newer MP Config versions
        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh config instance for each test – the concrete sources are added per‑test
        config = null;
        // each test creates its own config instance
        config = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up; GC will collect the config instance
        config = null;
    }

    private static Converter<String> identityStringConverter() {
        return value -> value;
    }

    private static Converter<Integer> stringToIntConverter() {
        return Integer::valueOf;
    }

    private static Converter<Integer> stringToIntConverterThatThrows() {
        return value -> {
            throw new NumberFormatException("forced");
        };
    }

    /**
     * Creates a {@link ConfigSource} from an even number of arguments interpreted as
     * key/value pairs.
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments – must be key/value pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        // Use the simple map‑backed ConfigSource defined above.
        return new SimpleMapConfigSource(map, "test");
    }

    /**
     * When there are no indexed properties for the supplied name the method must return {@link Optional#empty()}.
     */
    @Test
    void shouldReturnEmptyWhenNoIndexedProperties() {
        // No properties starting with "my.prop."
        config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> listFactory = ArrayList::new;
        Optional<List<String>> result = config.getIndexedOptionalValues("my.prop", stringConverter, listFactory);
        assertFalse(result.isPresent(), "Expected empty Optional when no indexed properties are present");
    }

    /**
     * When indexed properties are present the method must return an {@link Optional} containing a collection
     * with the converted values, preserving the order of the indexes.
     */
    @Test
    void shouldReturnValuesWhenAllIndexedPropertiesPresent() {
        config = new SmallRyeConfigBuilder().withSources(config("my.list.1", "one", "my.list.2", "two", "my.list.3", "three")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> listFactory = ArrayList::new;
        Optional<List<String>> result = config.getIndexedOptionalValues("my.list", stringConverter, listFactory);
        assertTrue(result.isPresent(), "Expected present Optional when indexed properties exist");
        List<String> values = result.get();
        assertEquals(List.of("one", "two", "three"), values, "The collection should contain the values of the indexed properties in order");
    }

    /**
     * If some indexed properties are missing, only the existing ones should be returned.
     */
    @Test
    void shouldSkipMissingIndexedProperties() {
        config = new SmallRyeConfigBuilder().withSources(// deliberately omit index 2
        config("my.items.1", "alpha", "my.items.3", "gamma")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> listFactory = ArrayList::new;
        Optional<List<String>> result = config.getIndexedOptionalValues("my.items", stringConverter, listFactory);
        assertTrue(result.isPresent(), "Expected present Optional when at least one indexed property exists");
        List<String> values = result.get();
        // The underlying implementation returns the list of *existing* indexed properties,
        // therefore we expect only the two present values, in the order of their indexes.
        assertEquals(List.of("alpha", "gamma"), values, "Missing indexed entries must be ignored and the remaining values returned");
    }

    @Test
    void collectionFactoryReceivesCorrectSize() {
        // four indexed entries: host.0 … host.3
        config = new SmallRyeConfigBuilder().withSources(config("hosts.0", "a", "hosts.1", "b", "hosts.2", "c", "hosts.3", "d")).build();
        AtomicInteger recordedSize = new AtomicInteger(-1);
        IntFunction<List<String>> factory = size -> {
            recordedSize.set(size);
            return new ArrayList<>(size);
        };
        Optional<List<String>> result = config.getIndexedOptionalValues("hosts", identityStringConverter(), factory);
        assertTrue(result.isPresent(), "Result must be present when indexed properties exist");
        assertEquals(4, recordedSize.get(), "Factory must be called with the exact number of indexed properties");
        assertEquals(List.of("a", "b", "c", "d"), result.get(), "Values must be collected in the order of the indexes");
    }

    @Test
    void nullCollectionFactoryThrowsNPE() {
        config = new SmallRyeConfigBuilder().withSources(config("services.0", "svc")).build();
        Converter<String> conv = identityStringConverter();
        IntFunction<List<String>> nullFactory = null;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("services", conv, nullFactory), "Passing a null collectionFactory must result in NPE");
    }

    @Test
    void nullNameThrowsNPE() {
        config = new SmallRyeConfigBuilder().withSources(config("any.0", "v")).build();
        Converter<String> conv = identityStringConverter();
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues(null, conv, factory), "Null property name must cause NPE");
    }

    @Test
    void nullConverterThrowsNPE() {
        config = new SmallRyeConfigBuilder().withSources(config("my.prop.0", "v")).build();
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("my.prop", null, factory), "Null converter must cause NPE");
    }

    @Test
    void collectionFactoryReturnsNullThrowsNPE() {
        config = new SmallRyeConfigBuilder().withSources(config("servers.0", "one")).build();
        IntFunction<List<String>> nullReturningFactory = size -> null;
        Converter<String> conv = identityStringConverter();
        // The method will try to call collection.isEmpty() → NPE
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("servers", conv, nullReturningFactory), "A factory that returns null must cause NPE");
    }

    @Test
    void collectionFactoryThrowsExceptionIsPropagated() {
        config = new SmallRyeConfigBuilder().withSources(config("servers.0", "one")).build();
        IntFunction<List<String>> explodingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        Converter<String> conv = identityStringConverter();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getIndexedOptionalValues("servers", conv, explodingFactory));
        assertEquals("factory failure", ex.getMessage(), "Exception thrown by the factory must be propagated unchanged");
    }

    @Test
    void converterThrowsExceptionIsPropagated() {
        config = new SmallRyeConfigBuilder().withSources(config("numbers.0", "10")).build();
        Converter<Integer> badConverter = stringToIntConverterThatThrows();
        IntFunction<List<Integer>> factory = ArrayList::new;
        assertThrows(NumberFormatException.class, () -> config.getIndexedOptionalValues("numbers", badConverter, factory), "Exception from the converter must propagate");
    }

    @Test
    void getOptionalValueThrowsConfigExceptionIsPropagated() {
        // Build a normal config and then spy it to inject the exception
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(config("faulty.0", "v")).build();
        SmallRyeConfig spy = Mockito.spy(realConfig);
        // Force getOptionalValue(String, Converter) to throw ConfigException for the indexed property
        Mockito.doThrow(new ConfigException("forced")).when(spy).getOptionalValue(Mockito.eq("faulty.0"), Mockito.<Converter<Object>>any());
        Converter<String> conv = identityStringConverter();
        IntFunction<List<String>> factory = ArrayList::new;
        ConfigException ex = assertThrows(ConfigException.class, () -> spy.getIndexedOptionalValues("faulty", conv, factory));
        assertEquals("forced", ex.getMessage(), "ConfigException thrown inside the loop must be propagated");
    }

    @Test
    void allIndexedValuesMissingReturnsEmptyOptional() {
        // Spy the config to control getIndexedProperties and getOptionalValue
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("features.0", "a", "features.1", "b")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        // Return a non‑empty list of indexed property names
        List<String> indexed = List.of("features.0", "features.1");
        Mockito.doReturn(indexed).when(spy).getIndexedProperties("features");
        // For each indexed property, return Optional.empty()
        Mockito.doReturn(Optional.empty()).when(spy).getOptionalValue(Mockito.anyString(), Mockito.<Converter<Object>>any());
        Converter<String> conv = identityStringConverter();
        IntFunction<List<String>> factory = ArrayList::new;
        Optional<List<String>> result = spy.getIndexedOptionalValues("features", conv, factory);
        assertFalse(result.isPresent(), "When every indexed property resolves to empty, the result must be Optional.empty()");
    }

    @Test
    void allIndexedValuesPresentIntegerConversion() {
        config = new SmallRyeConfigBuilder().withSources(config("servers.0", "10", "servers.1", "20", "servers.2", "30")).build();
        Converter<Integer> intConv = stringToIntConverter();
        IntFunction<List<Integer>> listFactory = ArrayList::new;
        Optional<List<Integer>> result = config.getIndexedOptionalValues("servers", intConv, listFactory);
        assertTrue(result.isPresent(), "Result must be present when all indexed properties exist");
        assertEquals(List.of(10, 20, 30), result.get(), "Converted integer values must be returned in order");
    }

    @Test
    void someIndexedValuesMissingSetCollection() {
        config = new SmallRyeConfigBuilder().withSources(// missing index 1
        config("databases.0", "db1", "databases.2", "db3")).build();
        Converter<String> conv = identityStringConverter();
        IntFunction<Set<String>> setFactory = size -> new HashSet<>(size);
        Optional<Set<String>> result = config.getIndexedOptionalValues("databases", conv, setFactory);
        assertTrue(result.isPresent(), "Result must be present when at least one indexed property exists");
        // Order is not guaranteed for a Set
        Set<String> expected = Set.of("db1", "db3");
        assertEquals(expected, result.get(), "Only the present values should be collected");
    }
}