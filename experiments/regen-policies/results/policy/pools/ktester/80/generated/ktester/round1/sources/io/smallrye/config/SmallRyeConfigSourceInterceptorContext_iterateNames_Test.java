import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_iterateNames_Test {

    @Mock
//     ConfigSourceInterceptor interceptor;

    @Mock
//     ConfigSourceInterceptorContext next;

    @Mock
//     SmallRyeConfig config;

    /**
     * Iterator that yields two values and then throws on the third {@code next()} call.
     */
    private static class NextThrowingIterator implements Iterator<String> {

        private final List<String> data = List.of("one", "two");

        private int index = 0;

        @Override
        public boolean hasNext() {
            return index < data.size();
        }

        @Override
        public String next() {
            if (index < data.size()) {
                return data.get(index++);
            }
            throw new RuntimeException("third call to next()");
        }
    }

    /**
     * Iterator whose {@code hasNext()} throws after reporting {@code true} once.
     */
    private static class HasNextThrowingIterator implements Iterator<String> {

        private boolean firstCall = true;

        @Override
        public boolean hasNext() {
            if (firstCall) {
                firstCall = false;
                return true;
            }
            throw new RuntimeException("hasNext() failure");
        }

        @Override
        public String next() {
            return "only";
        }
    }

    /**
     * Iterator that supports {@code remove()} but throws {@link UnsupportedOperationException}.
     */
    private static class RemoveUnsupportedIterator implements Iterator<String> {

        private final Iterator<String> delegate = List.of("a").iterator();

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public String next() {
            return delegate.next();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove not supported");
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Normal and edge‑case iterator results")
    class IteratorResultTests {

//         @Test
//         @DisplayName("Interceptor returns a populated iterator")
//         void interceptorReturnsPopulatedIterator() {
//             // GIVEN
//             List<String> names = List.of("alpha", "beta", "gamma");
//             Iterator<String> iterator = names.iterator();
//             when(interceptor.iterateNames(next)).thenReturn(iterator);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             // WHEN
//             Iterator<String> result = ctx.iterateNames();
//             // THEN
//             assertNotNull(result, "Resulting iterator must not be null");
//             assertIterableEquals(names, () -> result, "Iterator must contain the exact elements in the same order");
//             verify(interceptor).iterateNames(next);
//         }

//         @Test
//         @DisplayName("Interceptor returns an empty iterator")
//         void interceptorReturnsEmptyIterator() {
//             // GIVEN
//             Iterator<String> empty = Collections.emptyIterator();
//             when(interceptor.iterateNames(next)).thenReturn(empty);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             // WHEN
//             Iterator<String> result = ctx.iterateNames();
//             // THEN
//             assertNotNull(result, "Resulting iterator must not be null");
//             assertFalse(result.hasNext(), "Empty iterator should report hasNext() == false");
//             verify(interceptor).iterateNames(next);
//         }

//         @Test
//         @DisplayName("Interceptor returns null – expect NullPointerException")
//         void interceptorReturnsNullIterator() {
//             // GIVEN
//             when(interceptor.iterateNames(next)).thenReturn(null);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, ctx::iterateNames, "Calling iterateNames() when interceptor returns null should throw NPE");
//             verify(interceptor).iterateNames(next);
//         }

//         @Test
//         @DisplayName("Interceptor throws a runtime exception – it propagates")
//         void interceptorThrowsRuntimeException() {
//             // GIVEN
//             RuntimeException cause = new IllegalStateException("boom");
//             when(interceptor.iterateNames(next)).thenThrow(cause);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             // WHEN / THEN
//             RuntimeException thrown = assertThrows(RuntimeException.class, ctx::iterateNames, "RuntimeException from interceptor must propagate");
//             assertSame(cause, thrown, "Propagated exception should be the original one");
//             verify(interceptor).iterateNames(next);
//         }

//         @Test
//         @DisplayName("Interceptor throws an Error – it propagates unchanged")
//         void interceptorThrowsError() {
//             // GIVEN
//             AssertionError error = new AssertionError("assertion failed");
//             when(interceptor.iterateNames(next)).thenThrow(error);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             // WHEN / THEN
//             AssertionError thrown = assertThrows(AssertionError.class, ctx::iterateNames, "Error from interceptor must propagate");
//             assertSame(error, thrown, "Propagated Error should be the original one");
//             verify(interceptor).iterateNames(next);
//         }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Exception propagation from the returned iterator")
    class IteratorExceptionTests {

        /**
         * Iterator that yields two values and then throws on the third {@code next()} call.
         */
        private static class NextThrowingIterator implements Iterator<String> {

            private final List<String> data = List.of("one", "two");

            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < data.size();
            }

            @Override
            public String next() {
                if (index < data.size()) {
                    return data.get(index++);
                }
                throw new RuntimeException("third call to next()");
            }
        }

        /**
         * Iterator whose {@code hasNext()} throws after reporting {@code true} once.
         */
        private static class HasNextThrowingIterator implements Iterator<String> {

            private boolean firstCall = true;

            @Override
            public boolean hasNext() {
                if (firstCall) {
                    firstCall = false;
                    return true;
                }
                throw new RuntimeException("hasNext() failure");
            }

            @Override
            public String next() {
                return "only";
            }
        }

        /**
         * Iterator that supports {@code remove()} but throws {@link UnsupportedOperationException}.
         */
        private static class RemoveUnsupportedIterator implements Iterator<String> {

            private final Iterator<String> delegate = List.of("a").iterator();

            @Override
            public boolean hasNext() {
                return delegate.hasNext();
            }

            @Override
            public String next() {
                return delegate.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException("remove not supported");
            }
        }

//         @Test
//         @DisplayName("Iterator.next() throws RuntimeException after two elements")
//         void iteratorNextThrowsRuntimeException() {
//             // GIVEN
//             Iterator<String> custom = new NextThrowingIterator();
//             when(interceptor.iterateNames(next)).thenReturn(custom);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             Iterator<String> result = ctx.iterateNames();
//             // WHEN / THEN
//             assertEquals("one", result.next());
//             assertEquals("two", result.next());
//             RuntimeException ex = assertThrows(RuntimeException.class, result::next, "Third call to next() should propagate RuntimeException");
//             assertEquals("third call to next()", ex.getMessage());
//         }

//         @Test
//         @DisplayName("Iterator.hasNext() throws RuntimeException after first true")
//         void iteratorHasNextThrowsRuntimeException() {
//             // GIVEN
//             Iterator<String> custom = new HasNextThrowingIterator();
//             when(interceptor.iterateNames(next)).thenReturn(custom);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             Iterator<String> result = ctx.iterateNames();
//             // WHEN / THEN
//             assertTrue(result.hasNext(), "First hasNext() should be true");
//             assertEquals("only", result.next());
//             RuntimeException ex = assertThrows(RuntimeException.class, result::hasNext, "Second hasNext() should propagate RuntimeException");
//             assertEquals("hasNext() failure", ex.getMessage());
//         }

//         @Test
//         @DisplayName("Iterator.remove() throws UnsupportedOperationException")
//         void iteratorRemoveThrowsUnsupportedOperationException() {
//             // GIVEN
//             Iterator<String> custom = new RemoveUnsupportedIterator();
//             when(interceptor.iterateNames(next)).thenReturn(custom);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             Iterator<String> result = ctx.iterateNames();
//             // WHEN / THEN
//             assertTrue(result.hasNext());
//             assertEquals("a", result.next());
//             UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, result::remove, "remove() should propagate UnsupportedOperationException");
//             assertEquals("remove not supported", ex.getMessage());
//         }

//         @Test
//         @DisplayName("Iterator.next() throws NoSuchElementException after exhaustion")
//         void iteratorNextThrowsNoSuchElementException() {
//             // GIVEN
//             Iterator<String> limited = List.of("x", "y").iterator();
//             when(interceptor.iterateNames(next)).thenReturn(limited);
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//             Iterator<String> result = ctx.iterateNames();
//             // Consume the two elements
//             assertEquals("x", result.next());
//             assertEquals("y", result.next());
//             // Third call should throw NoSuchElementException
//             assertThrows(NoSuchElementException.class, result::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
//         }
    }

    /**
     * Iterator that yields two values and then throws on the third {@code next()} call.
     */
//     private static class NextThrowingIterator implements Iterator<String> {

        private final List<String> data = List.of("one", "two");

        private int index = 0;

        @Override
        public boolean hasNext() {
            return index < data.size();
        }

        @Override
        public String next() {
            if (index < data.size()) {
                return data.get(index++);
            }
            throw new RuntimeException("third call to next()");
        }
    }

    /**
     * Iterator whose {@code hasNext()} throws after reporting {@code true} once.
     */
//     private static class HasNextThrowingIterator implements Iterator<String> {

        private boolean firstCall = true;

        @Override
        public boolean hasNext() {
            if (firstCall) {
                firstCall = false;
                return true;
            }
            throw new RuntimeException("hasNext() failure");
        }

        @Override
        public String next() {
            return "only";
        }
    }

    /**
     * Iterator that supports {@code remove()} but throws {@link UnsupportedOperationException}.
     */
//     private static class RemoveUnsupportedIterator implements Iterator<String> {

        private final Iterator<String> delegate = List.of("a").iterator();

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public String next() {
            return delegate.next();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove not supported");
        }
    }

    /**
     * Iterator that yields two values and then throws on the third {@code next()} call.
     */
