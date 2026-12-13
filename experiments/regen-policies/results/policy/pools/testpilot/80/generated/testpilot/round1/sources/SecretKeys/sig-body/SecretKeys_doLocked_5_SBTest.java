package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class SecretKeys_doLocked_5_SBTest {

    @Test
    public void testDoLocked() throws Exception {
        // Access the private static ThreadLocal<Boolean> LOCKED field via reflection
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lock = (ThreadLocal<Boolean>) lockField.get(null);

        // Ensure the lock is cleared before the first scenario
        lock.set(false);

        // ---------- Scenario 1: not locked ----------
        // Supplier should see the lock set to true while executing
        AtomicReference<Boolean> observedDuringFirst = new AtomicReference<>(null);
        Supplier<String> firstSupplier = () -> {
            // Capture the lock state seen inside the supplier
            observedDuringFirst.set(Boolean.TRUE.equals(lock.get()));
            return "first";
        };

        String firstResult = SecretKeys.doLocked(firstSupplier);

        // Verify supplier was executed and returned the expected value
        assertEquals("first", firstResult);
        // Inside the supplier the lock must have been true
        assertTrue("Lock should be true while supplier runs", observedDuringFirst.get());
        // After the call the lock must be cleared (false or null)
        assertFalse("Lock must be cleared after doLocked when it was not previously locked",
                Boolean.TRUE.equals(lock.get()));

        // ---------- Scenario 2: already locked ----------
        // Simulate a pre‑locked state
        lock.set(true);

        // Supplier should see the lock still true and the method must not change it
        AtomicReference<Boolean> observedDuringSecond = new AtomicReference<>(null);
        Supplier<Integer> secondSupplier = () -> {
            observedDuringSecond.set(Boolean.TRUE.equals(lock.get()));
            return 42;
        };

        Integer secondResult = SecretKeys.doLocked(secondSupplier);

        // Verify supplier was executed and returned the expected value
        assertEquals(Integer.valueOf(42), secondResult);
        // Inside the supplier the lock must still be true
        assertTrue("Lock should remain true while supplier runs when already locked",
                observedDuringSecond.get());
        // After the call the lock must still be true (unchanged)
        assertTrue("Lock must remain true after doLocked when it was already locked",
                Boolean.TRUE.equals(lock.get()));
    }
}
