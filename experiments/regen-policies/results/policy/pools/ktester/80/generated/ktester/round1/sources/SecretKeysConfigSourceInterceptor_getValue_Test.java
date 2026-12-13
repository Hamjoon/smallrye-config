package io.smallrye.config;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_getValue_Test {

    private static final String SECRET_NAME = "my.secret";

    private static final String NON_SECRET_NAME = "regular.property";

    private SecretKeysConfigSourceInterceptor interceptor;

    private Set<String> secretSet;

    @Mock
    ConfigSourceInterceptorContext ctxMock;

    @Mock
    ConfigValue returnedValueMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the set of secret keys that the interceptor should protect.
        secretSet = new HashSet<>();
        secretSet.add(SECRET_NAME);
        interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
    }

    private static Stream<Arguments> nullNameProvider() {
        return Stream.of(// unlocked
        Arguments.of(false), // locked
        Arguments.of(true));
    }

    @Test
    void getValue_whenLockedAndNameIsSecret_shouldThrowNotAllowedException() {
        try (MockedStatic<SecretKeys> secretKeysMock = Mockito.mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            // The interceptor should throw the exception produced by ConfigMessages.msg.notAllowed(...)
            // We assert that a SecurityException (or a subclass) is thrown.
            SecurityException thrown = assertThrows(SecurityException.class, () -> interceptor.getValue(ctxMock, SECRET_NAME));
            // The actual message contains a message code (e.g. SRCFG00024) followed by a description.
            // Instead of checking the exact string (which may vary with localisation or formatting),
            // we verify that the message contains the expected description.
            assertTrue(thrown.getMessage().contains("Not allowed to access secret key"), "Exception message should indicate that access to a secret key is not allowed");
            // Context.proceed must never be called in this branch.
            verifyNoInteractions(ctxMock);
        }
    }
}
