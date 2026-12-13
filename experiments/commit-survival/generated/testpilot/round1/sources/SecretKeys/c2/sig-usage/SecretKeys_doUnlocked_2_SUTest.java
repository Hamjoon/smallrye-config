package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SecretKeys_doUnlocked_2_SUTest {

    @Test
    public void testDoUnlocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        verify(mockRunnable, times(1)).run();

        // Verify that exceptions thrown by the runnable are propagated
        RuntimeException expected = new RuntimeException("boom");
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
