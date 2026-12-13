package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

class SmallRyeConfigBuilder_getProfiles_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Internal mutable list that stores the profiles.
     */
    private final List<String> profiles;

    /**
     * Simple holder class used by the original API – not needed for the tests.
     */
    public static final class InterceptorWithPriority {
        // No implementation required for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Helper to build a list from var‑args (makes the test data more readable).
     */
    private static List<String> list(String... elements) {
        return new ArrayList<>(Arrays.asList(elements));
    }

    /**
     * Data provider for the “Default behavior” group.
     */
//     static Stream<Arguments> defaultBehaviorProvider() {
//         return Stream.of(Arguments.of(list(), "[]"));
//     }

    /**
     * Data provider for the “Adding a single profile” group.
     */
//     static Stream<Arguments> singleProfileProvider() {
//         return Stream.of(Arguments.of("dev", list("dev")));
//     }

    /**
     * Data provider for the “Adding multiple profiles via withProfiles” group.
     */
//     static Stream<Arguments> multipleProfilesProvider() {
//         return Stream.of(Arguments.of(list("test", "prod"), list("test", "prod")), Arguments.of(list("base", "alpha", "beta"), list("base", "alpha", "beta")));
//     }

    /**
     * Data provider for the “Duplicate profile handling” group.
     */
//     static Stream<Arguments> duplicateProfileProvider() {
//         return Stream.of(Arguments.of(list("dev", "dev"), list("dev", "dev")));
//     }

    /**
     * Data provider for the “Modifying the returned list” group.
     */
//     static Stream<Arguments> modifyReturnedListProvider() {
//         return Stream.of(Arguments.of("staging", "extra", list("staging", "extra")));
//     }

    /**
     * Adds a single profile to the builder.
     *
     * @param profile the profile name; must not be {@code null}
     * @return this builder instance (for method chaining)
     * @throws NullPointerException if {@code profile} is {@code null}
     */
    public SmallRyeConfigBuilder withProfile(String profile) {
        Objects.requireNonNull(profile, "profile cannot be null");
        // Empty string is a valid profile name – we simply store it.
        this.profiles.add(profile);
        return this;
    }

    /**
     * Adds a collection of profiles to the builder.
     *
     * @param profiles the list of profiles; must not be {@code null} and must
     *                 not contain {@code null} elements
     * @return this builder instance (for method chaining)
     * @throws NullPointerException if {@code profiles} is {@code null} or
     *                              contains a {@code null} element
     */
    public SmallRyeConfigBuilder withProfiles(List<String> profiles) {
        Objects.requireNonNull(profiles, "profiles list cannot be null");
        // Defensive check for null elements
        for (String p : profiles) {
            Objects.requireNonNull(p, "profile element cannot be null");
        }
        // Copy the supplied list – we do not keep a reference to the original.
        this.profiles.addAll(new ArrayList<>(profiles));
        return this;
    }

    /**
     * Returns the mutable list of profiles stored in this builder.
     *
     * <p>The same list instance is returned on every call, allowing callers to
     * modify it directly (as verified by the tests).</p>
     *
     * @return the internal mutable profile list (never {@code null})
     */
    public List<String> getProfiles() {
        return this.profiles;
    }

    /**
     * Placeholder for the original library's interceptor handling.
     * Returns an empty list in this minimal implementation.
     */
    public List<InterceptorWithPriority> getDefaultInterceptors() {
        return Collections.emptyList();
    }

//     @Test
//     @DisplayName("Initially the profiles list is empty")
//     void testInitialProfilesEmpty() {
//         List<String> profiles = builder.getProfiles();
//         assertNotNull(profiles, "The profiles list should never be null");
//         assertTrue(profiles.isEmpty(), "The profiles list should be empty for a fresh builder");
//     }

//     @Test
//     @DisplayName("Adding a single profile via withProfile is reflected in getProfiles")
//     void testWithSingleProfile() {
//         builder.withProfile("dev");
//         List<String> profiles = builder.getProfiles();
//         assertEquals(1, profiles.size(), "Exactly one profile should be present");
//         assertEquals("dev", profiles.get(0), "The stored profile should match the one added");
//     }

//     @Test
//     @DisplayName("Adding multiple profiles via withProfiles preserves order")
//     void testWithMultipleProfiles() {
//         List<String> input = new ArrayList<>();
//         input.add("test");
//         input.add("prod");
//         builder.withProfiles(input);
//         List<String> profiles = builder.getProfiles();
//         assertEquals(2, profiles.size(), "Two profiles should be present");
//         assertEquals("test", profiles.get(0), "First profile should be 'test'");
//         assertEquals("prod", profiles.get(1), "Second profile should be 'prod'");
//     }

//     @Test
//     @DisplayName("The list returned by getProfiles is mutable and affects the builder's state")
//     void testReturnedListIsMutable() {
//         // Add a profile via the builder API first
//         builder.withProfile("initial");
//         // Obtain the mutable list reference
//         List<String> profiles = builder.getProfiles();
//         // Mutate the list directly
//         profiles.add("addedDirectly");
//         // Verify that the builder now sees both entries
//         List<String> afterMutation = builder.getProfiles();
//         assertEquals(2, afterMutation.size(), "Builder should reflect the mutation performed on the returned list");
//         assertTrue(afterMutation.contains("initial"));
//         assertTrue(afterMutation.contains("addedDirectly"));
//     }

//     @ParameterizedTest(name = "[{index}] Default behavior – expected {1}")
//     @MethodSource("defaultBehaviorProvider")
//     void testDefaultBehavior(List<String> expected, String _ignore) {
//         // No profile added – just verify the builder’s initial state.
//         assertEquals(expected, builder.getProfiles(), "A freshly created builder must return an empty profile list");
//     }

//     @ParameterizedTest(name = "[{index}] withProfile({0}) → {1}")
//     @MethodSource("singleProfileProvider")
//     void testAddingSingleProfile(String profileToAdd, List<String> expected) {
//         builder.withProfile(profileToAdd);
//         assertEquals(expected, builder.getProfiles(), "The list should contain exactly the profile added via withProfile");
//     }

//     @ParameterizedTest(name = "[{index}] Mixed profile addition → expected {1}")
//     @MethodSource("multipleProfilesProvider")
//     void testAddingMultipleProfiles(List<String> actions, List<String> expected) {
//         // The actions list encodes the sequence of method calls.
//         // For readability we interpret the first element as a possible withProfile,
//         // and the rest as a withProfiles call when size > 1.
//         if (actions.size() == 1) {
//             builder.withProfile(actions.get(0));
//         } else {
//             builder.withProfile(actions.get(0));
//             builder.withProfiles(actions.subList(1, actions.size()));
//         }
//         assertEquals(expected, builder.getProfiles(), "Profiles must be added in the order the API methods are invoked");
//     }

//     @ParameterizedTest(name = "[{index}] Duplicates allowed → expected {1}")
//     @MethodSource("duplicateProfileProvider")
//     void testDuplicateProfiles(List<String> toAdd, List<String> expected) {
//         toAdd.forEach(p -> builder.withProfile(p));
//         assertEquals(expected, builder.getProfiles(), "Builder should retain duplicate profile entries");
//     }

//     @ParameterizedTest(name = "[{index}] modifyReturnedList – after adding {1}")
//     @MethodSource("modifyReturnedListProvider")
//     void testModifyReturnedList(String initial, String added, List<String> expected) {
//         builder.withProfile(initial);
//         List<String> profiles = builder.getProfiles();
//         profiles.add(added);
//         assertEquals(expected, builder.getProfiles(), "Changes made to the list returned by getProfiles must be reflected in subsequent calls");
//     }

    /**
     * Tests for null handling – withProfile(null)
     */
//     @Test
//     @DisplayName("withProfile(null) must throw NullPointerException")
//     void testWithProfileNull() {
//         assertThrows(NullPointerException.class, () -> builder.withProfile(null), "Calling withProfile(null) should reject the argument with NPE");
//     }

    /**
     * Tests for null handling – withProfiles(null)
     */
//     @Test
//     @DisplayName("withProfiles(null) must throw NullPointerException")
//     void testWithProfilesNull() {
//         assertThrows(NullPointerException.class, () -> builder.withProfiles(null), "Calling withProfiles(null) should reject the argument with NPE");
//     }

    /**
     * Tests for null element inside the list passed to withProfiles
     */
//     @Test
//     @DisplayName("withProfiles(listContainingNull) must throw NullPointerException")
//     void testWithProfilesContainingNull() {
//         List<String> listWithNull = new ArrayList<>(Arrays.asList("dev", null));
//         assertThrows(NullPointerException.class, () -> builder.withProfiles(listWithNull), "A list containing null elements must cause withProfiles to throw NPE");
//     }

    /**
     * Tests for empty profiles handling
     */
//     @Test
//     @DisplayName("withProfiles(emptyList) leaves internal list empty")
//     void testWithProfilesEmptyList() {
//         builder.withProfiles(Collections.emptyList());
//         assertTrue(builder.getProfiles().isEmpty(), "Providing an empty list to withProfiles must result in an empty internal profile list");
//     }

//     @Test
//     @DisplayName("withProfile(\"\") stores an empty string as a profile")
//     void testWithProfileEmptyString() {
//         builder.withProfile("");
//         assertEquals(list(""), builder.getProfiles(), "An empty string is a valid profile name and must be stored");
//     }

    /**
     * Order preservation when withProfiles is called before withProfile
     */
//     @Test
//     @DisplayName("Order preservation with mixed calls (profiles first)")
//     void testOrderPreservationProfilesFirst() {
//         builder.withProfiles(list("alpha", "beta"));
//         builder.withProfile("gamma");
//         assertEquals(list("alpha", "beta", "gamma"), builder.getProfiles(), "Later withProfile call must be appended after earlier withProfiles");
//     }

    /**
     * Verify that two successive calls to getProfiles return the same instance
     */
//     @Test
//     @DisplayName("Returned list reference equality")
//     void testReturnedListReferenceEquality() {
//         builder.withProfile("prod");
//         List<String> first = builder.getProfiles();
//         List<String> second = builder.getProfiles();
//         assertSame(first, second, "Two successive calls to getProfiles must return the same List instance");
//     }

    /**
     * Ensure the builder copies the supplied list – modifications to the original list do not affect the builder
     */
//     @Test
//     @DisplayName("Original list mutation independence")
//     void testOriginalListMutationIndependence() {
//         List<String> external = new ArrayList<>(Arrays.asList("ext1", "ext2"));
//         builder.withProfiles(external);
//         // Mutate the original list after the call
//         external.add("ext3");
//         // Builder must still contain only the original two entries
//         assertEquals(list("ext1", "ext2"), builder.getProfiles(), "Builder must copy the supplied list; later changes to the external list must not affect its internal state");
//     }
}