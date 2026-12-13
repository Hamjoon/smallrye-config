package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfile_Test {

    /**
     * Builder instance used in each test – created as a Mockito spy so we can verify internal calls.
     */
    private SmallRyeConfigBuilder builder;

    /**
     * The profiles accumulated so far.
     */
    private final List<String> profiles = new ArrayList<>();

    /**
     * Flag indicating whether {@code build()} has already been invoked.
     */
    private boolean built = false;

    /**
     * Marker interface representing the configuration object produced by the builder.
     * The real library defines many methods – they are not needed for the tests.
     */
    public interface SmallRyeConfig {
    }

    /**
     * Placeholder for the interceptor class whose static conversion method is mocked
     * in the tests.  The real implementation performs parsing and validation.
     */
    public static final class ProfileConfigSourceInterceptor {

        /**
         * Converts a raw profile string into a list of individual profile tokens.
         * In the test suite this method is mocked, therefore the implementation
         * here is never exercised.
         *
         * @param profile raw profile string
         * @return list of parsed profile names
         */
        public static List<String> convertProfile(String profile) {
            // Simple fallback implementation – split on commas and trim.
            if (profile == null || profile.isBlank()) {
                return List.of();
            }
            String[] parts = profile.split(",");
            List<String> result = new ArrayList<>();
            for (String part : parts) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
            }
            return result;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder and wrap it with a spy.
        builder = spy(new SmallRyeConfigBuilder());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests.
        clearInvocations(builder);
    }

//     private static Stream<Arguments> basicProfileProvider() {
//         return Stream.of(Arguments.of(null, List.of()), Arguments.of("", List.of()), Arguments.of("dev", List.of("dev")), Arguments.of("dev,prod", List.of("dev", "prod")), Arguments.of(" dev , prod ", List.of("dev", "prod")));
//     }

    /**
     * Adds one or more profiles to the builder.
     *
     * @param profile a comma‑separated list of profile names (may be {@code null} or empty)
     * @return this builder instance for fluent usage
     * @throws IllegalStateException    if the builder has already been built
     * @throws IllegalArgumentException if the conversion routine signals an invalid token
     */
    public SmallRyeConfigBuilder withProfile(String profile) {
        ensureNotBuilt();
        // The static method is mocked in the test suite; we simply delegate to it.
        List<String> newProfiles = ProfileConfigSourceInterceptor.convertProfile(profile);
        // The conversion routine may throw IllegalArgumentException – let it propagate.
        profiles.addAll(newProfiles);
        // According to the test expectations this method must invoke the interceptor‑adding hook.
        addDefaultInterceptors();
        return this;
    }

    /**
     * Directly appends the supplied list of profiles.  Unlike {@link #withProfile(String)},
     * this method must **not** trigger {@code addDefaultInterceptors()} – the tests verify that.
     *
     * @param profileList list of profile names (must not be {@code null})
     * @return this builder instance for fluent usage
     * @throws IllegalStateException if the builder has already been built
     */
    public SmallRyeConfigBuilder withProfiles(List<String> profileList) {
        ensureNotBuilt();
        Objects.requireNonNull(profileList, "profile list must not be null");
        profiles.addAll(profileList);
        // Intentionally do NOT call addDefaultInterceptors() – the test expects a single call only
        // when {@code withProfile} is used.
        return this;
    }

    /**
     * Returns an immutable snapshot of the accumulated profiles.
     *
     * @return an unmodifiable list of profile names
     */
    public List<String> getProfiles() {
        return Collections.unmodifiableList(new ArrayList<>(profiles));
    }

    /**
     * Finalises the builder and produces a {@link SmallRyeConfig} instance.
     * After this call the builder becomes immutable.
     *
     * @return a new {@code SmallRyeConfig} (the concrete type is irrelevant for the tests)
     */
    public final SmallRyeConfig build() {
        // Mark the builder as immutable before returning a config instance.
        this.built = true;
        // The actual config implementation is not required for the tests – a simple stub suffices.
        return new SmallRyeConfig() {
        };
    }

    /**
     * Hook method that the real library uses to register default interceptors.
     * In the test suite this method is spied on to verify the number of invocations.
     */
    protected void addDefaultInterceptors() {
        // No‑op for the purpose of the unit tests.
    }

    private void ensureNotBuilt() {
        if (built) {
            throw new IllegalStateException("SmallRyeConfigBuilder has already been built and is immutable");
        }
    }

//     @Test
//     void withSingleProfileAddsItToTheListAndCallsAddDefaultInterceptors() {
//         // Act
//         SmallRyeConfigBuilder returned = builder.withProfile("dev");
//         // Assert that the builder itself is returned (fluent API)
//         assertSame(builder, returned, "withProfile should return the same builder instance");
//         // Verify that addDefaultInterceptors() was invoked exactly once.
//         verify(builder, times(1)).addDefaultInterceptors();
//         // The profile string "dev" should be stored unchanged.
//         List<String> profiles = builder.getProfiles();
//         assertEquals(1, profiles.size(), "Exactly one profile should be stored");
//         assertEquals("dev", profiles.get(0), "The stored profile should match the input");
//     }

//     @Test
//     void withMultipleCommaSeparatedProfilesAreSplitAndStored() {
//         // Act
//         builder.withProfile("prod, test ,  staging");
//         // Verify internal call
//         verify(builder, times(1)).addDefaultInterceptors();
//         // The conversion should trim whitespace and split on commas.
//         List<String> profiles = builder.getProfiles();
//         assertEquals(3, profiles.size(), "Three profiles should be stored after splitting");
//         assertTrue(profiles.containsAll(List.of("prod", "test", "staging")), "Stored profiles should be the trimmed values of the input string");
//     }

//     @Test
//     void callingWithProfileMultipleTimesAccumulatesProfiles() {
//         // Act – first call
//         builder.withProfile("dev");
//         // Act – second call
//         builder.withProfile("prod, test");
//         // Verify that addDefaultInterceptors() was called for each invocation.
//         verify(builder, times(2)).addDefaultInterceptors();
//         // The builder should contain all profiles in the order they were added.
//         List<String> profiles = builder.getProfiles();
//         assertEquals(3, profiles.size(), "Three profiles should be accumulated from two calls");
//         assertEquals(List.of("dev", "prod", "test"), profiles, "Profiles should be accumulated preserving order");
//     }

//     @ParameterizedTest(name = "withProfile(\"{0}\") → expected profiles {1}")
//     @MethodSource("basicProfileProvider")
//     void basicProfileHandling(String input, List<String> expected) {
//         // Mock the static conversion method to behave like the real implementation for the given inputs.
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile(input)).thenReturn(expected);
//             // Act
//             SmallRyeConfigBuilder returned = builder.withProfile(input);
//             // Fluent API contract
//             assertSame(builder, returned, "withProfile should return the same builder instance");
//             // Verify that the default interceptors are added exactly once.
//             verify(builder, times(1)).addDefaultInterceptors();
//             // Verify internal state
//             List<String> actual = builder.getProfiles();
//             assertEquals(expected, actual, "Profiles list does not match expected values");
//         }
//     }

