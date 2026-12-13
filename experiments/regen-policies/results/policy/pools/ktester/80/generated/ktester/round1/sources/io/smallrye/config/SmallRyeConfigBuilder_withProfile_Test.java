package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withProfile_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Holds the profiles added via {@link #withProfile(String)} or {@link #withProfiles(List)}.
     */
    private final List<String> profiles = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

//     static Stream<Arguments> profileProvider() {
//         return Stream.of(Arguments.of(null, Collections.emptyList()), Arguments.of("", Collections.emptyList()), Arguments.of("dev", List.of("dev")), Arguments.of("dev,prod", List.of("dev", "prod")), Arguments.of(" dev , prod ", List.of("dev", "prod")), Arguments.of(" \tdev\n , \r\nprod \t ", List.of("dev", "prod")), Arguments.of("dev,dev", List.of("dev", "dev")), Arguments.of(",dev,prod,", List.of("dev", "prod")), Arguments.of("dev,,test", List.of("dev", "test")), Arguments.of("prod", List.of("prod")), Arguments.of("dév,prød", List.of("dév", "prød")), Arguments.of(",,,", Collections.emptyList()));
//     }

    protected void addDefaultInterceptors() {
        // No‑op in the production stub – tests verify that this method is invoked.
    }

    protected List<org.eclipse.microprofile.config.spi.ConfigSource> getDefaultSources() {
        return Collections.emptyList();
    }

    protected List<org.eclipse.microprofile.config.spi.ConfigSource> getSystemSources() {
        return Collections.emptyList();
    }

    /**
     * Adds a single profile or a comma‑separated list of profiles to the builder.
     *
     * <p>The method is tolerant to {@code null} and empty strings – it still calls
     * {@link #addDefaultInterceptors()} but does not modify the internal profile list.</p>
     *
     * @param profile a profile name or a comma‑separated list; may be {@code null}
     * @return this builder instance for chaining
     */
    public SmallRyeConfigBuilder withProfile(String profile) {
        // The interceptor hook must always be executed, even for null/empty input.
        addDefaultInterceptors();
        // Guard against null or empty input – nothing to add.
        if (profile == null || profile.isEmpty()) {
            return this;
        }
        // Split on commas, trim each token and ignore empty results.
        String[] tokens = profile.split(",");
        for (String token : tokens) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                profiles.add(trimmed);
            }
        }
        return this;
    }

    /**
     * Adds a collection of profiles to the builder.
     *
     * @param profiles a list of profile names; may be {@code null}
     * @return this builder instance for chaining
     */
    public SmallRyeConfigBuilder withProfiles(List<String> profiles) {
        addDefaultInterceptors();
        if (profiles != null) {
            this.profiles.addAll(profiles);
        }
        return this;
    }

    /**
     * Returns a defensive copy of the internally stored profile list.
     *
     * @return an immutable snapshot of the profiles added so far
     */
    public List<String> getProfiles() {
        return Collections.unmodifiableList(new ArrayList<>(profiles));
    }

    public SmallRyeConfigBuilder withSources(java.util.Collection<org.eclipse.microprofile.config.spi.ConfigSource> sources) {
        // Stub – real implementation would merge the supplied sources.
        return this;
    }

//     @Test
//     void withProfileAddsConvertedProfilesToList() {
//         // given
//         String profileString = "dev, test ,prod";
//         // when
//         builder.withProfile(profileString);
//         // then
//         List<String> profiles = builder.getProfiles();
//         assertEquals(3, profiles.size(), "Expected three profiles after conversion");
//         assertEquals("dev", profiles.get(0));
//         assertEquals("test", profiles.get(1));
//         assertEquals("prod", profiles.get(2));
//     }

//     @Test
//     void withProfileInvokesAddDefaultInterceptors() {
//         // given
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // when
//         spyBuilder.withProfile("myprofile");
//         // then
//         verify(spyBuilder, times(1)).addDefaultInterceptors();
//         // also verify the profile was added
//         List<String> profiles = spyBuilder.getProfiles();
//         assertEquals(1, profiles.size());
//         assertEquals("myprofile", profiles.get(0));
//     }

//     @ParameterizedTest(name = "[{index}] profile=\"{0}\"")
//     @MethodSource("profileProvider")
//     void withProfileProcessesInputCorrectly(String profile, List<String> expected) {
//         // Use a spy so we can verify that the interceptor‑adding hook is invoked.
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // The method should return the same builder instance.
//         SmallRyeConfigBuilder returned = spyBuilder.withProfile(profile);
//         assertSame(spyBuilder, returned, "withProfile must return the builder itself");
//         // The hook that adds default interceptors must be called exactly once per invocation.
//         verify(spyBuilder, times(1)).addDefaultInterceptors();
//         // The internal profile list must match the expected conversion result.
//         List<String> actual = spyBuilder.getProfiles();
//         assertEquals(expected, actual, "Converted profile list does not match expectation");
//     }

//     @Test
//     void withProfileCumulativeAddsProfilesInOrder() {
//         // Spy the builder so we can count interceptor invocations.
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // First call adds a single profile.
//         spyBuilder.withProfile("dev");
//         // Second call adds two more profiles.
//         spyBuilder.withProfile("test,prod");
//         // Interceptor hook must have been called twice (once per call).
//         verify(spyBuilder, times(2)).addDefaultInterceptors();
//         // The final list must preserve the order of insertion.
//         List<String> expected = List.of("dev", "test", "prod");
//         assertEquals(expected, spyBuilder.getProfiles(), "Profiles should be cumulative and retain insertion order");
//     }

//     @Test
//     void withProfileCallsInterceptorEvenWhenInputIsNullOrEmpty() {
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // Null input
//         spyBuilder.withProfile(null);
//         // Empty string input
//         spyBuilder.withProfile("");
//         // Two invocations → two calls to the interceptor‑adding method.
//         verify(spyBuilder, times(2)).addDefaultInterceptors();
//         // No profiles should have been added.
//         assertTrue(spyBuilder.getProfiles().isEmpty(), "No profiles should be stored when the input is null or empty");
//     }
}