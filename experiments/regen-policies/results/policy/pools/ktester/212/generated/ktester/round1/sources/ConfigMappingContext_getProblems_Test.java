package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getProblems_Test {

    @Mock
    SmallRyeConfig config;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder mappingBuilder;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ConfigMappingContext iterates over the following
        // methods of MappingBuilder. We provide empty results to keep the
        // construction side‑effect free.  These stubbings are not exercised by
        // the tests, therefore they are declared lenient.
        lenient().when(mappingBuilder.getMappingsInstances()).thenReturn(Collections.emptyMap());
        // getMappings() returns a Set, not a List – use an empty set.
        lenient().when(mappingBuilder.getMappings()).thenReturn(Collections.emptySet());
        lenient().when(mappingBuilder.getIgnoredPaths()).thenReturn(Collections.emptySet());
        // Create the context under test.
        context = new ConfigMappingContext(config, mappingBuilder);
    }

    @Test
    void getProblems_ShouldReturnEmptyListInitially() {
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertNotNull(problems, "The problems list must never be null");
        assertTrue(problems.isEmpty(), "Problems list should be empty before any reporting");
    }

    @Test
    void getProblems_ShouldContainReportedProblem() {
        // Arrange: ensure the list is empty at start
        assertTrue(context.getProblems().isEmpty(), "Pre‑condition: problems list must be empty");
        // Act: report a problem
        RuntimeException runtimeProblem = new RuntimeException("test problem");
        context.reportProblem(runtimeProblem);
        // Assert: the list now contains exactly one problem
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(1, problems.size(), "Problems list should contain one entry after reporting");
        // The actual Problem instance is created inside reportProblem; we only verify its presence.
        assertNotNull(problems.get(0), "Reported problem should not be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_ListIsMutableAndReflectsExternalModifications() {
        // Obtain the internal list reference.
        List<ConfigValidationException.Problem> listRef = context.getProblems();
        // Directly add a dummy Problem (we use the same mechanism as reportProblem).
        RuntimeException dummy = new IllegalArgumentException("dummy");
        // ensures a proper Problem instance is created
        context.reportProblem(dummy);
        // The list we hold should now have size 1.
        assertEquals(1, listRef.size(), "External reference must reflect added problem");
        // Add another Problem directly via the reference.
        ConfigValidationException.Problem extra = new ConfigValidationException.Problem(new IllegalStateException("extra"));
        listRef.add(extra);
        // Subsequent call to getProblems() must see both entries.
        List<ConfigValidationException.Problem> later = context.getProblems();
        assertEquals(2, later.size(), "Modifications through the returned list must be visible later");
        assertSame(extra, later.get(1), "The directly added Problem should be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_MultipleReportedProblemsAreAccumulatedInOrder() {
        RuntimeException first = new IllegalStateException("first");
        RuntimeException second = new IllegalArgumentException("second");
        context.reportProblem(first);
        context.reportProblem(second);
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(2, problems.size(), "Two problems should be present");
        // Verify ordering by checking the wrapped exception messages.
        assertTrue(problems.get(0).getMessage().contains("first"));
        assertTrue(problems.get(1).getMessage().contains("second"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_ConcurrentReadsDoNotThrow() throws Exception {
        // Populate with a few problems first.
        for (int i = 0; i < 5; i++) {
            context.reportProblem(new IllegalArgumentException("p" + i));
        }
        Callable<List<ConfigValidationException.Problem>> readTask = () -> context.getProblems();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<List<ConfigValidationException.Problem>> f1 = executor.submit(readTask);
            Future<List<ConfigValidationException.Problem>> f2 = executor.submit(readTask);
            List<ConfigValidationException.Problem> list1 = f1.get();
            List<ConfigValidationException.Problem> list2 = f2.get();
            // Both threads must obtain the same instance (reference equality) and no exception.
            assertSame(list1, list2, "Both reads should return the identical list instance");
            assertEquals(5, list1.size(), "List size must reflect previously reported problems");
        } finally {
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_TwoConsecutiveCallsReturnSameInstance() {
        List<ConfigValidationException.Problem> first = context.getProblems();
        List<ConfigValidationException.Problem> second = context.getProblems();
        assertSame(first, second, "Consecutive calls must return the exact same List instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_ClearingReturnedListClearsInternalState() {
        context.reportProblem(new IllegalArgumentException("to be cleared"));
        assertFalse(context.getProblems().isEmpty(), "Pre‑condition: list must contain a problem");
        // Clear via the reference.
        context.getProblems().clear();
        assertTrue(context.getProblems().isEmpty(), "After clearing, internal list should be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_RemovingElementThroughReturnedListAffectsInternalState() {
        RuntimeException first = new IllegalStateException("first");
        RuntimeException second = new IllegalArgumentException("second");
        context.reportProblem(first);
        context.reportProblem(second);
        List<ConfigValidationException.Problem> list = context.getProblems();
        assertEquals(2, list.size(), "Pre‑condition: two problems must be present");
        // Remove the first element.
        ConfigValidationException.Problem removed = list.remove(0);
        assertTrue(removed.getMessage().contains("first"), "Removed element should correspond to first problem");
        // Verify internal state reflects removal.
        List<ConfigValidationException.Problem> later = context.getProblems();
        assertEquals(1, later.size(), "After removal, only one problem should remain");
        assertTrue(later.get(0).getMessage().contains("second"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void reportProblem_NullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> context.reportProblem(null), "reportProblem(null) must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_StressTestWithThousandProblems() {
        final int COUNT = 1000;
        for (int i = 0; i < COUNT; i++) {
            context.reportProblem(new IllegalArgumentException("msg" + i));
        }
        List<ConfigValidationException.Problem> problems = context.getProblems();
        assertEquals(COUNT, problems.size(), "List size must match the number of reported problems");
        // Verify first and last entries correspond to the right messages.
        assertTrue(problems.get(0).getMessage().contains("msg0"));
        assertTrue(problems.get(COUNT - 1).getMessage().contains("msg" + (COUNT - 1)));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProblems_ConcurrentModificationDuringIterationThrowsCME() throws Exception {
        // Seed with a few problems.
        for (int i = 0; i < 3; i++) {
            context.reportProblem(new IllegalArgumentException("seed" + i));
        }
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<Exception> iterationException = new AtomicReference<>();
        // Thread A – iterates over the list.
        Thread iteratorThread = new Thread(() -> {
            try {
                // wait for the modifier to be ready
                startLatch.await();
                for (ConfigValidationException.Problem p : context.getProblems()) {
                    // Intentional small delay to increase chance of overlap.
                    Thread.sleep(1);
                }
            } catch (Exception e) {
                iterationException.set(e);
            } finally {
                doneLatch.countDown();
            }
        });
        // Thread B – adds a new problem while iteration is in progress.
        Thread modifierThread = new Thread(() -> {
            try {
                // ensure both start together
                startLatch.await();
                // Slight delay to let iterator begin.
                Thread.sleep(2);
                context.reportProblem(new IllegalStateException("concurrent"));
            } catch (Exception e) {
                // ignore – not the focus of this test
            } finally {
                doneLatch.countDown();
            }
        });
        iteratorThread.start();
        modifierThread.start();
        // Release both threads.
        startLatch.countDown();
        // Wait for both to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish within timeout");
        // The iterator should have thrown ConcurrentModificationException.
        assertNotNull(iterationException.get(), "Iteration thread must have captured an exception");
        assertTrue(iterationException.get() instanceof ConcurrentModificationException, "Expected ConcurrentModificationException due to concurrent modification");
    }
}
