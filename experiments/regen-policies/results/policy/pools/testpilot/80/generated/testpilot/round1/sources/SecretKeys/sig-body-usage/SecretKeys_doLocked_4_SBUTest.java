package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecretKeys_doLocked_4_SBUTest {

    @Test
    public void testDoLocked() {
        // Verify that the runnable is executed exactly once
        final int[] counter = {0};
        Runnable increment = () -> counter[0]++;

        SecretKeys.doLocked(increment);
        assertEquals("Runnable should have been executed once", 1, counter[0]);

        // Verify that a RuntimeException thrown by the runnable propagates out of doLocked
        RuntimeException expected = new RuntimeException("test exception");
        Runnable throwing = () -> {
            throw expected;
        };

        try {
            SecretKeys.doLocked(throwing);
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            assertSame("Propagated exception should be the same instance", expected, e);
        }
    }
}
