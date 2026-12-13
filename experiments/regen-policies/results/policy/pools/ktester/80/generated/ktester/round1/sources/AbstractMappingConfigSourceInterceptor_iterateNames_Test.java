package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractMappingConfigSourceInterceptor_iterateNames_Test {

    @Mock
    ConfigSourceInterceptorContext mockContext;

    /**
     * Helper concrete interceptor used only for the tests.
     */
    private static class TestInterceptor extends AbstractMappingConfigSourceInterceptor {

        TestInterceptor(Function<String, String> mapping) {
            super(mapping);
        }

        // The ConfigSourceInterceptor interface requires a getValue method – it is not used in these tests.
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            throw new UnsupportedOperationException("Not needed for iterateNames tests");
        }
    }

    @Test
    void iterateNamesAddsMappedNamesWhenMappingReturnsNonNull() {
        // GIVEN
        List<String> originalNames = Arrays.asList("alpha", "beta");
        Iterator<String> nameIterator = originalNames.iterator();
        when(mockContext.iterateNames()).thenReturn(nameIterator);
        // Mapping: prepend "mapped-" to the original name
        Function<String, String> mapping = name -> "mapped-" + name;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        Set<String> result = new HashSet<>();
        resultIterator.forEachRemaining(result::add);
        // THEN
        // Expect original names plus their mapped counterparts
        Set<String> expected = new HashSet<>();
        for (String n : originalNames) {
            expected.add(n);
            expected.add("mapped-" + n);
        }
        assertEquals(expected, result);
    }

    @Test
    void iterateNamesIgnoresNullMappingResult() {
        // GIVEN
        List<String> originalNames = Collections.singletonList("gamma");
        when(mockContext.iterateNames()).thenReturn(originalNames.iterator());
        // Mapping returns null for the supplied name
        Function<String, String> mapping = name -> null;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        Set<String> result = new HashSet<>();
        resultIterator.forEachRemaining(result::add);
        // THEN
        // Only the original name should be present
        assertEquals(Collections.singleton("gamma"), result);
    }

    @Test
    void iterateNamesDoesNotDuplicateWhenMappingReturnsSameName() {
        // GIVEN
        List<String> originalNames = Arrays.asList("delta", "epsilon");
        when(mockContext.iterateNames()).thenReturn(originalNames.iterator());
        // Identity mapping (same as Function.identity())
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        Set<String> result = new HashSet<>();
        resultIterator.forEachRemaining(result::add);
        // THEN
        // The set should contain only the distinct original names
        assertEquals(new HashSet<>(originalNames), result);
    }

    @Test
    void iterateNamesEmptyUnderlyingIteratorReturnsEmptySet() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());
        // will never be invoked
        Function<String, String> mapping = name -> "mapped-" + name;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        Set<String> result = new HashSet<>();
        resultIterator.forEachRemaining(result::add);
        // THEN
        assertTrue(result.isEmpty(), "Result set should be empty when underlying iterator is empty");
    }

    @Test
    void iterateNamesNullContextThrowsNullPointerException() {
        // GIVEN
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null), "Calling iterateNames with a null context must throw NPE");
    }

    @Test
    void iterateNamesContextReturnsNullIteratorThrowsNullPointerException() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(null);
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(mockContext), "If the context returns a null iterator, a NPE should be propagated");
    }

    @Test
    void iterateNamesIteratorReturnsNullElementPropagatesException() {
        // GIVEN
        List<String> names = Arrays.asList(null, "valid");
        when(mockContext.iterateNames()).thenReturn(names.iterator());
        // Mapping dereferences the input (calls length()), causing NPE for null element
        Function<String, String> mapping = s -> {
            // This will throw NPE when s is null
            int len = s.length();
            return "len-" + len;
        };
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(mockContext), "Mapping function should receive the null element and throw NPE");
    }

    @Test
    void iterateNamesNullMappingFunctionThrowsNullPointerException() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(Collections.singletonList("a").iterator());
        // Pass null mapping via subclass constructor
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(mockContext), "Invoking a null mapping function must throw NPE");
    }

    @Test
    void iterateNamesMappingThrowsIllegalArgumentExceptionPropagates() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(Collections.singletonList("bad").iterator());
        Function<String, String> mapping = s -> {
            if ("bad".equals(s)) {
                throw new IllegalArgumentException("bad input");
            }
            return s;
        };
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> interceptor.iterateNames(mockContext));
        assertEquals("bad input", ex.getMessage());
    }

    @Test
    void iterateNamesMappingThrowsIllegalStateExceptionPropagates() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(Collections.singletonList("trigger").iterator());
        Function<String, String> mapping = s -> {
            if ("trigger".equals(s)) {
                throw new IllegalStateException("triggered");
            }
            return s;
        };
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.iterateNames(mockContext));
        assertEquals("triggered", ex.getMessage());
    }

    @Test
    void iterateNamesIteratorThrowsRuntimeExceptionOnHasNextPropagates() {
        // GIVEN
        Iterator<String> badIterator = new Iterator<String>() {

            @Override
            public boolean hasNext() {
                throw new RuntimeException("hasNext failure");
            }

            @Override
            public String next() {
                return "unreachable";
            }
        };
        when(mockContext.iterateNames()).thenReturn(badIterator);
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.iterateNames(mockContext));
        assertEquals("hasNext failure", ex.getMessage());
    }

    @Test
    void iterateNamesDuplicatesInUnderlyingIteratorAreDeduplicated() {
        // GIVEN
        // duplicate "a"
        List<String> names = Arrays.asList("a", "b", "a");
        when(mockContext.iterateNames()).thenReturn(names.iterator());
        // no extra names
        Function<String, String> mapping = name -> null;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(mockContext).forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), result, "Result set must contain each distinct name only once");
    }

    @Test
    void iterateNamesMappingToExistingNameDoesNotCreateDuplicates() {
        // GIVEN
        List<String> names = Arrays.asList("x", "y");
        when(mockContext.iterateNames()).thenReturn(names.iterator());
        Function<String, String> mapping = s -> "y".equals(s) ? "x" : null;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(mockContext).forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("x", "y")), result, "Mapping \"y\" → \"x\" should not create a duplicate entry for \"x\"");
    }

    @Test
    void iterateNamesMixedNullAndNonNullMappingResults() {
        // GIVEN
        List<String> names = Arrays.asList("p", "q");
        when(mockContext.iterateNames()).thenReturn(names.iterator());
        Function<String, String> mapping = s -> "p".equals(s) ? null : "mapped-" + s;
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(mockContext).forEachRemaining(result::add);
        // THEN
        Set<String> expected = new HashSet<>(Arrays.asList("p", "q", "mapped-q"));
        assertEquals(expected, result);
    }

    @Test
    void iterateNamesIdentityMappingKeepsOnlyOriginalNames() {
        // GIVEN
        List<String> names = Arrays.asList("m", "n");
        when(mockContext.iterateNames()).thenReturn(names.iterator());
        Function<String, String> mapping = Function.identity();
        AbstractMappingConfigSourceInterceptor interceptor = new TestInterceptor(mapping);
        // WHEN
        Set<String> result = new HashSet<>();
        interceptor.iterateNames(mockContext).forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(names), result);
    }
}