//     private static class NextThrowingIterator implements Iterator<String> {

        private final List<String> data = List.of("one", "two");

        private int index = 0;

        @Override
        public boolean hasNext() {
            return index < data.size();
        }

        @Override
        public String next() {
            if (index < data.size()) {
                return data.get(index++);
            }
            throw new RuntimeException("third call to next()");
        }
    }

    /**
     * Iterator whose {@code hasNext()} throws after reporting {@code true} once.
     */
//     private static class HasNextThrowingIterator implements Iterator<String> {

        private boolean firstCall = true;

        @Override
        public boolean hasNext() {
            if (firstCall) {
                firstCall = false;
                return true;
            }
            throw new RuntimeException("hasNext() failure");
        }

        @Override
        public String next() {
            return "only";
        }
    }

    /**
     * Iterator that supports {@code remove()} but throws {@link UnsupportedOperationException}.
     */
//     private static class RemoveUnsupportedIterator implements Iterator<String> {

        private final Iterator<String> delegate = List.of("a").iterator();

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public String next() {
            return delegate.next();
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove not supported");
        }
    }

    /* --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Constructor validation and null handling")
    class ConstructorValidationTests {

//         @Test
//         @DisplayName("Null interceptor – iterateNames() throws NullPointerException")
//         void nullInterceptorThrowsOnIterateNames() {
//             // GIVEN a context with a null interceptor
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(null, next, config);
//             // WHEN / THEN
//             assertThrows(NullPointerException.class, ctx::iterateNames, "Calling iterateNames() with a null interceptor should throw NPE");
//         }

//         @Test
//         @DisplayName("Null next context – interceptor receives null and throws NPE")
//         void nullNextContextThrowsOnIterateNames() {
//             // GIVEN
//             when(interceptor.iterateNames(null)).thenThrow(new NullPointerException("next is null"));
//             SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, null, config);
//             // WHEN / THEN
//             NullPointerException ex = assertThrows(NullPointerException.class, ctx::iterateNames, "Calling iterateNames() with a null next context should result in NPE");
//             assertEquals("next is null", ex.getMessage());
//             verify(interceptor).iterateNames(null);
//         }
    }

    /**
     * Iterator that supports remove() but throws UnsupportedOperationException.
     */
//     @Test
//     void iterateNames_delegatesToInterceptor() {
//         // GIVEN
//         Iterator<String> expectedIterator = List.of("first", "second").iterator();
//         when(interceptor.iterateNames(next)).thenReturn(expectedIterator);
//         SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//         // WHEN
//         Iterator<String> actualIterator = ctx.iterateNames();
//         // THEN
//         assertSame(expectedIterator, actualIterator, "iterateNames should return the iterator supplied by the interceptor");
//         verify(interceptor, times(1)).iterateNames(next);
//         verifyNoMoreInteractions(interceptor, next, config);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("iterateNames() forwards the exact `next` instance once")
//     void verifyArgumentForwarding() {
//         // GIVEN
//         Iterator<String> dummy = List.of("z").iterator();
//         when(interceptor.iterateNames(next)).thenReturn(dummy);
//         SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
//         // WHEN
//         ctx.iterateNames();
//         // THEN
//         verify(interceptor, times(1)).iterateNames(next);
//         verifyNoMoreInteractions(interceptor, next, config);
//     }
}