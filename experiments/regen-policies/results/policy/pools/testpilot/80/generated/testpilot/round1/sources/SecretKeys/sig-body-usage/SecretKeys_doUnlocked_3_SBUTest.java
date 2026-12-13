package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Supplier;
import java.lang.reflect.Field;

public class SecretKeys_doUnlocked_3_SBUTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // ---------- Unlocked scenario ----------
        Supplier<String> unlockedSupplier = Mockito.mock(Supplier.class);
        Mockito.when(unlockedSupplier.get()).thenReturn("unlocked");
        String unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);
        assertEquals("unlocked", unlockedResult);
        Mockito.verify(unlockedSupplier, Mockito.times(1)).get();

        // ---------- Access the private LOCKED ThreadLocal ----------
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);
        // Ensure a clean state before the locked test
        locked.remove();

        // ---------- Locked scenario ----------
        // Simulate a locked state for the current thread
        locked.set(true);
        Supplier<String> lockedSupplier = Mockito.mock(Supplier.class);
        Mockito.when(lockedSupplier.get()).thenReturn("locked");
        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);
        assertEquals("locked", lockedResult);
        Mockito.verify(lockedSupplier, Mockito.times(1)).get();

        // After execution the thread‑local must be cleared (removed)
        assertNull("LOCKED should be removed after doUnlocked", locked.get());
    }
}
