package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SUTest {

    @Test
    public void testDoUnlocked() {
        // Arrange: create a mock Runnable
        Runnable mockRunnable = Mockito.mock(Runnable.class);

        // Act: invoke the method under test
        SecretKeys.doUnlocked(mockRunnable);

        // Assert: verify that the runnable's run() method was called exactly once
        Mockito.verify(mockRunnable, Mockito.times(1)).run();
    }
}
