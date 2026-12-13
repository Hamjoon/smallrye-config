package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

class ProfileConfigSourceInterceptor_getProfiles_Test {

    /**
     * The profiles held by this interceptor.
     */
    private final List<String> profiles;

//     private static Stream<Arguments> basicProfilesProvider() {
//         return Stream.of(Arguments.of("When the interceptor is created with an empty profile list, getProfiles() should return an empty list.", List.of(), List.of()), Arguments.of("When the interceptor is created with a single profile \"dev\", getProfiles() should return a list containing exactly that element.", List.of("dev"), List.of("dev")), Arguments.of("When the interceptor is created with multiple profiles, getProfiles() should return a list preserving the order of the supplied profiles.", List.of("dev", "test", "prod"), List.of("dev", "test", "prod")), // `null` signals that we will perform a reference‑equality check inside the test
//         Arguments.of("The list returned by getProfiles() must be the same object reference that was supplied to the constructor (modifying the returned list should affect the interceptor's internal state).", List.of("dev", "test"), null));
//     }

//     private static Stream<Arguments> additionalEdgeCasesProvider() {
//         // Helper to build a mutable list containing a null element (List.of does not allow nulls)
//         List<String> listWithNull = new ArrayList<>(Arrays.asList("dev", null, "test"));
//         // Large list of 0‑99 as strings
//         List<String> largeList = new ArrayList<>();
//         for (int i = 0; i < 100; i++) {
//             largeList.add(String.valueOf(i));
//         }
//         return Stream.of(Arguments.of("A list containing duplicate profile names should be returned unchanged, preserving duplicates and order.", List.of("dev", "dev", "test"), List.of("dev", "dev", "test")), Arguments.of("A list that includes a null element should be returned as‑is; the interceptor does not filter or reject null entries.", listWithNull, listWithNull), Arguments.of("An empty string is a valid profile identifier; the returned list must contain the empty string in the original position.", List.of("", "dev"), List.of("", "dev")), Arguments.of("Profiles with special characters should be preserved exactly; no transformation or sanitisation is performed by getProfiles().", List.of("dev!@#", "test$%^", "prod&*()"), List.of("dev!@#", "test$%^", "prod&*()")), Arguments.of("A large list (100 entries) should be returned unchanged, confirming that the method handles long collections without truncation or reordering.", largeList, largeList), Arguments.of("When the interceptor is constructed with an unmodifiable list wrapper, getProfiles() must still return the exact same object reference.", Collections.unmodifiableList(Arrays.asList("dev", "test")), "sameReference"), Arguments.of("Because the underlying list is unmodifiable, any attempt to modify the list returned by getProfiles() (e.g., add a new element) should throw UnsupportedOperationException.", Collections.unmodifiableList(Arrays.asList("dev", "test")), "UnsupportedOperationException"));
//     }

//     private static Stream<Arguments> immutableListExceptionsProvider() {
//         return Stream.of(Arguments.of("When the interceptor is constructed with an immutable list created via List.of, any attempt to modify the list returned by getProfiles() (e.g., add a new element) must throw UnsupportedOperationException.", List.of("dev", "test")), Arguments.of("When the interceptor is constructed with Collections.emptyList() (which is immutable), modifying the list returned by getProfiles() should result in UnsupportedOperationException.", Collections.emptyList()));
//     }

    /**
     * Returns the list of profiles held by this interceptor.
     *
     * @return the internal list (the same reference that was supplied to the constructor)
     */
    public List<String> getProfiles() {
        return profiles;
    }

    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        // Stub implementation – not required for the current test suite
        return null;
    }

//     @Test
//     void getProfilesFromStringConstructor_shouldReverseCommaSeparatedValues() {
//         // The string constructor splits on commas (via convertProfile) and reverses the order.
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("prod,kubernetes");
//         List<String> profiles = interceptor.getProfiles();
//         // Expected order is reversed: ["kubernetes", "prod"]
//         assertEquals(List.of("kubernetes", "prod"), profiles, "Profiles should be split on commas and reversed");
//     }

