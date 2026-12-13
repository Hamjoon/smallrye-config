package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getProfiles_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getProfiles_ShouldReturnEmptyListInitially() {
        List<String> profiles = builder.getProfiles();
        assertNotNull(profiles, "The profiles list should never be null");
        assertTrue(profiles.isEmpty(), "The profiles list should be empty before any profile is added");
    }

    @Test
    void getProfiles_ShouldContainProfileAddedViaWithProfile() {
        builder.withProfile("dev");
        List<String> profiles = builder.getProfiles();
        assertEquals(1, profiles.size(), "Exactly one profile should be present");
        assertEquals("dev", profiles.get(0), "The profile added via withProfile should be present");
    }

    @Test
    void getProfiles_ShouldContainAllProfilesAddedViaWithProfilesInOrder() {
        List<String> expected = List.of("dev", "test", "prod");
        // withProfiles expects a mutable list; we give it a new ArrayList copy.
        builder.withProfiles(new ArrayList<>(expected));
        List<String> actual = builder.getProfiles();
        assertEquals(expected, actual, "Profiles added via withProfiles should be returned in the same order");
    }

    @Test
    void getProfiles_ShouldReturnMutableReference() {
        // Obtain the internal list reference
        List<String> profilesRef = builder.getProfiles();
        // Mutate it directly
        profilesRef.add("extra");
        // The builder should now reflect the change because the same list instance is exposed
        List<String> profilesAfterMutation = builder.getProfiles();
        assertEquals(1, profilesAfterMutation.size(), "The list should contain the element added directly");
        assertEquals("extra", profilesAfterMutation.get(0), "The directly added element should be present");
    }

    @Test
    void getProfiles_ShouldReflectMultipleMutations() {
        // Add a profile via the builder API
        builder.withProfile("first");
        // Directly mutate the returned list
        List<String> profiles = builder.getProfiles();
        profiles.add("second");
        // Verify both entries are present and in the expected order
        List<String> expected = List.of("first", "second");
        assertEquals(expected, builder.getProfiles(), "Both API‑added and directly added profiles should be present");
    }

    @Test
    void getProfiles_ShouldContainCombinedProfileAdditions() {
        builder.withProfile("dev");
        builder.withProfiles(new ArrayList<>(List.of("test", "prod")));
        List<String> expected = List.of("dev", "test", "prod");
        assertEquals(expected, builder.getProfiles(), "Combined calls to withProfile and withProfiles must preserve insertion order");
    }

    @Test
    void getProfiles_ShouldReturnSameInstanceOnRepeatedCalls() {
        List<String> firstCall = builder.getProfiles();
        List<String> secondCall = builder.getProfiles();
        assertSame(firstCall, secondCall, "Multiple calls to getProfiles() must return the exact same List instance");
    }

    @Test
    void getProfiles_LiveListReflectsLaterAdditions() {
        builder.withProfile("base");
        // capture after first addition
        List<String> liveList = builder.getProfiles();
        // Add another profile later via the builder API
        builder.withProfile("later");
        // The previously captured list must now contain the new entry
        List<String> expected = List.of("base", "later");
        assertEquals(expected, liveList, "The live list should reflect later additions made through the builder");
    }

    @Test
    void getProfiles_ShouldAllowDuplicateProfiles() {
        builder.withProfile("dev");
        // duplicate
        builder.withProfile("dev");
        List<String> expected = List.of("dev", "dev");
        assertEquals(expected, builder.getProfiles(), "Duplicate profile values must be stored preserving insertion order");
    }

    @Test
    void getProfiles_ShouldThrowWhenNullProfileAdded() {
        assertThrows(NullPointerException.class, () -> builder.withProfile(null), "Adding a null profile should throw NullPointerException (or IllegalArgumentException)");
    }

    @Test
    void getProfiles_ShouldAcceptEmptyStringProfile() {
        builder.withProfile("");
        List<String> expected = List.of("");
        assertEquals(expected, builder.getProfiles(), "An empty string is a valid profile value and must be stored");
    }

    @Test
    void getProfiles_WithEmptyProfilesListLeavesBuilderEmpty() {
        builder.withProfiles(Collections.emptyList());
        assertTrue(builder.getProfiles().isEmpty(), "Providing an empty list to withProfiles must leave the internal profiles list unchanged (still empty)");
    }

    @Test
    void getProfiles_MultipleWithProfilesCallsAppendInOrder() {
        builder.withProfiles(new ArrayList<>(List.of("alpha", "beta")));
        builder.withProfiles(new ArrayList<>(List.of("gamma")));
        List<String> expected = List.of("alpha", "beta", "gamma");
        assertEquals(expected, builder.getProfiles(), "Calling withProfiles twice should append the profiles from the second call after those from the first call");
    }

    @Test
    void getProfiles_WithProfilesDoesNotRetainExternalReference() {
        // External mutable list
        List<String> external = new ArrayList<>(Arrays.asList("one", "two"));
        builder.withProfiles(external);
        // Mutate external list after the call
        external.add("three");
        // Builder must have captured only the original elements
        List<String> expected = List.of("one", "two");
        assertEquals(expected, builder.getProfiles(), "Builder should not retain a reference to the list passed to withProfiles; external mutations must not affect it");
    }

    @Test
    void combinedScenario_AddProfileThenWithProfiles() {
        // Equivalent to the "Combined profile additions" group
        builder.withProfile("dev");
        builder.withProfiles(new ArrayList<>(List.of("test", "prod")));
        List<String> expected = List.of("dev", "test", "prod");
        assertEquals(expected, builder.getProfiles(), "Combined calls to withProfile and withProfiles must preserve insertion order");
    }

    @Test
    void combinedScenario_DirectMutationAfterWithProfile() {
        // Mirrors "Direct mutation of returned list" group
        builder.withProfile("base");
        List<String> profiles = builder.getProfiles();
        profiles.add("extra");
        List<String> expected = List.of("base", "extra");
        assertEquals(expected, builder.getProfiles(), "Direct mutation of the list returned by getProfiles() must affect the builder's internal state");
    }

    @Test
    void combinedScenario_DuplicateProfileAddition() {
        // Mirrors "Duplicate profile addition" group
        builder.withProfile("dev");
        builder.withProfile("dev");
        List<String> expected = List.of("dev", "dev");
        assertEquals(expected, builder.getProfiles(), "Duplicate profile entries must be stored");
    }
}
