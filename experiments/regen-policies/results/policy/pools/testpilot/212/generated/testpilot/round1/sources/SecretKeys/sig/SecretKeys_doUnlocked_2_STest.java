package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_STest {

    @Test
    public void testDoUnlocked() {
        // 1. Normal execution – the runnable should be invoked exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2. Exception propagation – a runnable that throws should let the exception bubble up
        RuntimeException expected = new RuntimeException("boom");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException actual) {
            assertSame("The thrown exception should be the same instance", expected, actual);
        }
    }
}
