package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

class PropertiesConfigSourceProvider_getFileExtensions_Test {

    private PropertiesConfigSourceProvider provider;

    @BeforeEach
    void setupBeforeEach() {
        // Create a provider instance that will be used in each test.
        // The location string and class loader are not relevant for the
        // getFileExtensions() method, but they are required by the constructor.
        provider = new PropertiesConfigSourceProvider("dummy-location", Thread.currentThread().getContextClassLoader(), false);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        provider = null;
    }

    @Test
    @DisplayName("getFileExtensions should return a single element array containing \"properties\"")
    void testGetFileExtensions() {
        // given – provider is already created in @BeforeEach
        // when
        String[] extensions = provider.getFileExtensions();
        // then
        assertNotNull(extensions, "The returned array must not be null");
        assertArrayEquals(new String[] { "properties" }, extensions, "The file extensions array should contain only \"properties\"");
    }

    @Test
    @DisplayName("Basic happy‑path: returns a non‑null single‑element array containing \"properties\"")
    void testGetFileExtensions_happyPath() {
        // when
        String[] extensions = provider.getFileExtensions();
        // then
        assertNotNull(extensions, "The returned array must not be null");
        assertArrayEquals(new String[] { "properties" }, extensions, "The file extensions array should contain only \"properties\"");
    }

    @Test
    @DisplayName("Two consecutive calls must return different array instances")
    void testGetFileExtensions_newArrayEachCall() {
        String[] first = provider.getFileExtensions();
        String[] second = provider.getFileExtensions();
        assertNotSame(first, second, "Each invocation should create a new array instance");
        // also verify content is still correct
        assertArrayEquals(new String[] { "properties" }, first);
        assertArrayEquals(new String[] { "properties" }, second);
    }

    @Test
    @DisplayName("Modifying the returned array must not affect a later call")
    void testGetFileExtensions_modificationIsolation() {
        String[] first = provider.getFileExtensions();
        // mutate the first array
        first[0] = "foo";
        String[] second = provider.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, second, "Subsequent call must return the original value regardless of previous mutation");
    }

    @Test
    @DisplayName("Returned object must be exactly a java.lang.String[]")
    void testGetFileExtensions_runtimeType() {
        String[] extensions = provider.getFileExtensions();
        assertEquals(String[].class, extensions.getClass(), "The runtime type of the returned object must be java.lang.String[]");
    }

    @Test
    @DisplayName("The single element should be the same interned String instance as the literal")
    void testGetFileExtensions_stringReferenceEquality() {
        String[] extensions = provider.getFileExtensions();
        assertSame("properties", extensions[0], "The element should be the same reference as the literal \"properties\"");
    }

    @Test
    @DisplayName("Calling getFileExtensions must never throw any exception")
    void testGetFileExtensions_noException() {
        assertDoesNotThrow(() -> provider.getFileExtensions(), "Method invocation should not throw any exception");
    }

    @Test
    @DisplayName("Repeated invocations (1000 times) must each return a fresh correct array")
    void testGetFileExtensions_loopConsistency() {
        String[] previous = null;
        for (int i = 0; i < 1000; i++) {
            String[] current = provider.getFileExtensions();
            assertNotNull(current, "Iteration " + i + ": array must not be null");
            assertArrayEquals(new String[] { "properties" }, current, "Iteration " + i + ": array content must be [\"properties\"]");
            if (previous != null) {
                assertNotSame(previous, current, "Iteration " + i + ": each call must return a new array instance");
            }
            previous = current;
        }
    }

    @Test
    @DisplayName("Concurrent invocations must all return correct independent arrays")
    void testGetFileExtensions_concurrentConsistency() throws InterruptedException, ExecutionException {
        final int threadCount = 20;
        final int callsPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<List<String[]>>> futures = new ArrayList<>();
        // each thread collects its own results
        for (int t = 0; t < threadCount; t++) {
            futures.add(executor.submit(() -> {
                List<String[]> localResults = new ArrayList<>(callsPerThread);
                for (int i = 0; i < callsPerThread; i++) {
                    localResults.add(provider.getFileExtensions());
                }
                return localResults;
            }));
        }
        // gather all results
        List<String[]> allResults = Collections.synchronizedList(new ArrayList<>());
        for (Future<List<String[]>> f : futures) {
            allResults.addAll(f.get());
        }
        executor.shutdownNow();
        assertEquals(threadCount * callsPerThread, allResults.size(), "Total number of returned arrays must match the number of calls");
        // verify each array independently
        for (int i = 0; i < allResults.size(); i++) {
            String[] arr = allResults.get(i);
            assertNotNull(arr, "Result " + i + " must not be null");
            assertArrayEquals(new String[] { "properties" }, arr, "Result " + i + " must contain exactly [\"properties\"]");
        }
        // optional: ensure that at least a few distinct instances exist
        // (the main guarantee is that each call returns a correct array)
        long distinctCount = allResults.stream().distinct().count();
        assertTrue(distinctCount > 1, "There should be more than one distinct array instance across calls");
    }
}
