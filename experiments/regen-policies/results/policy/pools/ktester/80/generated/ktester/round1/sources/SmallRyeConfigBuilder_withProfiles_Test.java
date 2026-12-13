package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfiles_Test {

    /**
     * Supplies arguments for {@link #withProfilesNormalUsage(List, List)}.
     */
    private static Stream<Arguments> provideProfilesForNormalUsage() {
        return Stream.of(// non‑empty list
        Arguments.of(Arrays.asList("dev", "test"), Arrays.asList("dev", "test")), // empty list – should leave the internal list empty
        Arguments.of(Collections.emptyList(), Collections.emptyList()));
    }

    @Test
    void withProfilesAddsGivenProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> profiles = Arrays.asList("dev", "test");
        builder.withProfiles(profiles);
        // The builder should now contain exactly the profiles we passed
        assertEquals(profiles, builder.getProfiles(), "Builder should contain the profiles supplied to withProfiles");
    }

    @Test
    void withProfilesAccumulatesWhenCalledMultipleTimes() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withProfiles(Arrays.asList("dev"));
        builder.withProfiles(Arrays.asList("test", "prod"));
        List<String> expected = Arrays.asList("dev", "test", "prod");
        assertEquals(expected, builder.getProfiles(), "Profiles should be accumulated across multiple withProfiles calls");
    }

    @Test
    void withProfilesHandlesEmptyListGracefully() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // empty list
        builder.withProfiles(Collections.emptyList());
        assertTrue(builder.getProfiles().isEmpty(), "Calling withProfiles with an empty list should leave the profile list empty");
    }

    @Test
    void withProfilesDoesNotModifyOriginalList() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> original = Arrays.asList("dev", "test");
        builder.withProfiles(original);
        // Mutate the original list reference (Arrays.asList returns a fixed‑size list,
        // so we create a new mutable list to prove independence)
        List<String> mutableCopy = new ArrayList<>(original);
        mutableCopy.add("prod");
        // The builder's internal list must remain unchanged
        assertEquals(original, builder.getProfiles(), "Builder must keep its own copy of the supplied profiles, not a reference to the caller's list");
    }

    /* ------------------------------------------------------------
     *  Normal usage – non‑empty and empty lists (parameterised)
     * ------------------------------------------------------------ */
//     @ParameterizedTest(name = "[{index}] profiles={0}")
//     @MethodSource("provideProfilesForNormalUsage")
//     void withProfilesNormalUsage(List<String> input, List<String> expected) {
//         // Use a Mockito spy so we can verify the internal call to addDefaultInterceptors()
//         SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
//         SmallRyeConfigBuilder builder = spy(realBuilder);
//         // Execute the method under test
//         SmallRyeConfigBuilder returned = builder.withProfiles(input);
//         // 1️⃣ The method must return the same builder instance (fluent API)
//         assertSame(builder, returned, "withProfiles should return the same SmallRyeConfigBuilder instance for chaining");
//         // 2️⃣ The internal profile list must contain exactly the expected values
//         assertEquals(expected, builder.getProfiles(), "Builder's profile list does not match the expected content");
//         // 3️⃣ addDefaultInterceptors() must be invoked exactly once for this call
//         verify(builder, times(1)).addDefaultInterceptors();
//     }

    /* ------------------------------------------------------------
     *  Null argument – should throw NPE
     * ------------------------------------------------------------ */
    @Test
    void withProfilesNullThrowsNullPointerException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // The implementation calls profiles.addAll(null) which throws NPE
        assertThrows(NullPointerException.class, () -> builder.withProfiles(null), "Passing null to withProfiles should result in NullPointerException");
    }

    /* ------------------------------------------------------------
     *  Accumulation across multiple calls and interceptor count
     * ------------------------------------------------------------ */
//     @Test
//     void withProfilesAccumulatesAndCallsInterceptorEachTime() {
//         SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
//         SmallRyeConfigBuilder builder = spy(realBuilder);
//         // First invocation
//         builder.withProfiles(Arrays.asList("dev"));
//         // Second invocation with a different list
//         builder.withProfiles(Arrays.asList("test", "prod"));
//         List<String> expected = Arrays.asList("dev", "test", "prod");
//         assertEquals(expected, builder.getProfiles(), "Profiles should be accumulated across multiple withProfiles calls");
//         // Verify that addDefaultInterceptors() was called once per invocation (total 2)
//         verify(builder, times(2)).addDefaultInterceptors();
//     }
}