//     @Test
//     void getProfilesFromListConstructor_shouldReverseProvidedList() {
//         List<String> original = List.of("first", "second", "third");
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
//         List<String> profiles = interceptor.getProfiles();
//         // The constructor creates a copy and reverses it.
//         assertEquals(List.of("third", "second", "first"), profiles, "Profiles list should be a reversed copy of the supplied list");
//     }

//     @Test
//     void getProfilesFromListConstructor_originalListModificationShouldNotAffectInterceptor() {
//         List<String> mutable = new ArrayList<>();
//         mutable.add("alpha");
//         mutable.add("beta");
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(mutable);
//         // Mutate the original list after construction
//         mutable.add("gamma");
//         List<String> profiles = interceptor.getProfiles();
//         // The interceptor must not see the newly added element.
//         assertFalse(profiles.contains("gamma"), "Interceptor's internal list must be independent of the original mutable list");
//         // Verify the expected reversed order of the original two elements.
//         assertEquals(List.of("beta", "alpha"), profiles);
//     }

//     @Test
//     void getProfilesFromStringConstructor_nullArgumentShouldYieldEmptyList() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
//         List<String> profiles = interceptor.getProfiles();
//         assertNotNull(profiles, "Returned list must never be null");
//         assertTrue(profiles.isEmpty(), "Null profile string should result in an empty profiles list");
//     }

//     @Test
//     void getProfilesReturnedListIsModifiableAndReflectsChanges() {
//         // The API returns the internal list directly, so modifications are reflected.
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("one", "two"));
//         List<String> profiles = interceptor.getProfiles();
//         // The list returned is mutable (ArrayList) – we can add a new element.
//         profiles.add("three");
//         // The interceptor should now report the added element as part of its state.
//         assertTrue(interceptor.getProfiles().contains("three"), "Modifying the returned list should affect the interceptor's internal state");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => description={0}")
//     @MethodSource("basicProfilesProvider")
//     @DisplayName("Basic getProfiles() scenarios")
//     void basicGetProfilesTests(String description, List<String> supplied, List<String> expected) {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(supplied);
//         List<String> actual = interceptor.getProfiles();
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     @DisplayName("Reference equality test for sameReference case")
//     void sameReferenceTest() {
//         List<String> supplied = List.of("dev", "test");
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(supplied);
//         List<String> returned = interceptor.getProfiles();
//         // Verify that the returned list is the exact same object.
//         assertSame(supplied, returned, "Returned list must be the same reference as the supplied list");
//         // Since List.of returns an immutable list, we first wrap it into a mutable list for this specific check.
//         List<String> mutable = new ArrayList<>(supplied);
//         ProfileConfigSourceInterceptor mutableInterceptor = new ProfileConfigSourceInterceptor(mutable);
//         List<String> mutableReturned = mutableInterceptor.getProfiles();
//         mutableReturned.add("extra");
//         assertTrue(mutableInterceptor.getProfiles().contains("extra"), "Modification of the returned mutable list must be reflected in the interceptor");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("additionalEdgeCasesProvider")
//     @DisplayName("Additional edge‑case scenarios")
//     void additionalEdgeCasesTests(String description, List<String> supplied, Object expected) {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(supplied);
//         List<String> actual = interceptor.getProfiles();
//         if ("sameReference".equals(expected)) {
//             // Verify reference equality
//             assertSame(supplied, actual, description);
//         } else if ("UnsupportedOperationException".equals(expected)) {
//             // The returned list should be immutable – any mutating operation must throw.
//             assertThrows(UnsupportedOperationException.class, () -> actual.add("shouldFail"), description);
//         } else {
//             // Normal equality check
//             @SuppressWarnings("unchecked")
//             List<String> expectedList = (List<String>) expected;
//             assertEquals(expectedList, actual, description);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("immutableListExceptionsProvider")
//     @DisplayName("Immutable list exception scenarios")
//     void immutableListExceptionsTests(String description, List<String> supplied) {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(supplied);
//         List<String> actual = interceptor.getProfiles();
//         // Any mutating operation must throw UnsupportedOperationException
//         assertThrows(UnsupportedOperationException.class, () -> actual.add("new"), description);
//     }
}