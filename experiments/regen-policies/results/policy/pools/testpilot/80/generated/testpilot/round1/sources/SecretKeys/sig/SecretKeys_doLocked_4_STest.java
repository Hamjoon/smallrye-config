package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeys#doLocked(Runnable)}.
 */
public class SecretKeys_doLocked_4_STest {

    @Test
    public void testDoLocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that a RuntimeException thrown by the runnable propagates unchanged
        RuntimeException expected = new RuntimeException("boom");
        Runnable throwingRunnable = () -> { throw expected; };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected RuntimeException to be propagated");
        } catch (RuntimeException actual) {
            assertSame("The thrown exception should be the same instance", expected, actual);
        }
    }
}
