package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Expressions_isEnabled_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean thread‑local state before each test.
        // The thread‑local is cleared automatically when the thread ends,
        // but we explicitly remove any lingering value for safety.
        // (Expressions does not expose a public API for this, so we rely on the
        //  fact that each test runs in the same thread and the previous test
        //  will have restored the original state.)
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("isEnabled() returns true when no thread‑local value is set")
    void testIsEnabledDefaultsToTrue() {
        // The thread‑local has not been touched, so the method should return true.
        assertTrue(Expressions.isEnabled(),
                "Expressions.isEnabled() should return true when the thread‑local is null");
    }

    @Test
    @DisplayName("isEnabled() returns false inside withoutExpansion(Runnable)")
    void testIsEnabledInsideWithoutExpansionRunnable() {
        // The withoutExpansion(Runnable) helper is expected to temporarily disable
        // expression expansion for the duration of the supplied action.
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the flag must be false.
            assertFalse(Expressions.isEnabled(),
                    "Expressions.isEnabled() should be false inside withoutExpansion(Runnable)");
        });

        // After the runnable has finished the original state must be restored.
        assertTrue(Expressions.isEnabled(),
                "Expressions.isEnabled() should be true after withoutExpansion(Runnable) completes");
    }

    @Test
    @DisplayName("isEnabled() returns false inside withoutExpansion(Supplier)")
    void testIsEnabledInsideWithoutExpansionSupplier() {
        // The supplier variant should behave the same way but also return a value.
        Boolean inside = Expressions.withoutExpansion(() -> Expressions.isEnabled());

        // The supplier should have observed the flag as false.
        assertFalse(inside,
                "Expressions.isEnabled() should be false inside withoutExpansion(Supplier)");

        // Outside the supplier the flag must be back to its default (true).
        assertTrue(Expressions.isEnabled(),
                "Expressions.isEnabled() should be true after withoutExpansion(Supplier) completes");
    }
}