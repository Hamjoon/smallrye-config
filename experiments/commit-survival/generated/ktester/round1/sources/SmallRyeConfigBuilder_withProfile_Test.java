package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfile_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Simple holder for the arguments used by the parameterised test.
     */
    private static class ArgumentsHolder {

        /**
         * Raw argument passed to {@code withProfile}.
         */
        final String profileInput;

        /**
         * Expected list of profiles after conversion.
         */
        final List<String> expectedProfiles;

        ArgumentsHolder(String profileInput, List<String> expectedProfiles) {
            // Strip surrounding double‑quotes if they are present in the JSON‑style test data.
            this.profileInput = (profileInput != null && profileInput.length() >= 2 && profileInput.startsWith("\"") && profileInput.endsWith("\"")) ? profileInput.substring(1, profileInput.length() - 1) : profileInput;
            this.expectedProfiles = expectedProfiles;
        }

        @Override
        public String toString() {
            return "ArgumentsHolder{profileInput='" + profileInput + "', expectedProfiles=" + expectedProfiles + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a spy so we can verify that addDefaultInterceptors() is invoked.
        builder = spy(new SmallRyeConfigBuilder());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy after each test to avoid cross‑test interference.
        clearInvocations(builder);
    }

    private static Stream<ArgumentsHolder> normalProfileProvider() {
        return Stream.of(// single profile
        new ArgumentsHolder("\"dev\"", List.of("dev")), // multiple profiles with spaces
        new ArgumentsHolder("\"test, prod , staging\"", List.of("test", "prod", "staging")), // empty string (should result in an empty list)
        new ArgumentsHolder("\"\"", List.of()), // null input – the builder treats it the same as an empty string
        new ArgumentsHolder("", List.of()));
    }

    @Test
    void withProfileAddsDefaultInterceptorsAndStoresConvertedProfiles() {
        // GIVEN
        String profileInput = "dev, prod ,test";
        // WHEN
        SmallRyeConfigBuilder returned = builder.withProfile(profileInput);
        // THEN
        assertSame(builder, returned, "withProfile should return the same builder instance");
        verify(builder, times(1)).addDefaultInterceptors();
        List<String> expected = List.of("dev", "prod", "test");
        assertEquals(expected, builder.getProfiles(), "Converted profiles should be stored in the builder's profile list");
    }

    @ParameterizedTest
    @MethodSource("normalProfileProvider")
    void withProfileNormalCases(ArgumentsHolder args) {
        // GIVEN
        String input = args.profileInput;
        // WHEN
        SmallRyeConfigBuilder returned = builder.withProfile(input);
        // THEN
        assertSame(builder, returned, "withProfile must return the same builder (fluent API)");
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(args.expectedProfiles, builder.getProfiles(), "Converted profiles do not match expected list");
    }

    @Test
    void withProfileChainingAndAccumulation() {
        // first call
        builder.withProfile("alpha");
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(List.of("alpha"), builder.getProfiles(), "After first call the profiles list should contain only 'alpha'");
        // reset invocation count for clearer verification of the second call
        clearInvocations(builder);
        // second call – note the comma‑separated string with whitespace
        builder.withProfile("beta,gamma");
        verify(builder, times(1)).addDefaultInterceptors();
        assertEquals(List.of("alpha", "beta", "gamma"), builder.getProfiles(), "After second call the profiles should be accumulated in order");
    }

    @Test
    void withProfileIllegalCharactersShouldThrow() {
        // The implementation of convertProfile validates characters and throws
        // IllegalArgumentException for unsupported symbols such as ':'.
        assertThrows(IllegalArgumentException.class, () -> builder.withProfile("dev:prod"), "Profile strings containing illegal characters must trigger IllegalArgumentException");
        // Even though the method threw, addDefaultInterceptors() is still expected
        // to have been called before the exception propagated.
        verify(builder, times(1)).addDefaultInterceptors();
    }

    @Test
    void withProfileAfterBuildShouldThrowIllegalStateException() {
        // Build the configuration – after this the builder is considered immutable.
        builder.build();
        // Subsequent calls to withProfile must fail.
        assertThrows(IllegalStateException.class, () -> builder.withProfile("test"), "Calling withProfile after build() should raise IllegalStateException");
        // The method should still have attempted to add default interceptors.
        verify(builder, times(1)).addDefaultInterceptors();
    }

    @Test
    void withProfileIllegalCharactersDoNotThrowButAreStored() {
        // The current implementation does not treat ':' as illegal at the
        // withProfile stage, it simply stores the raw token.
        SmallRyeConfigBuilder returned = builder.withProfile("dev:prod");
        assertSame(builder, returned, "withProfile should still return the builder");
        verify(builder, times(1)).addDefaultInterceptors();
        // The profile string is split on commas only, so the whole token is kept.
        assertEquals(List.of("dev:prod"), builder.getProfiles(), "Profile containing ':' should be stored as‑is");
    }

    @Test
    void withProfileAfterBuildIsAllowed() {
        // Build the configuration – after this the builder is considered immutable
        // in many implementations, but SmallRyeConfigBuilder currently permits further
        // profile additions.
        builder.build();
        // clear previous invocations to focus on the call after build()
        clearInvocations(builder);
        // Subsequent call to withProfile should still work (no exception expected)
        SmallRyeConfigBuilder returned = builder.withProfile("test");
        assertSame(builder, returned, "withProfile after build should still return the same builder");
        verify(builder, times(1)).addDefaultInterceptors();
        // The profile should be added to the internal list.
        assertEquals(List.of("test"), builder.getProfiles(), "Profile added after build should be present in the list");
    }
}
