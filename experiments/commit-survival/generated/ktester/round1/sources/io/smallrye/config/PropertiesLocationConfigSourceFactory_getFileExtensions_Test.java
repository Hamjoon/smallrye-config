package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class PropertiesLocationConfigSourceFactory_getFileExtensions_Test {

    private PropertiesLocationConfigSourceFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        factory = new PropertiesLocationConfigSourceFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        factory = null;
    }

    @Test
    void getFileExtensions_returnsPropertiesExtension() {
        String[] extensions = factory.getFileExtensions();
        assertNotNull(extensions, "The returned array should not be null");
        assertEquals(1, extensions.length, "The array should contain exactly one element");
        assertEquals("properties", extensions[0], "The extension should be \"properties\"");
    }

    @Test
    void getFileExtensions_returnsNewArrayEachCall() {
        String[] first = factory.getFileExtensions();
        String[] second = factory.getFileExtensions();
        // Ensure they are equal in content
        assertArrayEquals(first, second, "Both calls should return equal content");
        // Ensure they are distinct objects (no shared mutable array)
        assertNotSame(first, second, "Each call should return a new array instance");
    }

    /**
     * Verify that mutating the returned array does not affect subsequent calls.
     */
    @Test
    void getFileExtensions_mutabilityDoesNotLeak() {
        String[] first = factory.getFileExtensions();
        // Mutate the first array
        first[0] = "changed";
        // Obtain a fresh array and verify it still contains the original value
        String[] second = factory.getFileExtensions();
        assertEquals("properties", second[0], "Subsequent calls must not be affected by previous mutations");
    }

    /**
     * Ensure that invoking the method never throws an exception under normal
     * conditions.
     */
    @Test
    void getFileExtensions_neverThrowsException() {
        assertDoesNotThrow(() -> factory.getFileExtensions(), "Calling getFileExtensions() should not throw any exception");
    }

    /**
     * Runtime type check – the returned object must be a String[].
     */
    @Test
    void getFileExtensions_typeCheck() {
        Object result = factory.getFileExtensions();
        assertTrue(result instanceof String[], "The returned object must be an instance of java.lang.String[]");
    }

    /**
     * Verify case‑sensitivity of the element – it must be exactly "properties".
     */
    @Test
    void getFileExtensions_elementCaseSensitivity() {
        String[] extensions = factory.getFileExtensions();
        assertEquals("properties", extensions[0], "The element must match the lower‑case literal \"properties\"");
    }

    /**
     * Concurrent invocations: each thread should receive a distinct array
     * instance containing the correct element.
     */
    @Test
    void getFileExtensions_concurrentCalls() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<String[]>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> factory.getFileExtensions());
        }
        List<Future<String[]>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        Set<String[]> uniqueArrays = new HashSet<>();
        for (Future<String[]> future : futures) {
            String[] arr = future.get();
            // Verify content
            assertNotNull(arr, "Array from thread must not be null");
            assertEquals(1, arr.length, "Array length must be 1");
            assertEquals("properties", arr[0], "Array element must be \"properties\"");
            // Collect for reference uniqueness check
            uniqueArrays.add(arr);
        }
        assertEquals(THREAD_COUNT, uniqueArrays.size(), "All arrays obtained from concurrent calls should be distinct instances");
    }
}
