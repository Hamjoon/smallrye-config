package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Iterator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSourceInterceptorContext_proceed_Test {

    @Mock
    ConfigSourceInterceptor interceptorMock;

    @Mock
    ConfigSourceInterceptorContext nextContextMock;

    @Mock
    SmallRyeConfig configMock;

    // The object under test
    SmallRyeConfigSourceInterceptorContext contextUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked collaborators
        contextUnderTest = new SmallRyeConfigSourceInterceptorContext(interceptorMock, nextContextMock, configMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks between tests to avoid interaction leakage
        clearInvocations(interceptorMock, nextContextMock, configMock);
    }

    @Test
    void proceed_ShouldDelegateToInterceptorAndReturnItsConfigValue() {
        // GIVEN
        final String name = "my.property";
        ConfigValue expectedValue = ConfigValue.builder().withName(name).withValue("someValue").withConfigSourceName("source").withConfigSourceOrdinal(100).build();
        // Mock interceptor behaviour
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(expectedValue);
        // WHEN
        ConfigValue actual = contextUnderTest.proceed(name);
        // THEN
        assertSame(expectedValue, actual, "The ConfigValue returned by proceed must be the one supplied by the interceptor");
        verify(interceptorMock, times(1)).getValue(nextContextMock, name);
        verifyNoMoreInteractions(interceptorMock);
        // The 'next' context is not interacted with directly by this method,
        // but we verify that it was passed correctly to the interceptor.
        verifyNoInteractions(nextContextMock);
    }

    @Test
    void proceed_ShouldPropagateExceptionFromInterceptor() {
        // GIVEN
        final String name = "failing.property";
        RuntimeException failure = new RuntimeException("interceptor failure");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(failure);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextUnderTest.proceed(name), "Exception thrown by the interceptor must be propagated");
        assertSame(failure, thrown, "The same exception instance should be propagated");
        verify(interceptorMock, times(1)).getValue(nextContextMock, name);
    }

    // Additional sanity test to ensure that a null name is passed through unchanged.
    @Test
    void proceed_WithNullName_ShouldDelegateAndReturnResult() {
        // GIVEN
        final String name = null;
        ConfigValue expected = ConfigValue.builder().withName(null).withValue(null).withConfigSourceName("nullSource").withConfigSourceOrdinal(0).build();
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(expected);
        // WHEN
        ConfigValue actual = contextUnderTest.proceed(name);
        // THEN
        assertSame(expected, actual);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_WithNullName_ShouldPropagateNullPointerExceptionFromInterceptor() {
        // GIVEN
        final String name = null;
        NullPointerException npe = new NullPointerException("name is null");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(npe);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> contextUnderTest.proceed(name), "A NullPointerException thrown by the interceptor must be propagated");
        assertSame(npe, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_WithEmptyName_ShouldReturnValueProvidedByInterceptor() {
        // GIVEN
        final String name = "";
        ConfigValue expected = ConfigValue.builder().withName(name).withValue("emptyValue").withConfigSourceName("emptySource").withConfigSourceOrdinal(0).build();
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(expected);
        // WHEN
        ConfigValue actual = contextUnderTest.proceed(name);
        // THEN
        assertSame(expected, actual);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_WhenInterceptorReturnsNull_ShouldReturnNull() {
        // GIVEN
        final String name = "app.timeout";
        when(interceptorMock.getValue(nextContextMock, name)).thenReturn(null);
        // WHEN
        ConfigValue actual = contextUnderTest.proceed(name);
        // THEN
        assertNull(actual, "Proceed should return null when the interceptor returns null");
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_ShouldPassExactNextContextToInterceptor() {
        // GIVEN
        final String name = "complex.key";
        ConfigValue expected = ConfigValue.builder().withName(name).withValue("complexValue").build();
        ArgumentCaptor<ConfigSourceInterceptorContext> captor = ArgumentCaptor.forClass(ConfigSourceInterceptorContext.class);
        when(interceptorMock.getValue(captor.capture(), eq(name))).thenReturn(expected);
        // WHEN
        ConfigValue actual = contextUnderTest.proceed(name);
        // THEN
        assertSame(expected, actual);
        assertSame(nextContextMock, captor.getValue(), "The 'next' context passed to the interceptor must be the same instance stored in the context");
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_ShouldPropagateRuntimeExceptionFromInterceptor() {
        // GIVEN
        final String name = "feature.enabled";
        RuntimeException failure = new RuntimeException("interceptor failure");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(failure);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextUnderTest.proceed(name), "Exception thrown by the interceptor must be propagated");
        assertSame(failure, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

    @Test
    void proceed_NullInterceptor_ShouldThrowNullPointerException() {
        // Construct a context with a null interceptor (next and config are non‑null)
        SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(null, nextContextMock, configMock);
        assertThrows(NullPointerException.class, () -> ctx.proceed("some.key"), "Calling proceed with a null interceptor should result in NPE");
    }

    @Test
    void proceed_NullNextContext_ShouldPropagateIllegalStateExceptionFromInterceptor() {
        // Mock an interceptor that validates the supplied next context
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        IllegalStateException ise = new IllegalStateException("next context is null");
        when(interceptor.getValue(isNull(), anyString())).thenThrow(ise);
        SmallRyeConfigSourceInterceptorContext ctx = new SmallRyeConfigSourceInterceptorContext(interceptor, null, configMock);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ctx.proceed("another.key"));
        assertSame(ise, thrown);
    }

    @Test
    void proceed_WhitespaceName_ShouldPropagateIllegalArgumentException() {
        // GIVEN
        final String name = "   ";
        IllegalArgumentException iae = new IllegalArgumentException("name cannot be blank");
        when(interceptorMock.getValue(nextContextMock, name)).thenThrow(iae);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> contextUnderTest.proceed(name));
        assertSame(iae, thrown);
        verify(interceptorMock).getValue(nextContextMock, name);
    }

//     @Test
//     void proceed_InterceptorThrowsConfigException_ShouldPropagateIt() {
//         // GIVEN
//         final String name = "valid.key";
//         ConfigException configEx = new ConfigException("configuration error");
//         when(interceptorMock.getValue(nextContextMock, name)).thenThrow(configEx);
//         // WHEN / THEN
//         ConfigException thrown = assertThrows(ConfigException.class, () -> contextUnderTest.proceed(name));
//         assertSame(configEx, thrown);
//         verify(interceptorMock).getValue(nextContextMock, name);
//     }
}