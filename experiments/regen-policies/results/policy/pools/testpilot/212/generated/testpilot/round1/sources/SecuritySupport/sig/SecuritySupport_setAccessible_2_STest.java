package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import io.smallrye.config._private.ConfigLogging;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SecuritySupport#setAccessible(AccessibleObject, boolean)}.
 */
public class SecuritySupport_setAccessible_2_STest {

    @Test
    public void testSetAccessible() {
        // -----------------------------------------------------------------
        // Normal case – the AccessibleObject should receive the call to
        // setAccessible with the supplied flag.
        // -----------------------------------------------------------------
        AccessibleObject normal = Mockito.mock(AccessibleObject.class);
        SecuritySupport.setAccessible(normal, true);
        Mockito.verify(normal).setAccessible(true);

        // -----------------------------------------------------------------
        // Exceptional case – when setAccessible throws a SecurityException,
        // SecuritySupport must swallow the exception (it logs it internally)
        // and not re‑throw it.
        // -----------------------------------------------------------------
        AccessibleObject failing = Mockito.mock(AccessibleObject.class);
        Mockito.doThrow(new SecurityException("access denied"))
               .when(failing).setAccessible(false);

        // The method should complete without propagating the exception.
        try {
            SecuritySupport.setAccessible(failing, false);
        } catch (Exception e) {
            fail("SecuritySupport.setAccessible should not propagate SecurityException");
        }

        // Verify that the call was attempted.
        Mockito.verify(failing).setAccessible(false);
    }
}
