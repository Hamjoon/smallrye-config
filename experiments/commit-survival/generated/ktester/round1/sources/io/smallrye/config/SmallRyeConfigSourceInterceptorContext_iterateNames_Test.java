package io.smallrye.config;

import java.util.Iterator;
import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_iterateNames_Test {

    // ----- Mocks -------------------------------------------------------------
    @Mock
    ConfigSourceInterceptor interceptorMock;

    @Mock
    ConfigSourceInterceptorContext nextContextMock;

    @Mock
    SmallRyeConfig configMock;

    // ----- Object under test -------------------------------------------------
    SmallRyeConfigSourceInterceptorContext contextUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Build the instance that we are going to test.
        // The constructor is package‑private, but the test class lives in the same package,
        // so we can invoke it directly.
        contextUnderTest = new SmallRyeConfigSourceInterceptorContext(interceptorMock, nextContextMock, configMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(interceptorMock, nextContextMock, configMock);
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    void iterateNames_delegatesToInterceptor_andReturnsItsIterator() {
        // given: an iterator that the interceptor will return
        List<String> names = List.of("first", "second", "third");
        Iterator<String> expectedIterator = names.iterator();
        // configure the interceptor mock to return the prepared iterator when called
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(expectedIterator);
        // when: the method under test is invoked
        Iterator<String> actualIterator = contextUnderTest.iterateNames();
        // then: the iterator returned by the interceptor is the one we receive
        assertSame(expectedIterator, actualIterator, "iterateNames should return the iterator supplied by the interceptor");
        // and: the interceptor's iterateNames method must have been called exactly once
        verify(interceptorMock, times(1)).iterateNames(nextContextMock);
        verifyNoMoreInteractions(interceptorMock);
        // The next context should not be interacted with directly by this class
        verifyNoInteractions(nextContextMock);
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_delegatesAndPropagatesEmptyIterator() {
        Iterator<String> empty = Collections.emptyIterator();
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(empty);
        Iterator<String> result = contextUnderTest.iterateNames();
        assertSame(empty, result);
        assertFalse(result.hasNext(), "Returned iterator should be empty");
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_propagatesRuntimeExceptionFromInterceptor() {
        RuntimeException ex = new RuntimeException("interceptor failure");
        when(interceptorMock.iterateNames(nextContextMock)).thenThrow(ex);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextUnderTest.iterateNames(), "Exception from interceptor must propagate unchanged");
        assertSame(ex, thrown);
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_propagatesNullIterator() {
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(null);
        assertNull(contextUnderTest.iterateNames(), "Method should return null when interceptor returns null");
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_returnsIteratorWithNullElementsUnmodified() {
        Iterator<String> iteratorWithNull = new Iterator<>() {

            private final List<String> data = List.of(null, "delta");

            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < data.size();
            }

            @Override
            public String next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                return data.get(index++);
            }
        };
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(iteratorWithNull);
        Iterator<String> result = contextUnderTest.iterateNames();
        assertTrue(result.hasNext());
        assertNull(result.next(), "First element should be null");
        assertTrue(result.hasNext());
        assertEquals("delta", result.next(), "Second element should be 'delta'");
        assertFalse(result.hasNext());
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_iteratorNextThrowsRuntimeException() {
        Iterator<String> faultyIterator = new Iterator<>() {

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public String next() {
                throw new RuntimeException("iteration failure");
            }
        };
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(faultyIterator);
        Iterator<String> result = contextUnderTest.iterateNames();
        RuntimeException thrown = assertThrows(RuntimeException.class, result::next, "Exception from iterator.next() must propagate");
        assertEquals("iteration failure", thrown.getMessage());
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_multipleCallsReturnDistinctIterators() {
        Iterator<String> first = List.of("a").iterator();
        Iterator<String> second = List.of("b").iterator();
        // Configure the mock to return a fresh iterator each call
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(first).thenReturn(second);
        Iterator<String> result1 = contextUnderTest.iterateNames();
        Iterator<String> result2 = contextUnderTest.iterateNames();
        assertNotSame(result1, result2, "Each call should return a distinct iterator instance");
        assertEquals("a", result1.next());
        assertEquals("b", result2.next());
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_interceptorReceivesExactNextContextInstance() {
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(Collections.emptyIterator());
        contextUnderTest.iterateNames();
        // Argument captured by Mockito must be the same instance stored in the field
        verify(interceptorMock).iterateNames(eq(nextContextMock));
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_nullInterceptor_throwsNullPointerException() {
        // Build a context with a null interceptor (next and config can be mocks)
        SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(null, nextContextMock, configMock);
        assertThrows(NullPointerException.class, ctx::iterateNames, "Calling iterateNames with a null interceptor should throw NPE");
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_nullNextContext_propagatesExceptionFromInterceptor() {
        // Build a context with a null 'next' reference
        SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptorMock, null, configMock);
        // Simulate interceptor throwing NPE when called with null argument
        when(interceptorMock.iterateNames(null)).thenThrow(new NullPointerException("next is null"));
        NullPointerException thrown = assertThrows(NullPointerException.class, ctx::iterateNames, "Exception from interceptor when next is null must propagate");
        assertEquals("next is null", thrown.getMessage());
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_interceptorThrowsIllegalArgumentException() {
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        when(interceptorMock.iterateNames(nextContextMock)).thenThrow(iae);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> contextUnderTest.iterateNames(), "IllegalArgumentException from interceptor must propagate");
        assertSame(iae, thrown);
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_iteratorHasNextThrowsRuntimeException() {
        Iterator<String> faultyIterator = new Iterator<>() {

            @Override
            public boolean hasNext() {
                throw new RuntimeException("hasNext failure");
            }

            @Override
            public String next() {
                return "unused";
            }
        };
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(faultyIterator);
        Iterator<String> result = contextUnderTest.iterateNames();
        RuntimeException thrown = assertThrows(RuntimeException.class, result::hasNext, "Exception from iterator.hasNext() must propagate");
        assertEquals("hasNext failure", thrown.getMessage());
    }

    // ------------------------------------------------------------------------
    @Test
    void iterateNames_iteratorRemoveThrowsUnsupportedOperationException() {
        Iterator<String> iterator = new Iterator<>() {

            private boolean nextCalled = false;

            @Override
            public boolean hasNext() {
                return !nextCalled;
            }

            @Override
            public String next() {
                if (!hasNext())
                    throw new NoSuchElementException();
                nextCalled = true;
                return "value";
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException("remove not supported");
            }
        };
        when(interceptorMock.iterateNames(nextContextMock)).thenReturn(iterator);
        Iterator<String> result = contextUnderTest.iterateNames();
        // Advance once so that remove() can be called
        assertTrue(result.hasNext());
        assertEquals("value", result.next());
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, result::remove, "remove() exception should propagate");
        assertEquals("remove not supported", thrown.getMessage());
    }
}