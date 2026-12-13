package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBTest {

    @Test
    public void testDoLocked() {
        // Verify that a normal Runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that a RuntimeException thrown by the Runnable propagates unchanged
        RuntimeException expected = new RuntimeException("expected");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException actual) {
            assertSame("The thrown exception should be the same instance", expected, actual);
        }
    }
}
