package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractMappingConfigSourceInterceptor_iterateNames_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    /**
     * Helper method to collect all elements from an {@link Iterator} into a {@link Set}.
     */
    private static Set<String> iteratorToSet(Iterator<String> iterator) {
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);
        return result;
    }

    private static Stream<Arguments> nonNullMappingProvider() {
        return Stream.of(Arguments.of(List.of("alpha", "beta"), (Function<String, String>) String::toUpperCase, Set.of("alpha", "beta", "ALPHA", "BETA")), Arguments.of(List.of("x", "y", "z"), (Function<String, String>) name -> name + "_mapped", Set.of("x", "y", "z", "x_mapped", "y_mapped", "z_mapped")));
    }

    private static Stream<Arguments> nullMappingProvider() {
        return Stream.of(Arguments.of(List.of("one", "two"), (Function<String, String>) name -> null, Set.of("one", "two")), Arguments.of(Collections.emptyList(), (Function<String, String>) name -> name + "_mapped", Collections.emptySet()));
    }

    @Test
    void iterateNames_addsMappedNamesWhenMappingReturnsNonNull() {
        // given
        Function<String, String> mapping = name -> "a".equals(name) ? "mappedA" : null;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("a", "b").iterator());
        // when
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        Set<String> result = iteratorToSet(resultIterator);
        // then
        assertEquals(3, result.size(), "Result set should contain original and mapped names");
        assertTrue(result.containsAll(Set.of("a", "b", "mappedA")), "Result set should contain original names and the mapped name");
    }

    @Test
    void iterateNames_ignoresNullMappingResult() {
        // given: mapping that always returns null
        Function<String, String> mapping = name -> null;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("x", "y").iterator());
        // when
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        Set<String> result = iteratorToSet(resultIterator);
        // then
        assertEquals(2, result.size(), "Only original names should be present");
        assertTrue(result.containsAll(Set.of("x", "y")));
    }

    @Test
    void iterateNames_usesIdentityMappingWhenConstructorArgumentIsNull() {
        // given: null mapping => identity function
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor((Function<String, String>) null) {

            @Override
            protected Function<String, String> getMapping() {
                // The protected method simply returns the internal mapping; we delegate to super's field via the constructor.
                return Function.identity();
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("p", "q").iterator());
        // when
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        Set<String> result = iteratorToSet(resultIterator);
        // then
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Set.of("p", "q")));
    }

    @Test
    void iterateNames_usesMapConstructor() {
        // given: map based constructor
        Map<String, String> map = new HashMap<>();
        map.put("key1", "mappedKey1");
        // maps to itself
        map.put("key2", "key2");
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(map) {

            @Override
            protected Function<String, String> getMapping() {
                // The mapping logic is already encapsulated by the super constructor.
                return super.getMapping();
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("key1", "key2", "key3").iterator());
        // when
        Iterator<String> resultIterator = interceptor.iterateNames(context);
        Set<String> result = iteratorToSet(resultIterator);
        // then
        // Expected: original keys + mappedKey1 (key2 maps to itself, so no duplicate)
        assertEquals(4, result.size());
        assertTrue(result.containsAll(Set.of("key1", "key2", "key3", "mappedKey1")));
    }

    @ParameterizedTest(name = "non‑null mapping case #{index}")
    @MethodSource("nonNullMappingProvider")
    void iterateNames_nonNullMappingAddsBothOriginalAndMapped(List<String> sourceNames, Function<String, String> mapping, Set<String> expected) {
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(sourceNames.iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "null mapping case #{index}")
    @MethodSource("nullMappingProvider")
    void iterateNames_nullMappingReturnsOnlyOriginals(List<String> sourceNames, Function<String, String> mapping, Set<String> expected) {
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(sourceNames.iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(expected, result);
    }

    @Test
    void iterateNames_mixedNullAndNonNullMapping() {
        // given
        Function<String, String> mapping = name -> "b".equals(name) ? null : name + "_m";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("a", "b", "c").iterator());
        // when
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        // then
        assertEquals(Set.of("a", "b", "c", "a_m", "c_m"), result);
    }

    @Test
    void iterateNames_duplicateOriginalAndMappedNamesYieldSingleEntry() {
        Function<String, String> mapping = name -> "dup";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("dup", "dup").iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(Set.of("dup"), result);
    }

    @Test
    void iterateNames_duplicateMappedNamesAcrossDifferentOriginals() {
        Function<String, String> mapping = name -> "common";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("first", "second", "third").iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(Set.of("first", "second", "third", "common"), result);
    }

    @Test
    void iterateNames_identityMappingAddsNoNewNames() {
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("one", "two").iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(Set.of("one", "two"), result);
    }

    @Test
    void iterateNames_mappingReturnsEmptyStringIsAdded() {
        Function<String, String> mapping = name -> "";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("alpha", "beta").iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(Set.of("alpha", "beta", ""), result);
    }

    @Test
    void iterateNames_mappingThrowsExceptionPropagates() {
        Function<String, String> mapping = name -> {
            throw new IllegalArgumentException("boom");
        };
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("x").iterator());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void iterateNames_nullContextThrowsNPE() {
        Function<String, String> mapping = String::toUpperCase;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null));
    }

    @Test
    void iterateNames_nullMappingFieldThrowsNPEWhenApplied() throws Exception {
        // Construct with a non‑null mapping, then replace the private field with null via reflection.
        Function<String, String> dummy = name -> "dummy";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(dummy) {

            @Override
            protected Function<String, String> getMapping() {
                // Return whatever is stored in the private field (which we will nullify).
                return super.getMapping();
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        // Use reflection to set the private final field to null.
        var field = AbstractMappingConfigSourceInterceptor.class.getDeclaredField("mapping");
        field.setAccessible(true);
        field.set(interceptor, null);
        when(context.iterateNames()).thenReturn(Arrays.asList("a").iterator());
        assertThrows(NullPointerException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
    }

    @Test
    void iterateNames_duplicateOriginalsWithDistinctMappings() {
        Function<String, String> mapping = name -> name + "_mapped";
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(Arrays.asList("dup", "dup").iterator());
        Set<String> result = iteratorToSet(interceptor.iterateNames(context));
        assertEquals(Set.of("dup", "dup_mapped"), result);
    }

    @Test
    void iterateNames_contextReturnsNullIteratorThrowsNPE() {
        Function<String, String> mapping = String::toUpperCase;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        when(context.iterateNames()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
    }

    @Test
    void iterateNames_iteratorHasNextThrowsPropagates() {
        Function<String, String> mapping = String::toUpperCase;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        @SuppressWarnings("unchecked")
        Iterator<String> badIterator = mock(Iterator.class);
        when(badIterator.hasNext()).thenThrow(new IllegalStateException("bad hasNext"));
        when(context.iterateNames()).thenReturn(badIterator);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
        assertEquals("bad hasNext", ex.getMessage());
    }

    @Test
    void iterateNames_iteratorNextThrowsPropagates() {
        Function<String, String> mapping = String::toUpperCase;
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        @SuppressWarnings("unchecked")
        Iterator<String> badIterator = mock(Iterator.class);
        when(badIterator.hasNext()).thenReturn(true);
        when(badIterator.next()).thenThrow(new NoSuchElementException("bad next"));
        when(context.iterateNames()).thenReturn(badIterator);
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
        assertEquals("bad next", ex.getMessage());
    }

    @Test
    void iterateNames_iteratorReturnsNullElementMappingThrowsNPE() {
        Function<String, String> mapping = name -> {
            if (name == null) {
                throw new NullPointerException("name is null");
            }
            return name.toUpperCase();
        };
        AbstractMappingConfigSourceInterceptor interceptor = new AbstractMappingConfigSourceInterceptor(mapping) {

            @Override
            protected Function<String, String> getMapping() {
                return mapping;
            }

            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                return null;
            }
        };
        @SuppressWarnings("unchecked")
        Iterator<String> iterator = mock(Iterator.class);
        when(iterator.hasNext()).thenReturn(true, true, false);
        when(iterator.next()).thenReturn(null, "valid");
        when(context.iterateNames()).thenReturn(iterator);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> iteratorToSet(interceptor.iterateNames(context)));
        assertEquals("name is null", ex.getMessage());
    }
}
