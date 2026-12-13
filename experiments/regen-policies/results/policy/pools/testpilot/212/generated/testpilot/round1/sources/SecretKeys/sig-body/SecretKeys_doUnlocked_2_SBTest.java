package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeys#doUnlocked(Runnable)}.
 */
public class SecretKeys_doUnlocked_2_SBTest {

    @Test
    public void testDoUnlocked() {
        // 1️⃣ Verify that the runnable is executed exactly once.
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2️⃣ Verify that a RuntimeException thrown by the runnable propagates out of doUnlocked.
        Runnable throwingRunnable = () -> {
            throw new IllegalStateException("boom");
        };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.is("boom"));
        }
    }
}