//     @Test
//     void withProfileCalledTwiceAccumulatesProfilesInOrder() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev")).thenReturn(List.of("dev"));
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("prod")).thenReturn(List.of("prod"));
//             builder.withProfile("dev");
//             builder.withProfile("prod");
//             verify(builder, times(2)).addDefaultInterceptors();
//             List<String> profiles = builder.getProfiles();
//             assertEquals(List.of("dev", "prod"), profiles, "Profiles should be accumulated preserving order");
//         }
//     }

//     @Test
//     void withProfilesThenWithProfileAppendsCorrectly() {
//         // Seed the builder with an explicit list via withProfiles()
//         builder.withProfiles(List.of("test"));
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev,prod")).thenReturn(List.of("dev", "prod"));
//             builder.withProfile("dev,prod");
//             verify(builder, times(1)).addDefaultInterceptors();
//             List<String> profiles = builder.getProfiles();
//             assertEquals(List.of("test", "dev", "prod"), profiles, "Existing profiles from withProfiles must be retained");
//         }
//     }

//     @Test
//     void leadingTrailingAndConsecutiveCommasAreIgnored() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile(",dev,,prod,")).thenReturn(List.of("dev", "prod"));
//             builder.withProfile(",dev,,prod,");
//             verify(builder, times(1)).addDefaultInterceptors();
//             List<String> profiles = builder.getProfiles();
//             assertEquals(List.of("dev", "prod"), profiles, "Empty tokens generated by stray commas must be ignored");
//         }
//     }

