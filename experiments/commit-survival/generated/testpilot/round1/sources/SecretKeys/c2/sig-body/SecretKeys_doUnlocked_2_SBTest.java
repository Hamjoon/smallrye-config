package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SBTest {

    @Test
    public void testDoUnlocked() {
        // 1. Normal execution – the runnable should be invoked exactly once.
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2. Exception propagation – a RuntimeException thrown by the runnable
        //    must be re‑thrown by doUnlocked.
        RuntimeException expected = new RuntimeException("boom");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException actual) {
            assertSame("The same exception instance should be propagated", expected, actual);
        }
    }
}
