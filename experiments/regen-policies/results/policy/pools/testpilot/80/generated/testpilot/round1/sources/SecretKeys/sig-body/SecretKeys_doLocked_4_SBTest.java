package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBTest {

    @Test
    public void testDoLocked() {
        // Verify that the provided Runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that any RuntimeException thrown by the Runnable propagates out of doLocked
        RuntimeException captured = null;
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalStateException("boom");
            });
        } catch (RuntimeException e) {
            captured = e;
        }
        assertNotNull("Exception should be propagated", captured);
        assertTrue(captured instanceof IllegalStateException);
        assertEquals("boom", captured.getMessage());
    }
}
