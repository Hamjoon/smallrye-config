package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

public class SecretKeys_doUnlocked_3_STest {

    @Test
    public void testDoUnlocked() {
        // Simple supplier that returns a value
        Supplier<String> successSupplier = () -> "unlocked-value";
        String result = SecretKeys.doUnlocked(successSupplier);
        assertEquals("unlocked-value", result);

        // Supplier that throws an exception – the exception should propagate unchanged
        Supplier<Object> failingSupplier = () -> {
            throw new IllegalStateException("expected failure");
        };
        try {
            SecretKeys.doUnlocked(failingSupplier);
            fail("Exception was expected but not thrown");
        } catch (IllegalStateException e) {
            assertEquals("expected failure", e.getMessage());
        }
    }
}
