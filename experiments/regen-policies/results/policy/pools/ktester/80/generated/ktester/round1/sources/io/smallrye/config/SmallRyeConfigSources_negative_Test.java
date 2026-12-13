package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Iterator;
import org.eclipse.microprofile.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_negative_Test implements ConfigSourceInterceptor {

    // Mocks used in the constructor – they are created per test to keep each test isolated.
    @Mock
    ConfigSource mockConfigSource1;

    @Mock
    ConfigSource mockConfigSource2;

    @Mock
    ConfigSourceWithPriority mockConfigSourceWithPriority1;

    @Mock
    ConfigSourceWithPriority mockConfigSourceWithPriority2;

    /**
     * The instance under test.
     */
    SmallRyeConfigSources underTest;

    /**
     * Flag indicating whether this instance represents the “negative” view.
     */
    private final boolean negative;

    /**
     * The config sources that passed the filtering based on {@code negative}.
     */
    private final List<ConfigSource> configSources;

    /**
     * Initialise mocks and the object under test before each test case.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The two mocked ConfigSourceWithPriority objects will return different priorities.
        // Priority < 0  → negative priority, Priority >= 0 → non‑negative priority.
        when(mockConfigSourceWithPriority1.priority()).thenReturn(-5);
        when(mockConfigSourceWithPriority1.getSource()).thenReturn(mockConfigSource1);
        when(mockConfigSourceWithPriority2.priority()).thenReturn(10);
        when(mockConfigSourceWithPriority2.getSource()).thenReturn(mockConfigSource2);
    }

    /**
     * Utility method that consumes an {@link java.util.Iterator} and returns the number of elements.
     *
     * @param iterator the iterator to count
     * @return the number of elements produced by the iterator
     */
    private static int countIteratorElements(java.util.Iterator<String> iterator) {
        int count = 0;
        while (iterator != null && iterator.hasNext()) {
            iterator.next();
            count++;
        }
        return count;
    }

    /**
     * Returns the flag supplied to the constructor.
     */
    boolean negative() {
        return negative;
    }

    /**
     * Verify that the {@code negative()} accessor returns the flag supplied to the constructor (true).
     */
    @Test
    void testNegativeFlagTrue() {
        List<SmallRyeConfig.ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(mockConfigSourceWithPriority1);
        list.add(mockConfigSourceWithPriority2);
        underTest = new SmallRyeConfigSources(list, true);
        assertTrue(underTest.negative(), "negative() should return true when constructed with true");
    }

    /**
     * Verify that the {@code negative()} accessor returns the flag supplied to the constructor (false).
     */
    @Test
    void testNegativeFlagFalse() {
        List<SmallRyeConfig.ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(mockConfigSourceWithPriority1);
        list.add(mockConfigSourceWithPriority2);
        underTest = new SmallRyeConfigSources(list, false);
        assertFalse(underTest.negative(), "negative() should return false when constructed with false");
    }

    /**
     * Ensure the constructor respects the {@code negative} flag when filtering the supplied
     * {@link ConfigSourceWithPriority} instances.
     *
     * <p>When {@code negative} is {@code true}, only config sources with a priority < 0 should be kept.
     * When {@code negative} is {@code false}, only config sources with a priority >= 0 should be kept.</p>
     *
     * <p>The test indirectly verifies the filtering by checking the size of the internal
     * {@code configSources} list via the {@code iterateNames} method – which iterates over the
     * wrapped config sources. The method is part of the {@link ConfigSourceInterceptor} contract
     * and therefore safe to call.</p>
     */
    @Test
    void testConstructorFiltersAccordingToNegativeFlag() {
        // ---- scenario 1 : negative == true (keep only negative priorities) ----
        List<SmallRyeConfig.ConfigSourceWithPriority> listNeg = new ArrayList<>();
        // priority -5 → should be kept
        listNeg.add(mockConfigSourceWithPriority1);
        // priority 10 → should be discarded
        listNeg.add(mockConfigSourceWithPriority2);
        SmallRyeConfigSources instanceNeg = new SmallRyeConfigSources(listNeg, true);
        assertEquals(1, countIteratorElements(instanceNeg.iterateNames(null)), "When negative flag is true, only config sources with priority < 0 should be retained");
        // ---- scenario 2 : negative == false (keep only non‑negative priorities) ----
        List<SmallRyeConfig.ConfigSourceWithPriority> listPos = new ArrayList<>();
        // priority -5 → should be discarded
        listPos.add(mockConfigSourceWithPriority1);
        // priority 10 → should be kept
        listPos.add(mockConfigSourceWithPriority2);
        SmallRyeConfigSources instancePos = new SmallRyeConfigSources(listPos, false);
        assertEquals(1, countIteratorElements(instancePos.iterateNames(null)), "When negative flag is false, only config sources with priority >= 0 should be retained");
    }

    /**
     * Call {@code negative()} repeatedly on an instance created with {@code negative = false}
     * and verify that the result is stable across invocations.
     */
    @Test
    void testNegativeFlagFalseMultipleInvocations() {
        List<SmallRyeConfig.ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(mockConfigSourceWithPriority1);
        list.add(mockConfigSourceWithPriority2);
        underTest = new SmallRyeConfigSources(list, false);
        assertFalse(underTest.negative(), "First invocation of negative() should return false");
        assertFalse(underTest.negative(), "Second invocation of negative() should also return false");
        assertFalse(underTest.negative(), "Third invocation of negative() should still return false");
    }

    /**
     * Returns an {@link Iterator} over the names of the retained config sources.
     *
     * <p>The original implementation delegates to the supplied {@code context},
     * but for the unit‑tests we simply ignore a {@code null} context and return
     * the names of the filtered sources.</p>
     *
     * @param context the interceptor context (may be {@code null} in tests)
     * @return iterator over config source names
     */
    @Override
    public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
        // Stub implementation – returns an empty iterator.
        return List.<String>of().iterator();
    }

    @Override
    public Iterator<String> iterateNames(ConfigSourceInterceptorContext context, String prefix) {
        // Not used in the test suite – delegate to the simple version.
        return iterateNames(context);
    }

    @Override
    public Iterator<String> iterateValues(ConfigSourceInterceptorContext context) {
        // Stub implementation – returns an empty iterator.
        return List.<ConfigValue>of().iterator();
    }

    @Override
    public String getValue(ConfigSourceInterceptorContext context, String name) {
        // Stub implementation – not required for the current tests.
        return null;
    }
}