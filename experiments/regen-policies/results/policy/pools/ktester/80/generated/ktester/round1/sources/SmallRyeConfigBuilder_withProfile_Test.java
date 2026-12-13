package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfile_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

    /**
     * Supplies a variety of profile strings together with the list of
     * profiles that {@link SmallRyeConfigBuilder#withProfile(String)} is
     * expected to produce after the internal {@code convertProfile} call.
     */
    static Stream<Arguments> profileProvider() {
        return Stream.of(// null / empty → no profiles
        Arguments.of(null, Collections.emptyList()), Arguments.of("", Collections.emptyList()), // simple and comma‑separated values
        Arguments.of("dev", List.of("dev")), Arguments.of("dev,prod", List.of("dev", "prod")), // whitespace around tokens must be trimmed
        Arguments.of(" dev , prod ", List.of("dev", "prod")), Arguments.of(" \tdev\n , \r\nprod \t ", List.of("dev", "prod")), // duplicate entries are preserved
        Arguments.of("dev,dev", List.of("dev", "dev")), // leading / trailing commas generate empty tokens that are ignored
        Arguments.of(",dev,prod,", List.of("dev", "prod")), // consecutive commas generate empty tokens that are ignored
        Arguments.of("dev,,test", List.of("dev", "test")), // a single profile after previous calls – also checks interceptor call
        Arguments.of("prod", List.of("prod")), // Unicode characters must be kept as‑is
        Arguments.of("dév,prød", List.of("dév", "prød")), // a string consisting only of commas yields no profiles
        Arguments.of(",,,", Collections.emptyList()));
    }

    @Test
    void withProfileAddsConvertedProfilesToList() {
        // given
        String profileString = "dev, test ,prod";
        // when
        builder.withProfile(profileString);
        // then
        List<String> profiles = builder.getProfiles();
        assertEquals(3, profiles.size(), "Expected three profiles after conversion");
        assertEquals("dev", profiles.get(0));
        assertEquals("test", profiles.get(1));
        assertEquals("prod", profiles.get(2));
    }

    @Test
    void withProfileInvokesAddDefaultInterceptors() {
        // given
        SmallRyeConfigBuilder spyBuilder = Mockito.spy(new SmallRyeConfigBuilder());
        // when
        spyBuilder.withProfile("myprofile");
        // then
        verify(spyBuilder, times(1)).addDefaultInterceptors();
        // also verify the profile was added
        List<String> profiles = spyBuilder.getProfiles();
        assertEquals(1, profiles.size());
        assertEquals("myprofile", profiles.get(0));
    }

    @ParameterizedTest(name = "[{index}] profile=\"{0}\"")
    @MethodSource("profileProvider")
    void withProfileProcessesInputCorrectly(String profile, List<String> expected) {
        // Use a spy so we can verify that the interceptor‑adding hook is invoked.
        SmallRyeConfigBuilder spyBuilder = Mockito.spy(new SmallRyeConfigBuilder());
        // The method should return the same builder instance.
        SmallRyeConfigBuilder returned = spyBuilder.withProfile(profile);
        assertSame(spyBuilder, returned, "withProfile must return the builder itself");
        // The hook that adds default interceptors must be called exactly once per invocation.
        verify(spyBuilder, times(1)).addDefaultInterceptors();
        // The internal profile list must match the expected conversion result.
        List<String> actual = spyBuilder.getProfiles();
        assertEquals(expected, actual, "Converted profile list does not match expectation");
    }

    // -----------------------------------------------------------------
    @Test
    void withProfileCumulativeAddsProfilesInOrder() {
        // Spy the builder so we can count interceptor invocations.
        SmallRyeConfigBuilder spyBuilder = Mockito.spy(new SmallRyeConfigBuilder());
        // First call adds a single profile.
        spyBuilder.withProfile("dev");
        // Second call adds two more profiles.
        spyBuilder.withProfile("test,prod");
        // Interceptor hook must have been called twice (once per call).
        verify(spyBuilder, times(2)).addDefaultInterceptors();
        // The final list must preserve the order of insertion.
        List<String> expected = List.of("dev", "test", "prod");
        assertEquals(expected, spyBuilder.getProfiles(), "Profiles should be cumulative and retain insertion order");
    }

    // -----------------------------------------------------------------
    @Test
    void withProfileCallsInterceptorEvenWhenInputIsNullOrEmpty() {
        SmallRyeConfigBuilder spyBuilder = Mockito.spy(new SmallRyeConfigBuilder());
        // Null input
        spyBuilder.withProfile(null);
        // Empty string input
        spyBuilder.withProfile("");
        // Two invocations → two calls to the interceptor‑adding method.
        verify(spyBuilder, times(2)).addDefaultInterceptors();
        // No profiles should have been added.
        assertTrue(spyBuilder.getProfiles().isEmpty(), "No profiles should be stored when the input is null or empty");
    }
}
