package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.isNull;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigProviderResolver_getConfig_Test {

    private SmallRyeConfigProviderResolver resolver;

    private MockedStatic<SecuritySupport> securitySupportMock;

    @BeforeEach
    void setupBeforeEach() {
        // Spy the resolver so we can stub the overloaded getConfig(ClassLoader) method
        resolver = spy(new SmallRyeConfigProviderResolver());
        // Mock the static SecuritySupport#getContextClassLoader method
        securitySupportMock = mockStatic(SecuritySupport.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock
        if (securitySupportMock != null) {
            securitySupportMock.close();
        }
    }

    @Test
    void getConfig_shouldDelegateToClassLoaderVersion() {
        // given
        ClassLoader dummyClassLoader = mock(ClassLoader.class);
        Config dummyConfig = mock(Config.class);
        // Mock the static call to return our dummy class loader
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(dummyClassLoader);
        // Stub the overloaded getConfig(ClassLoader) to return the dummy Config
        doReturn(dummyConfig).when(resolver).getConfig(dummyClassLoader);
        // when
        Config result = resolver.getConfig();
        // then
        assertSame(dummyConfig, result, "The Config returned by getConfig() should be the one from the ClassLoader overload");
        // Verify interactions
        verify(resolver, times(1)).getConfig(dummyClassLoader);
        securitySupportMock.verify(SecuritySupport::getContextClassLoader, times(1));
    }

    @Test
    void getConfig_shouldForwardNullClassLoader() {
        // given
        Config dummyConfig = mock(Config.class);
        // SecuritySupport returns null
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(null);
        // Stub overloaded method for a null argument
        doReturn(dummyConfig).when(resolver).getConfig(isNull());
        // when
        Config result = resolver.getConfig();
        // then
        assertSame(dummyConfig, result, "When the context ClassLoader is null, getConfig() must forward null to the overload");
        verify(resolver, times(1)).getConfig(isNull());
        securitySupportMock.verify(SecuritySupport::getContextClassLoader, times(1));
    }

    @Test
    void getConfig_shouldReturnNullWhenOverloadReturnsNull() {
        // given
        ClassLoader dummyClassLoader = mock(ClassLoader.class);
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(dummyClassLoader);
        doReturn(null).when(resolver).getConfig(dummyClassLoader);
        // when
        Config result = resolver.getConfig();
        // then
        assertNull(result, "If the overloaded method returns null, the no‑arg method must also return null");
        verify(resolver, times(1)).getConfig(dummyClassLoader);
    }

    @Test
    void getConfig_shouldPropagateExceptionFromOverloadedMethod() {
        // given
        ClassLoader dummyClassLoader = mock(ClassLoader.class);
        IllegalStateException cause = new IllegalStateException("boom");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(dummyClassLoader);
        doThrow(cause).when(resolver).getConfig(dummyClassLoader);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> resolver.getConfig(), "The exception from the overloaded method must propagate unchanged");
        assertSame(cause, thrown);
        assertEquals("boom", thrown.getMessage());
        verify(resolver, times(1)).getConfig(dummyClassLoader);
    }

    @Test
    void getConfig_shouldPassSystemClassLoaderUnmodified() {
        // given
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        Config dummyConfig = mock(Config.class);
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenReturn(systemCl);
        doReturn(dummyConfig).when(resolver).getConfig(systemCl);
        // when
        Config result = resolver.getConfig();
        // then
        assertSame(dummyConfig, result, "When the context ClassLoader is the system loader, it must be forwarded unchanged");
        verify(resolver, times(1)).getConfig(systemCl);
    }

    @Test
    void getConfig_shouldPropagateSecurityExceptionFromSecuritySupport() {
        // given
        SecurityException se = new SecurityException("access denied");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenThrow(se);
        // when / then
        SecurityException thrown = assertThrows(SecurityException.class, () -> resolver.getConfig(), "SecurityException from SecuritySupport must propagate");
        assertSame(se, thrown);
        assertEquals("access denied", thrown.getMessage());
    }

    @Test
    void getConfig_shouldPropagateUncheckedExceptionFromSecuritySupport() {
        // given
        IllegalArgumentException iae = new IllegalArgumentException("invalid loader");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenThrow(iae);
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> resolver.getConfig(), "Unchecked exception from SecuritySupport must propagate");
        assertSame(iae, thrown);
        assertEquals("invalid loader", thrown.getMessage());
    }

    @Test
    void getConfig_shouldPropagateErrorFromSecuritySupport() {
        // given
        AssertionError error = new AssertionError("assertion failed");
        securitySupportMock.when(SecuritySupport::getContextClassLoader).thenThrow(error);
        // when / then
        AssertionError thrown = assertThrows(AssertionError.class, () -> resolver.getConfig(), "Error from SecuritySupport must propagate unchanged");
        assertSame(error, thrown);
        assertEquals("assertion failed", thrown.getMessage());
    }
}