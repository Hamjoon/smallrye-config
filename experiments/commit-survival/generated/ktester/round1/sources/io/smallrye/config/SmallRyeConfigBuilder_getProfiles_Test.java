package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_getProfiles_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // default constructor
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        builder = null;
    }

    /**
     * Supplies the arguments for {@link #testNullArgumentThrowsNullPointerException}.
     *
     * @return a stream of {@link Arguments} where the first element is the method name
     *         and the second element is the null argument to pass.
     */
    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of("withProfile", null), Arguments.of("withProfiles", null));
    }

    @Test
    void testInitialProfilesIsEmpty() {
        List<String> profiles = builder.getProfiles();
        assertNotNull(profiles, "The profiles list should never be null");
        assertTrue(profiles.isEmpty(), "A newly created builder should have no profiles");
    }

    @Test
    void testWithProfileAddsSingleProfile() {
        builder.withProfile("dev");
        List<String> profiles = builder.getProfiles();
        assertEquals(1, profiles.size(), "There should be exactly one profile after withProfile");
        assertEquals("dev", profiles.get(0), "The profile added should be 'dev'");
    }

    @Test
    void testWithProfilesAddsMultipleProfilesInOrder() {
        List<String> toAdd = new ArrayList<>();
        toAdd.add("dev");
        toAdd.add("test");
        toAdd.add("prod");
        builder.withProfiles(toAdd);
        List<String> profiles = builder.getProfiles();
        assertEquals(toAdd.size(), profiles.size(), "The number of profiles should match the added list");
        assertIterableEquals(toAdd, profiles, "The order of profiles should be preserved");
    }

    @Test
    void testReturnedListIsMutableAndAffectsBuilder() {
        List<String> profiles = builder.getProfiles();
        // mutate the returned list directly
        profiles.add("runtime");
        // The builder should now reflect the mutation because getProfiles returns the internal list.
        assertEquals(1, builder.getProfiles().size(), "Builder should see the mutation made on the returned list");
        assertEquals("runtime", builder.getProfiles().get(0), "The mutated profile should be present in the builder");
    }

    @Test
    void testOrderPreservationWithSuccessiveWithProfileCalls() {
        // Two successive calls must keep insertion order.
        builder.withProfile("first");
        builder.withProfile("second");
        List<String> profiles = builder.getProfiles();
        assertEquals(List.of("first", "second"), profiles, "Successive withProfile calls must preserve insertion order");
    }

    /**
     * Verify that the list returned by {@code getProfiles()} is the exact internal
     * list (i.e., the same object). Mutating the returned reference must affect the
     * builder directly.
     */
    @Test
    void testReturnedListIsSameInstance() {
        List<String> firstCall = builder.getProfiles();
        List<String> secondCall = builder.getProfiles();
        assertSame(firstCall, secondCall, "Multiple calls to getProfiles() should return the same mutable list instance");
        // Mutate via the first reference and ensure the second sees the change.
        firstCall.add("shared");
        assertEquals(1, secondCall.size(), "Mutating the list obtained from the first call must be visible via the second call");
        assertEquals("shared", secondCall.get(0));
    }

    /**
     * Parameterized test that checks both {@code withProfile} and {@code withProfiles}
     * reject {@code null} arguments by throwing {@link NullPointerException}.
     */
    @ParameterizedTest(name = "{index}: {0} throws NPE")
    @MethodSource("nullArgumentProvider")
    void testNullArgumentThrowsNullPointerException(String methodName, Object argument) {
        if ("withProfile".equals(methodName)) {
            assertThrows(NullPointerException.class, () -> builder.withProfile((String) argument), "withProfile(null) must throw NullPointerException");
        } else if ("withProfiles".equals(methodName)) {
            assertThrows(NullPointerException.class, () -> builder.withProfiles((List<String>) argument), "withProfiles(null) must throw NullPointerException");
        } else {
            fail("Unsupported method name: " + methodName);
        }
    }
}
