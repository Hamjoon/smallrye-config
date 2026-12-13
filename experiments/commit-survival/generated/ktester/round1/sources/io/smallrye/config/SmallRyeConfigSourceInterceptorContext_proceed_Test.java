package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Iterator;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_proceed_Test {

    // Mocks for the collaborators
    @Mock
    ConfigSourceInterceptor interceptorMock;

    @Mock
    ConfigSourceInterceptorContext nextContextMock;

    @Mock
    SmallRyeConfig configMock;

    // Instance under test
    SmallRyeConfigSourceInterceptorContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked collaborators
        context = new SmallRyeConfigSourceInterceptorContext(interceptorMock, nextContextMock, configMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        reset(interceptorMock, nextContextMock, configMock);
    }

    // Example of a method source – currently not used but kept for extensibility.
    static Stream<Arguments> emptyNameProvider() {
        return Stream.of(Arguments.of(""));
    }

    @Test
    void proceed_ShouldDelegateToInterceptorAndReturnItsResult() {
        // given
        String propertyName = "my.property";
        ConfigValue expectedValue = mock(ConfigValue.class);
        when(interceptorMock.getValue(nextContextMock, propertyName)).thenReturn(expectedValue);
        // when
        ConfigValue actualValue = context.proceed(propertyName);
        // then
        assertSame(expectedValue, actualValue, "proceed should return the value supplied by the interceptor");
        verify(interceptorMock, times(1)).getValue(nextContextMock, propertyName);
        verifyNoMoreInteractions(interceptorMock);
        // No interaction with the 'next' context is expected in this path
        verifyNoInteractions(nextContextMock);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WhenInterceptorReturnsNull_ShouldPropagateNull() {
        // given
        String missing = "missing.property";
        when(interceptorMock.getValue(nextContextMock, missing)).thenReturn(null);
        // when
        ConfigValue result = context.proceed(missing);
        // then
        assertNull(result, "proceed must return null when interceptor returns null");
        verify(interceptorMock).getValue(nextContextMock, missing);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WhenInterceptorThrowsRuntimeException_ShouldPropagateIt() {
        // given
        String name = "error.property";
        RuntimeException ex = new RuntimeException("interceptor failure");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(ex);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> context.proceed(name), "RuntimeException should bubble up unchanged");
        assertSame(ex, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_ShouldForwardExactNameToInterceptor() {
        String name = "forwarded.property";
        ConfigValue cv = mock(ConfigValue.class);
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(cv);
        ConfigValue result = context.proceed(name);
        assertSame(cv, result);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_WithNullName_ShouldForwardNullToInterceptor() {
        ConfigValue cv = mock(ConfigValue.class);
        when(interceptorMock.getValue(nextContextMock, null)).thenReturn(cv);
        ConfigValue result = context.proceed(null);
        assertSame(cv, result);
        verify(interceptorMock).getValue(nextContextMock, null);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_ShouldReturnConfigValueWithNullValueField_Unchanged() {
        String name = "property.with.null.value";
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getName()).thenReturn(name);
        when(cv.getValue()).thenReturn(null);
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(cv);
        ConfigValue result = context.proceed(name);
        assertSame(cv, result);
        assertEquals(name, result.getName());
        assertNull(result.getValue());
    }

    @Test
    void proceed_ShouldReturnConfigValueWithMismatchedName_Unchanged() {
        String requested = "requested.name";
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getName()).thenReturn("different.name");
        when(cv.getValue()).thenReturn("someValue");
        when(interceptorMock.getValue(nextContextMock, requested)).thenReturn(cv);
        ConfigValue result = context.proceed(requested);
        assertSame(cv, result);
        assertEquals("different.name", result.getName(), "The returned ConfigValue may have a different name – proceed must not modify it");
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WithNullNextContext_ShouldStillDelegateToInterceptor() {
        // Build a context where the 'next' field is null
        SmallRyeConfigSourceInterceptorContext leafContext = new SmallRyeConfigSourceInterceptorContext(interceptorMock, null, configMock);
        String name = "end.chain.property";
        ConfigValue cv = mock(ConfigValue.class);
        when(interceptorMock.getValue(null, name)).thenReturn(cv);
        ConfigValue result = leafContext.proceed(name);
        assertSame(cv, result);
        verify(interceptorMock).getValue(null, name);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_MultipleCallsWithSameName_ShouldReturnConsistentValues() {
        String name = "repeated.property";
        ConfigValue first = mock(ConfigValue.class);
        ConfigValue second = mock(ConfigValue.class);
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(// first call
        first).thenReturn(// second call
        second);
        ConfigValue r1 = context.proceed(name);
        ConfigValue r2 = context.proceed(name);
        assertSame(first, r1);
        assertSame(second, r2);
        verify(interceptorMock, times(2)).getValue(nextContextMock, name);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WithNullInterceptor_ShouldThrowNullPointerException() {
        SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(null, nextContextMock, configMock);
        assertThrows(NullPointerException.class, () -> ctx.proceed("any.property"), "Calling proceed with a null interceptor should NPE");
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WithEmptyName_ShouldPropagateIllegalArgumentException() {
        String empty = "";
        IllegalArgumentException iae = new IllegalArgumentException("empty name");
        when(interceptorMock.getValue(nextContextMock, empty)).thenThrow(iae);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> context.proceed(empty));
        assertSame(iae, thrown);
        verify(interceptorMock).getValue(nextContextMock, empty);
    }

    // -------------------------------------------------------------------------
//     @Test
//     void proceed_WhenInterceptorThrowsConfigException_ShouldPropagateIt() {
//         String name = "config.exception.property";
//         ConfigException ce = new ConfigException("config error");
//         when(interceptorMock.getValue(nextContextMock, name)).thenThrow(ce);
//         ConfigException thrown = assertThrows(ConfigException.class, () -> context.proceed(name));
//         assertSame(ce, thrown);
//         verify(interceptorMock).getValue(nextContextMock, name);
//     }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WhenInterceptorThrowsIllegalStateException_ShouldPropagateIt() {
        String name = "illegal.state.property";
        IllegalStateException ise = new IllegalStateException("illegal state");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(ise);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> context.proceed(name));
        assertSame(ise, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    // -------------------------------------------------------------------------
    @Test
    void proceed_WhenInterceptorThrowsNullPointerException_ShouldPropagateIt() {
        String name = "null.pointer.property";
        NullPointerException npe = new NullPointerException("internal NPE");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(npe);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> context.proceed(name));
        assertSame(npe, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }
}