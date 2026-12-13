package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.assertTrue;

public class SecretKeys_doUnlocked_2_SUTest {

    @Test
    public void testDoUnlocked() {
        // Arrange: a flag that will be set when the runnable is executed
        final boolean[] executed = { false };

        Runnable runnable = () -> executed[0] = true;

        // Act: invoke the method under test
        SecretKeys.doUnlocked(runnable);

        // Assert: the runnable must have been executed exactly once
        assertTrue("The runnable supplied to SecretKeys.doUnlocked should have been executed", executed[0]);
    }
}
