package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;
import java.lang.reflect.Field;

public class SecretKeys_doUnlocked_3_SBTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // ---------- Unlocked scenario ----------
        Supplier<String> unlockedSupplier = Mockito.mock(Supplier.class);
        Mockito.when(unlockedSupplier.get()).thenReturn("unlocked-value");

        String unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);
        assertEquals("unlocked-value", unlockedResult);
        Mockito.verify(unlockedSupplier, Mockito.times(1)).get();

        // ---------- Locked scenario ----------
        // Force the internal LOCKED ThreadLocal to true via reflection
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);
        lockThreadLocal.set(Boolean.TRUE); // simulate a locked state

        Supplier<String> lockedSupplier = Mockito.mock(Supplier.class);
        Mockito.when(lockedSupplier.get()).thenReturn("locked-value");

        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);
        assertEquals("locked-value", lockedResult);
        Mockito.verify(lockedSupplier, Mockito.times(1)).get();

        // After the call the LOCKED ThreadLocal must be cleared (removed)
        assertNull("LOCKED should be cleared after doUnlocked", lockThreadLocal.get());
    }
}
