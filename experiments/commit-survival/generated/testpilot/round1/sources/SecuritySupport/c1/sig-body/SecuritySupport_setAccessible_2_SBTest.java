package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecuritySupport#setAccessible(AccessibleObject, boolean)}.
 */
public class SecuritySupport_setAccessible_2_SBTest {

    @Test
    public void testSetAccessible() {
        // Arrange: mock an AccessibleObject
        AccessibleObject mockObject = Mockito.mock(AccessibleObject.class);

        // Pre‑condition: there should be no security manager in the test JVM
        assertNull("Security manager should be null for this test", System.getSecurityManager());

        // Act: invoke the method under test
        SecuritySupport.setAccessible(mockObject, true);

        // Assert: the mock's setAccessible method must have been called with the supplied flag
        Mockito.verify(mockObject, Mockito.times(1)).setAccessible(true);
    }
}
