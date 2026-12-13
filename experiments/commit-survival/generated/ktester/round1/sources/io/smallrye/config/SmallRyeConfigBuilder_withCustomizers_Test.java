package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    private static Stream<Arguments> mixedCustomizersProvider() {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer b = mock(SmallRyeConfigBuilderCustomizer.class);
        return Stream.of(Arguments.of(new SmallRyeConfigBuilderCustomizer[] { a, null, b }, List.of(a, null, b)), Arguments.of(new SmallRyeConfigBuilderCustomizer[] { null, null }, List.of(null, null)));
    }

    @Test
    void withCustomizers_returnsSameBuilderInstance() {
        // given
        SmallRyeConfigBuilderCustomizer first = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer second = mock(SmallRyeConfigBuilderCustomizer.class);
        // when
        SmallRyeConfigBuilder returned = builder.withCustomizers(first, second);
        // then
        assertSame(builder, returned, "withCustomizers should return the same builder instance for fluent usage");
    }

    @Test
    void withCustomizers_allowsMultipleCallsAndKeepsFluentBehavior() {
        // given
        SmallRyeConfigBuilderCustomizer first = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer second = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer third = mock(SmallRyeConfigBuilderCustomizer.class);
        // when
        builder.withCustomizers(first, second);
        SmallRyeConfigBuilder afterSecondCall = builder.withCustomizers(third);
        // then
        assertSame(builder, afterSecondCall, "Subsequent calls should also return the same builder instance");
    }

    @Test
    void withCustomizers_nullArray_throwsNullPointerException() {
        // given
        SmallRyeConfigBuilderCustomizer[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withCustomizers(nullArray), "Passing a null var‑args array should result in NPE");
    }

    @Test
    void withCustomizers_emptyArray_isNoOpButReturnsBuilder() {
        // when
        SmallRyeConfigBuilder returned = builder.withCustomizers();
        // then
        assertSame(builder, returned, "Calling withCustomizers with no arguments should still return the builder");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<SmallRyeConfigBuilderCustomizer> getCustomizersList() throws Exception {
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("customizers");
        field.setAccessible(true);
        return (List<SmallRyeConfigBuilderCustomizer>) field.get(builder);
    }

    @Test
    void withCustomizers_emptyVarArgs_keepsListEmpty() throws Exception {
        // empty var‑args
        builder.withCustomizers();
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertTrue(list.isEmpty(), "Internal customizers list should remain empty after calling withCustomizers()");
    }

    @Test
    void withCustomizers_singleCustomizer_isAddedInOrder() throws Exception {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        builder.withCustomizers(a);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(1, list.size(), "List size should be 1 after adding a single customizer");
        assertSame(a, list.get(0), "The customizer should be stored at index 0 preserving order");
    }

    @Test
    void withCustomizers_multipleCustomizers_preserveOrder() throws Exception {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer b = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer c = mock(SmallRyeConfigBuilderCustomizer.class);
        builder.withCustomizers(a, b, c);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(3, list.size(), "List size should match the number of supplied customizers");
        assertAll("order", () -> assertSame(a, list.get(0)), () -> assertSame(b, list.get(1)), () -> assertSame(c, list.get(2)));
    }

    @Test
    void withCustomizers_multipleCalls_accumulateInInsertionOrder() throws Exception {
        SmallRyeConfigBuilderCustomizer b = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        // first call
        builder.withCustomizers(b);
        // second call
        builder.withCustomizers(a);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Two customizers should be present after two calls");
        assertAll("order after accumulation", () -> assertSame(b, list.get(0)), () -> assertSame(a, list.get(1)));
    }

    @Test
    void withCustomizers_nullElement_isStored() throws Exception {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        builder.withCustomizers(a, null, a);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(3, list.size(), "List should contain three entries including the null");
        assertAll("null handling", () -> assertSame(a, list.get(0)), () -> assertNull(list.get(1), "The second entry should be null"), () -> assertSame(a, list.get(2)));
    }

    @Test
    void withCustomizers_duplicateInstances_areBothStored() throws Exception {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        builder.withCustomizers(a, a);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Both duplicate references should be added");
        assertSame(a, list.get(0));
        assertSame(a, list.get(1));
    }

    @Test
    void withCustomizers_originalArrayIsNotRetainedAfterCall() throws Exception {
        SmallRyeConfigBuilderCustomizer first = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer second = mock(SmallRyeConfigBuilderCustomizer.class);
        SmallRyeConfigBuilderCustomizer[] array = new SmallRyeConfigBuilderCustomizer[] { first, second };
        builder.withCustomizers(array);
        // mutate the original array after the call
        array[0] = null;
        array[1] = null;
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(2, list.size(), "Builder should have copied the elements, not keep a reference to the array");
        assertAll("copied values", () -> assertSame(first, list.get(0)), () -> assertSame(second, list.get(1)));
    }

    @Test
    void withCustomizers_subsequentEmptyVarArgs_doNotAffectExistingList() throws Exception {
        SmallRyeConfigBuilderCustomizer a = mock(SmallRyeConfigBuilderCustomizer.class);
        // first call adds one
        builder.withCustomizers(a);
        // second call with empty var‑args
        builder.withCustomizers();
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(1, list.size(), "Existing customizers should remain unchanged after an empty call");
        assertSame(a, list.get(0));
    }

    @Test
    void withCustomizers_largeNumberOfCustomizers_preservesAll() throws Exception {
        int count = 100;
        SmallRyeConfigBuilderCustomizer[] many = new SmallRyeConfigBuilderCustomizer[count];
        for (int i = 0; i < count; i++) {
            many[i] = mock(SmallRyeConfigBuilderCustomizer.class, "customizer" + i);
        }
        builder.withCustomizers(many);
        List<SmallRyeConfigBuilderCustomizer> list = getCustomizersList();
        assertEquals(count, list.size(), "All 100 customizers should be added");
        for (int i = 0; i < count; i++) {
            assertSame(many[i], list.get(i), "Element at index " + i + " should match the supplied customizer");
        }
    }

    @ParameterizedTest(name = "withCustomizers mixed array {0}")
    @MethodSource("mixedCustomizersProvider")
    void withCustomizers_mixedNullAndNonNull_preservesOrder(SmallRyeConfigBuilderCustomizer[] input, List<SmallRyeConfigBuilderCustomizer> expected) throws Exception {
        builder.withCustomizers(input);
        List<SmallRyeConfigBuilderCustomizer> actual = getCustomizersList();
        assertEquals(expected.size(), actual.size(), "List size should match expected");
        for (int i = 0; i < expected.size(); i++) {
            assertSame(expected.get(i), actual.get(i), "Element at index " + i + " should be " + (expected.get(i) == null ? "null" : "the supplied customizer"));
        }
    }
}