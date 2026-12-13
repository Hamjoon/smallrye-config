package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CountDownLatch;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default state of {@code isEnabled()}</li>
 *   <li>Behaviour of {@code withoutExpansion(Runnable)}</li>
 *   <li>Behaviour of {@code withoutExpansion(Supplier)}</li>
 *   <li>Nested calls (re‑entrancy)</li>
 *   <li>Exception handling – thread‑local cleanup</li>
 *   <li>Thread isolation – each thread has its own {@code ThreadLocal}</li>
 * </ul>
 */
public class ExpressionsTest {

    /*** 1. isEnabled() – default value ******************************************/
    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // No prior call to withoutExpansion, the ThreadLocal is empty.
        assertTrue("isEnabled() should be true when no thread‑local value is set", Expressions.isEnabled());
    }

    /*** 2. withoutExpansion(Runnable) – basic execution **************************/
    @Test
    public void testWithoutExpansion_RunnableExecutesAndRestoresState() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> ran.set(true));

        assertTrue("Runnable supplied to withoutExpansion should have been executed", ran.get());
        // After execution the thread‑local must be cleared, restoring the default true.
        assertTrue("isEnabled() must be true after withoutExpansion completes", Expressions.isEnabled());
    }

    /*** 3. withoutExpansion(Supplier) – returns supplied value ******************/
    @Test
    public void testWithoutExpansion_SupplierReturnsValue() {
        String expected = "result";
        String actual = Expressions.withoutExpansion(() -> expected);
        assertEquals("Supplier value must be returned unchanged", expected, actual);
        assertTrue("isEnabled() must be true after withoutExpansion completes", Expressions.isEnabled());
    }

    /*** 4. withoutExpansion – nested calls (re‑entrancy) **************************/
    @Test
    public void testNestedWithoutExpansion() {
        // Outer call disables expansion; inner call should see isEnabled() == false
        AtomicReference<Boolean> innerSeen = new AtomicReference<>(null);
        Expressions.withoutExpansion(() -> {
            // Inside outer, expansion is disabled
            assertFalse("Inside outer withoutExpansion, isEnabled() must be false", Expressions.isEnabled());

            // Nested call
            Expressions.withoutExpansion(() -> {
                innerSeen.set(Expressions.isEnabled());
                return null;
            });
            return null;
        });

        assertNotNull("Inner supplier must have been executed", innerSeen.get());
        assertFalse("Inner call should see isEnabled() == false because outer disabled it", innerSeen.get());

        // After outer completes, the thread‑local must be cleared.
        assertTrue("After nested calls, isEnabled() must be true", Expressions.isEnabled());
    }

    /*** 5. withoutExpansion – supplier throws exception, thread‑local cleared ***/
    @Test
    public void testWithoutExpansion_SupplierThrowsException() {
        RuntimeException thrown = new RuntimeException("test exception");
        try {
            Expressions.withoutExpansion(() -> {
                // Expansion is disabled inside this block
                assertFalse("Inside withoutExpansion, isEnabled() must be false", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception from supplier should propagate");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by supplier", thrown, e);
        }

        // Verify that the thread‑local has been cleaned up even after exception
        assertTrue("After exception, isEnabled() must be true (thread‑local cleared)", Expressions.isEnabled());
    }

    /*** 6. withoutExpansion – Runnable version when supplier throws **************/
    @Test
    public void testWithoutExpansion_RunnableThrowsException() {
        RuntimeException thrown = new RuntimeException("runnable exception");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Inside withoutExpansion(Runnable), isEnabled() must be false", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception from runnable should propagate");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by runnable", thrown, e);
        }

        assertTrue("Thread‑local must be cleared after exception in Runnable version", Expressions.isEnabled());
    }

    /*** 7. Thread isolation – different threads have independent ThreadLocal ****/
    @Test
    public void testThreadIsolation() throws InterruptedException {
        CountDownLatch startLatch = new CountDownLatch(2);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<Boolean> thread1Result = new AtomicReference<>(null);
        AtomicReference<Boolean> thread2Result = new AtomicReference<>(null);

        Runnable task = () -> {
            // Signal that this thread has started
            startLatch.countDown();
            try {
                // Wait for both threads to be ready
                startLatch.await();
            } catch (InterruptedException ignored) { }

            // Each thread disables expansion for its own block
            Expressions.withoutExpansion(() -> {
                // Inside the block, isEnabled must be false for this thread
                if (Thread.currentThread().getName().equals("t1")) {
                    thread1Result.set(Expressions.isEnabled());
                } else {
                    thread2Result.set(Expressions.isEnabled());
                }
                // Keep the thread alive a bit to allow the other thread to query its own state
                try { Thread.sleep(50); } catch (InterruptedException ignored) { }
                return null;
            });

            // After the block, both threads must see true again
            if (Thread.currentThread().getName().equals("t1")) {
                assertTrue("Thread 1 must see isEnabled() true after block", Expressions.isEnabled());
            } else {
                assertTrue("Thread 2 must see isEnabled() true after block", Expressions.isEnabled());
            }
            doneLatch.countDown();
        };

        Thread t1 = new Thread(task, "t1");
        Thread t2 = new Thread(task, "t2");
        t1.start();
        t2.start();

        // Wait until both threads have finished
        doneLatch.await();

        // Inside each thread's withoutExpansion block, isEnabled() should have been false
        assertEquals("Thread 1 should have seen isEnabled() == false inside its block", Boolean.FALSE, thread1Result.get());
        assertEquals("Thread 2 should have seen isEnabled() == false inside its block", Boolean.FALSE, thread2Result.get());

        // Main thread must still see the default true
        assertTrue("Main thread must see isEnabled() == true", Expressions.isEnabled());
    }

    /*** 8. withoutExpansion – when already disabled, no extra ThreadLocal set ***/
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // First call disables expansion
        Expressions.withoutExpansion(() -> {
            // Inside first block, expansion is disabled
            assertFalse(Expressions.isEnabled());

            // Second call – since expansion already disabled, it should not modify the ThreadLocal
            Expressions.withoutExpansion(() -> {
                // Still disabled
                assertFalse(Expressions.isEnabled());
                return null;
            });

            // Still disabled after nested call
            assertFalse(Expressions.isEnabled());
            return null;
        });

        // After outer call completes, expansion must be enabled again
        assertTrue(Expressions.isEnabled());
    }
}
