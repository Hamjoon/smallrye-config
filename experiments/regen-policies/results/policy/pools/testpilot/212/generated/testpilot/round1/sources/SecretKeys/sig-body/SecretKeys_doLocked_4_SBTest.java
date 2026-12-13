package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBTest {

    @Test
    public void testDoLocked() {
        // 1. Verify that the supplied Runnable is executed exactly once.
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2. Verify that a RuntimeException thrown by the Runnable propagates out of doLocked.
        RuntimeException expected = new RuntimeException("intentional");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected RuntimeException to be propagated from doLocked");
        } catch (RuntimeException actual) {
            assertSame("The propagated exception should be the same instance thrown by the Runnable",
                       expected, actual);
        }
    }
}
