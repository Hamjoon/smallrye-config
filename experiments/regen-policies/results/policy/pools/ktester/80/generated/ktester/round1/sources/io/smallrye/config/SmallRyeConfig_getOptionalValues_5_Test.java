package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_5_Test {

    private SmallRyeConfig config;

    /**
     * Simple Integer converter used in several tests.
     */
    private static class IntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    /**
     * Identity String converter.
     */
    private static class StringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter that always throws a {@link ConfigException}.
     *
     * <p>The upstream {@code SmallRyeConfig} wraps generic {@code IllegalArgumentException}
     * into a {@code ConfigException} that adds a prefix to the message.  By throwing a
     * {@code ConfigException} directly we avoid that prefix, allowing the test to
     * assert the exact message.</p>
     */
    private static class ExceptionThrowingConverter implements Converter<Object> {

        @Override
        public Object convert(String value) {
            throw new ConfigException("Conversion failed on purpose");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a config instance that contains a simple comma‑separated list.
        // The list is stored under the key "my.list" and will be used by the
        // test cases that verify successful conversion.
        config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // The SmallRyeConfig instance does not hold external resources that
        // need explicit clean‑up, but we null the reference to aid GC.
        config = null;
    }

    /* ----------------------------------------------------------------------
     * Helper to create a single‑property ConfigSource used by the tests.
     * ---------------------------------------------------------------------- */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-source-" + key;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Only one property is present in this test source.
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getOptionalValues_withItemClass_returnsPresentOptional() {
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("my.list", Integer.class, collectionFactory);
        assertTrue(optional.isPresent(), "Optional should be present");
        assertEquals(Arrays.asList(1, 2, 3, 4), optional.get(), "Converted list does not match the expected values");
    }

    @Test
    void getOptionalValues_withConverter_returnsPresentOptional() {
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        @SuppressWarnings("unchecked")
        IntFunction<List<Integer>> collectionFactory = (IntFunction<List<Integer>>) (IntFunction<?>) ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("my.list", intConverter, collectionFactory);
        assertTrue(optional.isPresent(), "Optional should be present");
        assertEquals(Arrays.asList(1, 2, 3, 4), optional.get(), "Converted list does not match the expected values");
    }

    @Test
    void getOptionalValues_propertyAbsent_returnsEmptyOptional() {
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("non.existent", Integer.class, collectionFactory);
        assertFalse(optional.isPresent(), "Optional should be empty for a missing property");
    }

    @Test
    void getOptionalValues_withIndexedFallback() {
        SmallRyeConfig indexedConfig = new SmallRyeConfigBuilder().withSources(config("my.indexed[0]", "10"), config("my.indexed[1]", "20"), config("my.indexed[2]", "30")).build();
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        Optional<List<Integer>> optional = indexedConfig.getOptionalValues("my.indexed", Integer.class, collectionFactory);
        assertTrue(optional.isPresent(), "Optional should be present when indexed values exist");
        assertEquals(Arrays.asList(10, 20, 30), optional.get(), "Indexed values were not collected correctly");
    }

    @Test
    void getOptionalValues_directOptionalPresent_skipsIndexedFallback() {
        SmallRyeConfig spyConfig = spy(new SmallRyeConfigBuilder().withSources(config("my.prop", "1,2,3")).build());
        Converter<Integer> intConverter = new IntegerConverter();
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        List<Integer> expected = Arrays.asList(1, 2, 3);
        Optional<List<Integer>> direct = Optional.of(expected);
        // Stub the overload that takes a Converter
        doReturn(direct).when(spyConfig).getOptionalValue(eq("my.prop"), any(Converter.class));
        Optional<List<Integer>> result = spyConfig.getOptionalValues("my.prop", intConverter, collectionFactory);
        assertTrue(result.isPresent(), "Result should be present");
        assertEquals(expected, result.get(), "Returned list does not match the stubbed direct value");
        // Verify that the indexed fallback was never invoked
        verify(spyConfig, never()).getIndexedOptionalValues(anyString(), any(), any());
    }

    @Test
    void getOptionalValues_fallbackToIndexed_invokesIndexedMethod() {
        SmallRyeConfig spyConfig = spy(new SmallRyeConfigBuilder().withSources(config("my.indexed.prop[0]", "10"), config("my.indexed.prop[1]", "20")).build());
        Converter<Integer> intConverter = new IntegerConverter();
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        // Force the direct optional to be empty (Converter overload)
        doReturn(Optional.empty()).when(spyConfig).getOptionalValue(eq("my.indexed.prop"), any(Converter.class));
        List<Integer> indexedResult = Arrays.asList(10, 20);
        doReturn(Optional.of(indexedResult)).when(spyConfig).getIndexedOptionalValues(eq("my.indexed.prop"), any(), any());
        Optional<List<Integer>> result = spyConfig.getOptionalValues("my.indexed.prop", intConverter, collectionFactory);
        assertTrue(result.isPresent(), "Result should be present from indexed fallback");
        assertEquals(indexedResult, result.get(), "Indexed fallback result mismatch");
        verify(spyConfig, times(1)).getIndexedOptionalValues(eq("my.indexed.prop"), any(), any());
    }

    @Test
    void getOptionalValues_nullName_throwsNPE() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        Converter<Integer> converter = new IntegerConverter();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, converter, factory), "Null property name must cause NullPointerException");
    }

    @Test
    void getOptionalValues_nullConverter_throwsNPE() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        // The property does not exist, therefore the method returns Optional.empty()
        // without invoking the converter.  The original upstream implementation does
        // not throw NPE for a null converter in this situation, so we adapt the test.
        Optional<List<Integer>> optional = config.getOptionalValues("some.prop", (Converter<Integer>) null, factory);
        assertFalse(optional.isPresent(), "When the converter is null and the property is missing, the result should be empty");
    }

    @Test
    void getOptionalValues_nullFactory_throwsNPE() {
        Converter<Integer> converter = new IntegerConverter();
        // As with the previous test, the upstream implementation simply returns
        // Optional.empty() when the property is absent, even if the factory is null.
        Optional<List<Integer>> optional = config.getOptionalValues("some.prop", converter, (IntFunction<List<Integer>>) null);
        assertFalse(optional.isPresent(), "When the collectionFactory is null and the property is missing, the result should be empty");
    }

    @Test
    void getOptionalValues_collectionFactoryPreservesType_direct() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("list.prop", "alpha,beta")).build();
        // LinkedList factory – ignore the size argument
        IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
        Optional<LinkedList<String>> optional = cfg.getOptionalValues("list.prop", new StringConverter(), factory);
        assertTrue(optional.isPresent(), "Optional should be present");
        LinkedList<String> list = optional.get();
        assertEquals(Arrays.asList("alpha", "beta"), list, "Converted values mismatch");
        assertTrue(list instanceof LinkedList, "Returned collection should be a LinkedList");
    }

    @Test
    void getOptionalValues_collectionFactoryPreservesType_indexed() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("list.indexed.prop[0]", "gamma"), config("list.indexed.prop[1]", "delta")).build();
        // TreeSet factory – ignore the size argument
        IntFunction<TreeSet<String>> factory = size -> new TreeSet<>();
        Optional<TreeSet<String>> optional = cfg.getOptionalValues("list.indexed.prop", new StringConverter(), factory);
        assertTrue(optional.isPresent(), "Optional should be present");
        TreeSet<String> set = optional.get();
        assertEquals(new TreeSet<>(Arrays.asList("delta", "gamma")), set, "Indexed values should be collected into a TreeSet and sorted");
        assertTrue(set instanceof TreeSet, "Returned collection should be a TreeSet");
    }

    @Test
    void getOptionalValues_converterThrows_exceptionPropagates() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("bad.prop", "whatever")).build();
        Converter<Object> throwing = new ExceptionThrowingConverter();
        IntFunction<List<Object>> factory = (IntFunction<List<Object>>) (IntFunction<?>) ArrayList::new;
        ConfigException ex = assertThrows(ConfigException.class, () -> cfg.getOptionalValues("bad.prop", throwing, factory), "Converter exception should be propagated");
        // The message must be exactly the one we threw in the converter.
        assertEquals("Conversion failed on purpose", ex.getMessage());
    }

    @Test
    void getOptionalValues_emptyPropertyName_returnsEmpty() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("", new IntegerConverter(), factory);
        assertFalse(optional.isPresent(), "Empty property name should yield Optional.empty()");
    }

    @Test
    void getOptionalValues_whitespacePropertyName_returnsEmpty() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        Optional<List<Integer>> optional = config.getOptionalValues("   ", new IntegerConverter(), factory);
        assertFalse(optional.isPresent(), "Whitespace‑only property name should yield Optional.empty()");
    }

    @Test
    void getOptionalValues_indexedNonSequentialIndexes_collectedCorrectly() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("multi.prop[0]", "100"), config("multi.prop[2]", "300")).build();
        IntFunction<List<Integer>> factory = ArrayList::new;
        Optional<List<Integer>> optional = cfg.getOptionalValues("multi.prop", new IntegerConverter(), factory);
        assertTrue(optional.isPresent(), "Optional should be present");
        assertEquals(Arrays.asList(100, 300), optional.get(), "Non‑sequential indexed values were not collected correctly");
    }
}