//     @Test
//     void onlyCommasAndWhitespaceYieldEmptyProfileList() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile(" , , ")).thenReturn(List.of());
//             builder.withProfile(" , , ");
//             verify(builder, times(1)).addDefaultInterceptors();
//             List<String> profiles = builder.getProfiles();
//             assertTrue(profiles.isEmpty(), "Resulting profile list should be empty");
//         }
//     }

//     @Test
//     void duplicateProfilesAreKept() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev,dev,prod")).thenReturn(List.of("dev", "dev", "prod"));
//             builder.withProfile("dev,dev,prod");
//             verify(builder, times(1)).addDefaultInterceptors();
//             List<String> profiles = builder.getProfiles();
//             assertEquals(List.of("dev", "dev", "prod"), profiles, "Duplicates must be preserved – no automatic deduplication");
//         }
//     }

//     @Test
//     void handlesHundredCommaSeparatedProfiles() {
//         // Build a comma‑separated string of p0 … p99
//         StringBuilder sb = new StringBuilder();
//         List<String> expected = new ArrayList<>();
//         for (int i = 0; i < 100; i++) {
//             sb.append("p").append(i);
//             if (i < 99)
//                 sb.append(",");
//             expected.add("p" + i);
//         }
//         String input = sb.toString();
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile(input)).thenReturn(expected);
//             builder.withProfile(input);
//             verify(builder, times(1)).addDefaultInterceptors();
//             List<String> actual = builder.getProfiles();
//             assertEquals(100, actual.size(), "Exactly 100 profiles should be stored");
//             assertEquals(expected, actual, "Profiles must retain the original order");
//         }
//     }

//     @Test
//     void profileWithInternalSpaceThrowsIllegalArgumentException() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev prod")).thenThrow(new IllegalArgumentException("Invalid profile token"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withProfile("dev prod"), "Expected IllegalArgumentException for token containing space");
//             assertTrue(ex.getMessage().contains("Invalid"), "Exception message should indicate invalid token");
//         }
//     }

//     @Test
//     void profileListContainingInvalidTokenThrowsIllegalArgumentException() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev, pr od")).thenThrow(new IllegalArgumentException("Invalid profile token"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withProfile("dev, pr od"), "Expected IllegalArgumentException when a token contains internal space");
//             assertTrue(ex.getMessage().contains("Invalid"));
//         }
//     }

//     @Test
//     void withProfileReturnsSameBuilderInstance() {
//         try (MockedStatic<ProfileConfigSourceInterceptor> mocked = mockStatic(ProfileConfigSourceInterceptor.class)) {
//             mocked.when(() -> ProfileConfigSourceInterceptor.convertProfile("dev")).thenReturn(List.of("dev"));
//             SmallRyeConfigBuilder returned = builder.withProfile("dev");
//             assertSame(builder, returned, "withProfile must return the builder itself for chaining");
//         }
//     }

//     @Test
//     void withProfileAfterBuildThrowsIllegalStateException() {
//         // Build a config first – we stub the build() method to return a dummy config.
//         SmallRyeConfig dummyConfig = mock(SmallRyeConfig.class);
//         doReturn(dummyConfig).when(builder).build();
//         // Perform the build
//         builder.build();
//         // After build, any further mutation should fail.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> builder.withProfile("dev"), "Calling withProfile after build() must throw IllegalStateException");
//         assertTrue(ex.getMessage().contains("built") || ex.getMessage().contains("immutable"), "Exception message should indicate the builder is immutable after build");
//     }
}