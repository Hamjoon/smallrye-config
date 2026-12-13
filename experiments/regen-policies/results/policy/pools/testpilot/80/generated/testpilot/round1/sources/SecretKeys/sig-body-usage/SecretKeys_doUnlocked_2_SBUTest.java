package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_2_SBUTest {

    @Test
    public void testDoUnlocked() {
        // Verify that the runnable is actually executed
        final boolean[] executed = { false };
        Runnable successfulRun = () -> executed[0] = true;
        SecretKeys.doUnlocked(successfulRun);
        assertTrue("The runnable should have been executed", executed[0]);

        // Verify that a RuntimeException thrown by the runnable propagates out of doUnlocked
        RuntimeException expected = new RuntimeException("test exception");
        try {
            SecretKeys.doUnlocked(() -> { throw expected; });
            fail("doUnlocked should propagate the RuntimeException thrown by the runnable");
        } catch (RuntimeException actual) {
            assertSame("The propagated exception should be the same instance that was thrown", expected, actual);
        }
    }
}
