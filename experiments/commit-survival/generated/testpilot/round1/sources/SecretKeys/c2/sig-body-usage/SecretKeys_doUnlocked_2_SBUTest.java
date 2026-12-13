package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SBUTest {

    @Test
    public void testDoUnlocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that a RuntimeException thrown by the runnable propagates out of doUnlocked
        RuntimeException expected = new RuntimeException("test exception");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException actual) {
            assertSame("The propagated exception should be the same instance thrown by the runnable",
                       expected, actual);
        }
    }
}
