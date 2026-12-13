package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.lang.reflect.Field;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withCustomizers_Test {

    /**
     * The builder under test.
     */
    private SmallRyeConfigBuilder builder;

    /**
     * Simple concrete implementation used in several tests.
     */
    private static class DummyCustomizer implements SmallRyeConfigBuilderCustomizer {

        private final String id;

        DummyCustomizer(String id) {
            this.id = id;
        }

        /**
         * The method required by {@link SmallRyeConfigBuilderCustomizer}.
         */
        @Override
        public void configBuilder(SmallRyeConfigBuilder builder) {
            // No‑op for these tests; could record calls if needed.
        }

        @Override
        public String toString() {
            return "DummyCustomizer{" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Verify that {@code withCustomizers} returns the same builder instance,
     * enabling fluent usage.
     */
    @Test
    void withCustomizersReturnsSameBuilder() {
        SmallRyeConfigBuilderCustomizer dummy = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilder returned = builder.withCustomizers(dummy);
        assertSame(builder, returned, "withCustomizers should return the same builder instance");
    }

    /**
     * Verify that multiple customizers supplied via var‑args are stored and
     * invoked during {@code build()}.
     */
    @Test
    void customizersAreAppliedDuringBuild(@Mock SmallRyeConfigBuilderCustomizer customizer1, @Mock SmallRyeConfigBuilderCustomizer customizer2) {
        // Register the customizers.
        builder.withCustomizers(customizer1, customizer2);
        // Build the configuration – this should trigger the customizers.
        SmallRyeConfig config = builder.build();
        // Verify that each customizer's {@code configBuilder} method was called exactly once.
        verify(customizer1, times(1)).configBuilder(any(SmallRyeConfigBuilder.class));
        verify(customizer2, times(1)).configBuilder(any(SmallRyeConfigBuilder.class));
        assertNotNull(config, "build() should return a non‑null SmallRyeConfig instance");
    }

    /**
     * Verify that calling {@code withCustomizers} with an empty array does not
     * cause any side effects or exceptions.
     */
    @Test
    void withEmptyCustomizersArrayDoesNotFail() {
        // No customizers – just an empty var‑args array.
        SmallRyeConfigBuilder returned = builder.withCustomizers();
        assertSame(builder, returned, "withCustomizers should still return the same builder when called with no arguments");
        // Build should succeed and simply produce a config without invoking any customizer.
        SmallRyeConfig config = builder.build();
        assertNotNull(config, "build() should succeed even when no customizers were registered");
    }

    /**
     * Verify that a {@code null} customizer argument results in a {@link NullPointerException}
     * (the builder uses {@code Collections.addAll} which throws NPE for null array).
     */
    @Test
    void withNullCustomizersThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withCustomizers((SmallRyeConfigBuilderCustomizer[]) null));
    }

    /**
     * Helper to obtain the private {@code customizers} list from the builder.
     */
    @SuppressWarnings("unchecked")
    private List<SmallRyeConfigBuilderCustomizer> getCustomizersList() {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("customizers");
            f.setAccessible(true);
            return (List<SmallRyeConfigBuilderCustomizer>) f.get(builder);
        } catch (Exception e) {
            throw new AssertionError("Unable to access customizers list via reflection", e);
        }
    }

    @Test
    @DisplayName("withCustomizers adds each provided customizer and preserves order")
    void withCustomizersAddsAndPreservesOrder() {
        DummyCustomizer c1 = new DummyCustomizer("c1");
        DummyCustomizer c2 = new DummyCustomizer("c2");
        SmallRyeConfigBuilder returned = builder.withCustomizers(c1, c2);
        assertSame(builder, returned, "Method must be fluent");
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Two customizers should be stored");
        assertSame(c1, list.get(0), "First customizer should be c1");
        assertSame(c2, list.get(1), "Second customizer should be c2");
    }

    @Test
    @DisplayName("withCustomizers with empty array is a no‑op besides returning the builder")
    void withEmptyArrayIsNoOp() {
        SmallRyeConfigBuilder returned = builder.withCustomizers();
        assertSame(builder, returned, "Method must be fluent even with no arguments");
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertTrue(list.isEmpty(), "Internal list should remain empty");
    }

    @Test
    @DisplayName("withCustomizers(null) throws NullPointerException")
    void withNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withCustomizers((SmallRyeConfigBuilderCustomizer[]) null), "Passing a null var‑args array must propagate NPE");
    }

    @Test
    @DisplayName("Appending after existing customizers preserves previous entries")
    void appendsAfterExistingCustomizers() {
        DummyCustomizer c1 = new DummyCustomizer("c1");
        DummyCustomizer c3 = new DummyCustomizer("c3");
        // pre‑populate with c1
        builder.withCustomizers(c1);
        // now add c3
        builder.withCustomizers(c3);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Two customizers should be present after appending");
        assertSame(c1, list.get(0), "First element must be the previously added c1");
        assertSame(c3, list.get(1), "Second element must be the newly added c3");
    }

    @Test
    @DisplayName("Null element inside var‑args is stored as null")
    void nullElementInsideVarArgsIsStored() {
        DummyCustomizer c1 = new DummyCustomizer("c1");
        DummyCustomizer c2 = new DummyCustomizer("c2");
        builder.withCustomizers(c1, null, c2);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(3, list.size(), "List size should reflect all three arguments");
        assertSame(c1, list.get(0), "First element should be c1");
        assertNull(list.get(1), "Second element should be null");
        assertSame(c2, list.get(2), "Third element should be c2");
    }

    @Test
    @DisplayName("Duplicate customizer instances are both stored")
    void duplicateCustomizerInstancesAreStored() {
        DummyCustomizer dup1 = new DummyCustomizer("dup");
        // distinct object, same id
        DummyCustomizer dup2 = new DummyCustomizer("dup");
        builder.withCustomizers(dup1, dup2);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Both duplicate instances should be stored");
        assertSame(dup1, list.get(0), "First occurrence should be the first object");
        assertSame(dup2, list.get(1), "Second occurrence should be the second object");
    }

    @Test
    @DisplayName("Adding a large number (100) of customizers preserves order")
    void largeNumberOfCustomizers() {
        List<DummyCustomizer> expected = new ArrayList<>();
        DummyCustomizer[] array = new DummyCustomizer[100];
        for (int i = 0; i < 100; i++) {
            DummyCustomizer c = new DummyCustomizer("c" + i);
            expected.add(c);
            array[i] = c;
        }
        builder.withCustomizers(array);
        List<SmallRyeConfigBuilderCustomizer> actual = getCustomizersList();
        assertEquals(100, actual.size(), "All 100 customizers must be stored");
        for (int i = 0; i < 100; i++) {
            assertSame(expected.get(i), actual.get(i), "Customizer at index " + i + " must preserve order");
        }
    }

    @Test
    @DisplayName("withCustomizers participates in fluent chaining with another builder method")
    void chainingWithOtherBuilderMethods() {
        DummyCustomizer c1 = new DummyCustomizer("c1");
        // The call chain should not throw and should return a builder that can be used further.
        SmallRyeConfigBuilder chained = builder.withCustomizers(c1).addDefaultSources();
        assertSame(builder, chained, "Chaining should return the original builder instance");
        // Verify that the customizer is still present after the second call.
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(1, list.size(), "Customizers list should still contain the previously added element");
        assertSame(c1, list.get(0), "Stored customizer must be c1");
    }
}
