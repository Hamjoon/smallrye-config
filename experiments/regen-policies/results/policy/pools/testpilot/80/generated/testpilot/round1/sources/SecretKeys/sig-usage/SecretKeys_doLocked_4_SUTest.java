package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SUTest {

    @Test
    public void testDoLocked() {
        // Normal execution – the runnable should be invoked exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Exception propagation – a RuntimeException thrown by the runnable must be re‑thrown
        RuntimeException expected = new RuntimeException("boom");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException actual) {
            assertSame("The thrown exception should be the same instance", expected, actual);
        }
    }
}
