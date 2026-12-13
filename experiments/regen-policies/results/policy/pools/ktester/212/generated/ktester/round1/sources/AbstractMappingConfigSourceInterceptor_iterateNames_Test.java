package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractMappingConfigSourceInterceptor_iterateNames_Test {

    /**
     * Mocked context that will supply the underlying iterator of names.
     */
    @Mock
    ConfigSourceInterceptorContext context;

    /**
     * A simple concrete implementation of the abstract class for testing purposes.
     * Only {@code getValue} is required to satisfy the abstract contract; it is not used in the
     * {@code iterateNames} tests, so it simply throws {@link UnsupportedOperationException}.
     */
    static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {

        private final Function<String, String> mapping;

        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
            this.mapping = mapping;
        }

        @Override
        protected Function<String, String> getMapping() {
            return mapping;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // This method is not exercised by the iterateNames tests.
            throw new UnsupportedOperationException("getValue not needed for these tests");
        }
    }

    /**
     * Data holder for a single test case.
     */
    private static class TestCase {

        final List<String> sourceNames;

        final Function<String, String> mapping;

        final List<String> expectedIteration;

        // optional, can be null
        final List<Boolean> expectedHasNext;

        final String description;

        TestCase(List<String> sourceNames, Function<String, String> mapping, List<String> expectedIteration, List<Boolean> expectedHasNext, String description) {
            this.sourceNames = sourceNames;
            this.mapping = mapping;
            this.expectedIteration = expectedIteration;
            this.expectedHasNext = expectedHasNext;
            this.description = description;
        }
    }

    /**
     * Helper to create an interceptor with the given mapping function.
     */
    private AbstractMappingConfigSourceInterceptor createInterceptor(Function<String, String> mapping) {
        return new TestInterceptor(mapping);
    }

    /**
     * Supplies test cases for the parameterised test.
     */
    private static Stream<Arguments> provideBasicCases() {
        return Stream.of(// Identity mapping (no name changes)
        Arguments.of(new TestCase(List.of("alpha", "beta"), Function.identity(), List.of("alpha", "beta"), List.of(true, true, false), "Mapping returns the same string, so `mappedName` is never set.")), // Mapping changes name (single element)
        Arguments.of(new TestCase(List.of("x"), s -> "mapped-" + s, List.of("x", "mapped-x"), List.of(true, true, false), "Mapping produces a different string, causing `mappedName` to be stored.")), // Mapping returns same name (single element)
        Arguments.of(new TestCase(List.of("y"), Function.identity(), List.of("y"), List.of(true, false), "Mapping does not change the name, iterator finishes after the first element.")), // Mixed mapping (multiple elements)
        Arguments.of(new TestCase(List.of("p", "q", "r"), s -> "q".equals(s) ? "q-mapped" : s, List.of("p", "q", "q-mapped", "r"), List.of(true, true, true, true, true, false), "Second element is mapped, others are unchanged.")), // Multiple consecutive mappings (interleaved original and mapped names)
        Arguments.of(new TestCase(List.of("e", "f", "g"), s -> {
            if ("e".equals(s))
                return "e-mapped";
            if ("f".equals(s))
                return "f-mapped";
            return s;
        }, List.of("e", "e-mapped", "f", "f-mapped", "g"), List.of(true, true, true, true, true, true, false), "Both first and second elements are mapped.")));
    }

    @Test
    void iterateNames_identityMapping_returnsOriginalNamesOnly() {
        // GIVEN
        List<String> original = List.of("alpha", "beta", "gamma");
        when(context.iterateNames()).thenReturn(original.iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        // WHEN
        Iterator<String> result = interceptor.iterateNames(context);
        // THEN
        List<String> collected = new ArrayList<>();
        result.forEachRemaining(collected::add);
        assertEquals(original, collected, "With identity mapping the iterator should expose exactly the original names");
    }

    @Test
    void iterateNames_mappingChanges_returnsOriginalThenMappedNames() {
        // GIVEN
        // Mapping: prepend "mapped-" to each name, but keep the original name unchanged.
        Function<String, String> mapping = name -> "mapped-" + name;
        List<String> original = List.of("one", "two");
        when(context.iterateNames()).thenReturn(original.iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        // WHEN
        Iterator<String> result = interceptor.iterateNames(context);
        // THEN
        // Expected order: original "one", mapped "mapped-one", original "two", mapped "mapped-two"
        List<String> expected = List.of("one", "mapped-one", "two", "mapped-two");
        List<String> actual = new ArrayList<>();
        result.forEachRemaining(actual::add);
        assertEquals(expected, actual, "Iterator should return each original name followed by its mapped counterpart");
    }

    @Test
    void iterateNames_partialMappingOnlyChangesWhenDifferent() {
        // GIVEN
        // Mapping that only changes the name "special" -> "special-mapped"
        Function<String, String> mapping = name -> "special".equals(name) ? "special-mapped" : name;
        List<String> original = List.of("normal", "special", "another");
        when(context.iterateNames()).thenReturn(original.iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        // WHEN
        Iterator<String> result = interceptor.iterateNames(context);
        // THEN
        // Expected: "normal" (unchanged), "special", "special-mapped", "another"
        List<String> expected = List.of("normal", "special", "special-mapped", "another");
        List<String> actual = new ArrayList<>();
        result.forEachRemaining(actual::add);
        assertEquals(expected, actual, "Only names that are transformed by the mapping should produce an extra entry");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("provideBasicCases")
    void iterateNames_parameterised_basicScenarios(TestCase tc) {
        // GIVEN
        when(context.iterateNames()).thenReturn(tc.sourceNames.iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(tc.mapping);
        // WHEN
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN – verify iteration order
        List<String> actual = new ArrayList<>();
        it.forEachRemaining(actual::add);
        assertEquals(tc.expectedIteration, actual, tc.description);
        // THEN – optional hasNext sequence verification
        if (tc.expectedHasNext != null) {
            // recreate iterator to check hasNext sequence step‑by‑step
            Iterator<String> seqIt = interceptor.iterateNames(context);
            List<Boolean> observed = new ArrayList<>();
            while (true) {
                observed.add(seqIt.hasNext());
                if (!seqIt.hasNext())
                    break;
                seqIt.next();
            }
            assertEquals(tc.expectedHasNext, observed, "hasNext() sequence mismatch: " + tc.description);
        }
    }

    @Test
    void iterateNames_hasNextTrueWhenOnlyMappedNameRemains() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("z").iterator());
        Function<String, String> mapping = s -> "z2";
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        Iterator<String> it = interceptor.iterateNames(context);
        // first element present
        assertTrue(it.hasNext(), "hasNext() should be true before first next()");
        assertEquals("z", it.next());
        // underlying iterator exhausted but mappedName is pending
        assertTrue(it.hasNext(), "hasNext() must stay true while a mapped name is pending");
        assertEquals("z2", it.next());
        // now completely exhausted
        assertFalse(it.hasNext(), "hasNext() must be false after the mapped name has been consumed");
    }

    @Test
    void iterateNames_emptyUnderlyingIterator() {
        // GIVEN
        when(context.iterateNames()).thenReturn(Collections.emptyIterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(s -> "unused");
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN
        assertFalse(it.hasNext(), "hasNext() should be false for an empty underlying iterator");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    @Test
    void iterateNames_mappingReturnsNullProducesNoExtraElement() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("a").iterator());
        // returns null
        Function<String, String> mapping = s -> null;
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN – only the original element is emitted
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterateNames_mappingThrowsException_propagates() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("b").iterator());
        Function<String, String> mapping = s -> {
            throw new IllegalStateException("boom");
        };
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        Iterator<String> it = interceptor.iterateNames(context);
        // hasNext() is true because underlying iterator has an element
        assertTrue(it.hasNext());
        // THEN – next() propagates the exception
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::next, "Exception from mapping function must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void iterateNames_repeatedHasNextCallsWhileMappedNamePending() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("c").iterator());
        Function<String, String> mapping = s -> "c-mapped";
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(mapping);
        Iterator<String> it = interceptor.iterateNames(context);
        // first element
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        // underlying iterator exhausted, mappedName pending – call hasNext() several times
        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        // consume the mapped name
        assertEquals("c-mapped", it.next());
        // now exhausted
        assertFalse(it.hasNext());
    }

    @Test
    void iterateNames_nextAfterExhaustedThrowsNoSuchElementException() {
        // GIVEN
        when(context.iterateNames()).thenReturn(Collections.emptyIterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    @Test
    void iterateNames_removeUnsupportedOperationThrows() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("d").iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN – remove() is not overridden, default implementation throws
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() should throw UnsupportedOperationException");
    }

    @Test
    void iterateNames_nullContextParameter_throwsNullPointerException() {
        // GIVEN
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null), "Passing a null ConfigSourceInterceptorContext must cause NPE");
    }

    @Test
    void iterateNames_nullMappingFunction_throwsNullPointerExceptionOnNext() {
        // GIVEN
        when(context.iterateNames()).thenReturn(List.of("x").iterator());
        // mapping is null
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(null);
        Iterator<String> it = interceptor.iterateNames(context);
        // hasNext() is true because underlying iterator has an element
        assertTrue(it.hasNext());
        // THEN – next() attempts to call mapping.apply and throws NPE
        assertThrows(NullPointerException.class, it::next, "Null mapping function must cause NPE when next() is invoked");
    }

    @Test
    void iterateNames_underlyingIteratorYieldsNullElement_throwsNullPointerException() {
        // GIVEN
        List<String> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        listWithNull.add("y");
        when(context.iterateNames()).thenReturn(listWithNull.iterator());
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN – first call to next() triggers name.equals(mappedName) where name is null
        assertTrue(it.hasNext());
        assertThrows(NullPointerException.class, it::next, "When underlying iterator returns null, iterator.next() must throw NPE");
    }

    @Test
    void iterateNames_underlyingIteratorHasNextThrowsException_propagates() {
        // GIVEN
        Iterator<String> faultyIterator = new Iterator<>() {

            @Override
            public boolean hasNext() {
                throw new IllegalStateException("hasNext failed");
            }

            @Override
            public String next() {
                return "unused";
            }
        };
        when(context.iterateNames()).thenReturn(faultyIterator);
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        Iterator<String> it = interceptor.iterateNames(context);
        // THEN – hasNext() propagates the exception
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::hasNext, "Exception from underlying iterator.hasNext() must be propagated");
        assertEquals("hasNext failed", ex.getMessage());
    }

    @Test
    void iterateNames_underlyingIteratorNextThrowsException_propagates() {
        // GIVEN
        Iterator<String> faultyIterator = new Iterator<>() {

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public String next() {
                throw new IllegalStateException("next failed");
            }
        };
        when(context.iterateNames()).thenReturn(faultyIterator);
        AbstractMappingConfigSourceInterceptor interceptor = createInterceptor(Function.identity());
        Iterator<String> it = interceptor.iterateNames(context);
        // hasNext() reports true
        assertTrue(it.hasNext());
        // THEN – next() propagates the exception
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::next, "Exception from underlying iterator.next() must be propagated");
        assertEquals("next failed", ex.getMessage());
    }
}
