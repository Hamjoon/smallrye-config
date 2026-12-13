package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.HashMap;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedOptionalValues_Test {

    /* --------------------------------------------------------------------- */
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
                return Collections.singleton(key);
            }
        };
    }

    /**
     * When indexed properties exist and each value can be converted,
     * the method must return an {@link Optional} containing a collection
     * with the converted values.
     */
    @Test
    void indexedOptionalValuesPresent() {
        // given – a configuration containing indexed properties my.prop[0] and my.prop[1]
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "10"), config("my.prop[1]", "20")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        // when
        Optional<List<Integer>> result = config.getIndexedOptionalValues("my.prop", intConverter, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        // then
        assertTrue(result.isPresent(), "Result should be present because indexed values exist");
        List<Integer> expected = List.of(10, 20);
        assertEquals(expected, result.get(), "Converted values must match the indexed properties");
    }

    /**
     * When indexed properties exist but none of them can be converted
     * (e.g. empty or non‑parseable values), the method must return {@link Optional#empty()}.
     */
    @Test
    void indexedOptionalValuesAllEmpty() {
        // given – indexed properties whose values cannot be converted to Integer
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// empty string – conversion fails
        config("my.prop[0]", ""), // non‑numeric – conversion fails
        config("my.prop[1]", "not-a-number")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        // when
        Optional<List<Integer>> result = config.getIndexedOptionalValues("my.prop", intConverter, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        // then
        assertFalse(result.isPresent(), "Result should be empty because no indexed value could be converted");
    }

    /**
     * When there are no indexed properties for the supplied name,
     * the method must immediately return {@link Optional#empty()}.
     */
    @Test
    void indexedOptionalValuesNoIndexedProperties() {
        // given – a configuration that does not contain any indexed properties for "my.prop"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "123")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        // when
        Optional<List<Integer>> result = config.getIndexedOptionalValues("my.prop", intConverter, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        // then
        assertFalse(result.isPresent(), "Result should be empty because there are no indexed properties");
    }

    /**
     * When {@code getIndexedProperties(name)} returns an empty list,
     * the method must short‑circuit and return {@link Optional#empty()}
     * without invoking the converter or the collection factory.
     */
    @Test
    void indexedPropertiesListIsEmpty() {
        // Spy a config instance so we can stub getIndexedProperties
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig config = Mockito.spy(real);
        // Stub the private helper to return an empty list
        Mockito.doReturn(Collections.emptyList()).when(config).getIndexedProperties("my.prop");
        // Use a converter that would throw if called (to ensure it is not used)
        Converter<String> suspiciousConverter = s -> {
            throw new AssertionError("Converter should not be invoked when there are no indexed properties");
        };
        // Collection factory – also should not be invoked
        IntFunction<List<String>> suspiciousFactory = size -> {
            throw new AssertionError("Factory should not be invoked when there are no indexed properties");
        };
        Optional<List<String>> result = config.getIndexedOptionalValues("my.prop", suspiciousConverter, suspiciousFactory);
        assertFalse(result.isPresent(), "Result must be empty when there are no indexed properties");
    }

    /**
     * All indexed properties are present and the supplied {@code Converter}
     * (String::trim) must be applied to each raw value.
     */
    @Test
    void allIndexedPropertiesPresent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("servers.host[0]", " host1 "), config("servers.host[1]", "host2"), config("servers.host[2]", "host3 ")).build();
        Converter<String> trim = String::trim;
        Optional<List<String>> result = config.getIndexedOptionalValues("servers.host", trim, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Result should be present when indexed properties exist");
        assertEquals(List.of("host1", "host2", "host3"), result.get(), "Values must be trimmed and keep the natural index order");
    }

    /**
     * Some indexed properties are missing. The method must skip the missing
     * entry and still return the present values in a {@link LinkedHashSet}
     * to preserve insertion order.
     */
    @Test
    void someIndexedPropertiesMissing() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// intentionally skip [1]
        config("db.url[0]", "jdbc:h2:mem:test"), config("db.url[2]", "jdbc:postgresql://localhost/db")).build();
        Converter<String> identity = String::valueOf;
        Optional<LinkedHashSet<String>> result = config.getIndexedOptionalValues("db.url", identity, (IntFunction<LinkedHashSet<String>>) size -> new LinkedHashSet<>(size));
        assertTrue(result.isPresent(), "Result should be present when at least one indexed value exists");
        assertEquals(new LinkedHashSet<>(List.of("jdbc:h2:mem:test", "jdbc:postgresql://localhost/db")), result.get(), "Only the present indexed values should be returned, preserving order");
    }

    /**
     * All indexed properties exist but conversion fails for each of them,
     * resulting in an empty collection and therefore {@link Optional#empty()}.
     */
    @Test
    void allIndexedPropertiesMissingAfterConversion() {
        // Spy a config and stub getOptionalValue to always return Optional.empty()
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("feature.toggle[0]", "invalid"), config("feature.toggle[1]", "notABoolean")).build();
        SmallRyeConfig config = Mockito.spy(real);
        // Force getOptionalValue(String, Converter) to return empty for any key
        Mockito.doReturn(Optional.empty()).when(config).getOptionalValue(Mockito.anyString(), Mockito.<Converter<Boolean>>any());
        // would normally succeed, but we stubbed it out
        Converter<Boolean> boolConverter = Boolean::valueOf;
        Optional<HashSet<Boolean>> result = config.getIndexedOptionalValues("feature.toggle", boolConverter, (IntFunction<HashSet<Boolean>>) size -> new HashSet<>(size));
        assertFalse(result.isPresent(), "Result must be empty when conversion yields no values");
    }

    /**
     * Verify that the {@code collectionFactory} receives the exact number of indexed keys
     * (even if some values are later filtered out).
     */
    @Test
    void collectionFactoryReceivesCorrectInitialCapacity() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list.item[0]", "1"), config("list.item[1]", "2"), config("list.item[2]", "3"), config("list.item[3]", "4")).build();
        // Spy the factory to capture the size argument
        @SuppressWarnings("unchecked")
        IntFunction<ArrayList<Integer>> factory = Mockito.mock(IntFunction.class);
        ArgumentCaptor<Integer> sizeCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.when(factory.apply(sizeCaptor.capture())).thenAnswer(invocation -> new ArrayList<>(sizeCaptor.getValue()));
        Optional<ArrayList<Integer>> result = config.getIndexedOptionalValues("list.item", Integer::parseInt, factory);
        assertTrue(result.isPresent(), "Result should be present");
        assertEquals(List.of(1, 2, 3, 4), result.get(), "All converted integers must be present");
        assertEquals(4, sizeCaptor.getValue(), "The collection factory must be invoked with the exact number of indexed properties");
    }

    /**
     * Indexed properties contain gaps and are out of order.
     * The method must process them in the order returned by {@code getIndexedProperties},
     * which is the natural order of the discovered indexes.
     */
    @Test
    void indexedPropertiesContainGapsAndOutOfOrderIndexes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// index 1 is missing
        config("gap.prop[0]", "a"), // index 3 and 4 missing
        config("gap.prop[2]", "c"), config("gap.prop[5]", "d")).build();
        Optional<List<String>> result = config.getIndexedOptionalValues("gap.prop", String::toUpperCase, (IntFunction<List<String>>) size -> new ArrayList<>(size));
        assertTrue(result.isPresent(), "Result should be present");
        assertEquals(List.of("A", "C", "D"), result.get(), "Only existing indexed values should be returned, preserving the order of discovered indexes");
    }

    /**
     * Passing a {@code null} property name must result in {@link NullPointerException}
     * before any other processing occurs.
     */
    @Test
    void nullNameParameter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> converter = String::trim;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues(null, converter, factory), "A null property name should cause NullPointerException");
    }

    /**
     * Passing a {@code null} converter must result in {@link NullPointerException}
     * when {@code getOptionalValue} is invoked.
     */
    @Test
    void nullConverterParameter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop[0]", "value")).build();
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("some.prop", null, factory), "A null converter should cause NullPointerException");
    }

    /**
     * Passing a {@code null} collection factory must result in {@link NullPointerException}
     * when the factory is applied.
     */
    @Test
    void nullCollectionFactoryParameter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop[0]", "value")).build();
        Converter<String> converter = String::trim;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("some.prop", converter, null), "A null collectionFactory should cause NullPointerException");
    }

    /**
     * If the supplied {@code collectionFactory} returns {@code null},
     * the method must throw a {@link NullPointerException} when it tries to
     * use the returned collection.
     */
    @Test
    void collectionFactoryReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list.prop[0]", "value")).build();
        Converter<String> converter = String::valueOf;
        // deliberately returns null
        IntFunction<List<String>> nullReturningFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("list.prop", converter, nullReturningFactory), "A collectionFactory that returns null should cause NullPointerException");
    }

    /**
     * If the supplied {@code collectionFactory} throws a runtime exception,
     * the method must propagate that exception unchanged.
     */
    @Test
    void collectionFactoryThrowsRuntimeException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("list.prop[0]", "value")).build();
        Converter<String> converter = String::valueOf;
        IntFunction<List<String>> explodingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.getIndexedOptionalValues("list.prop", converter, explodingFactory), "Factory exception must be propagated");
        assertEquals("factory failure", thrown.getMessage());
    }

    /**
     * If {@code getIndexedProperties(name)} returns a list that contains a {@code null}
     * element, the subsequent call to {@code getOptionalValue(null, converter)} must
     * result in a {@link NullPointerException}.
     */
    @Test
    void indexedPropertiesListContainsNullElement() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("prop.with.null[0]", "value")).build();
        SmallRyeConfig config = Mockito.spy(real);
        // Return a list that contains a null entry
        Mockito.doReturn(List.of("prop.with.null[0]", null, "prop.with.null[1]")).when(config).getIndexedProperties("prop.with.null");
        Converter<String> converter = String::trim;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("prop.with.null", converter, (IntFunction<List<String>>) size -> new ArrayList<>(size)), "A null element inside the indexed properties list should cause NullPointerException");
    }
}
