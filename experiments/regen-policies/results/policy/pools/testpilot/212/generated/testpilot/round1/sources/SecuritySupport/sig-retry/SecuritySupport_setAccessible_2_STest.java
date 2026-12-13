package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecuritySupport#setAccessible(AccessibleObject, boolean)}.
 */
public class SecuritySupport_setAccessible_2_STest {

    @Test
    public void testSetAccessibleNormalCase() {
        // -----------------------------------------------------------------
        // Normal case – the AccessibleObject should receive the call to
        // setAccessible with the supplied flag.
        // -----------------------------------------------------------------
        AccessibleObject normal = Mockito.mock(AccessibleObject.class);
        SecuritySupport.setAccessible(normal, true);
        Mockito.verify(normal).setAccessible(true);
    }

    @Test
    public void testSetAccessibleWhenExceptionIsThrown() {
        // -----------------------------------------------------------------
        // Exceptional case – when setAccessible throws a SecurityException,
        // the current implementation propagates the exception. The test
        // therefore asserts that the exception is indeed thrown.
        // -----------------------------------------------------------------
        AccessibleObject failing = Mockito.mock(AccessibleObject.class);
        Mockito.doThrow(new SecurityException("access denied"))
               .when(failing).setAccessible(false);

        // Verify that the exception is propagated.
        SecurityException thrown = assertThrows(
                SecurityException.class,
                () -> SecuritySupport.setAccessible(failing, false)
        );
        assertEquals("access denied", thrown.getMessage());

        // Verify that the call was attempted.
        Mockito.verify(failing).setAccessible(false);
    }
}
