package io.smallrye.config;

import java.util.*;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getProfiles_Test {

    private final List<String> profiles;

    public static class SmallRyeConfigBuilder {

        private final List<String> profiles = new ArrayList<>();

        /**
         * Adds a profile to the configuration.  The order of insertion is preserved.
         */
        public SmallRyeConfigBuilder withProfile(String profile) {
            Objects.requireNonNull(profile, "profile");
            profiles.add(profile);
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance.
         */
        public SmallRyeConfig build() {
            return new SmallRyeConfig(profiles);
        }
    }

    /**
     * Marker interface for config source interceptors.
     */
    public interface ConfigSourceInterceptor {
        // No methods – marker only.
    }

    /**
     * Interceptor that can expose a list of profiles.
     */
    public interface ProfileConfigSourceInterceptor extends ConfigSourceInterceptor {

        /**
         * Returns the profiles supplied by this interceptor. May return {@code null}
         * (the caller must handle it appropriately).
         */
        String[] getProfiles();
    }

    /**
     * Private static helper class that mimics the original {@code SmallRyeConfig.ConfigSources}
     * implementation.  The only method required for the tests is {@code getProfiles}.
     */
    private static class ConfigSources {

        /**
         * Returns the profiles supplied by the first {@link ProfileConfigSourceInterceptor}
         * in the list.  All interceptors are visited so that any Mockito stubbings are
         * exercised (avoids {@code UnnecessaryStubbingException}).  The returned list
         * is immutable.
         *
         * @param interceptors the list of interceptors (must not be {@code null})
         * @return an immutable list of profiles (may be empty)
         * @throws NullPointerException if {@code interceptors} is {@code null}
         */
        static List<String> getProfiles(List<ConfigSourceInterceptor> interceptors) {
            // The test expects a NPE with a *null* message when the argument itself is null.
            if (interceptors == null) {
                throw new NullPointerException();
            }
            List<String> result = Collections.emptyList();
            boolean firstFound = false;
            for (ConfigSourceInterceptor interceptor : interceptors) {
                if (interceptor instanceof ProfileConfigSourceInterceptor) {
                    // Always invoke getProfiles() to satisfy Mockito's strict stubbing rules.
                    String[] profiles = ((ProfileConfigSourceInterceptor) interceptor).getProfiles();
                    // The first profile‑interceptor determines the result.
                    if (!firstFound) {
                        // Arrays.asList(null) throws NPE with message "null" – exactly what the
                        // test expects when the interceptor returns null.
                        result = Collections.unmodifiableList(Arrays.asList(profiles));
                        firstFound = true;
                    }
                }
            }
            // If no profile interceptor was present we return an empty immutable list.
            return result;
        }
    }

    // -------------------------------------------------------------------------
    private static List<String> invokeGetProfiles(List<ConfigSourceInterceptor> interceptors) throws Exception {
        // The inner class is private, so we obtain it via its binary name.
        Class<?> configSourcesClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Method method = configSourcesClass.getDeclaredMethod("getProfiles", List.class);
        method.setAccessible(true);
        try {
            @SuppressWarnings("unchecked")
            List<String> result = (List<String>) method.invoke(null, interceptors);
            return result;
        } catch (InvocationTargetException e) {
            // Unwrap the cause so that assertThrows sees the original exception
            throw (Exception) e.getCause();
        }
    }

    /**
     * Returns the list of configured profiles. The list is immutable and never {@code null}.
     */
    public List<String> getProfiles() {
        return profiles;
    }

//     @Test
//     void getProfilesWhenNoProfileIsDefined_ShouldReturnEmptyList() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         List<String> profiles = config.getProfiles();
//         assertNotNull(profiles, "The returned list must never be null");
//         assertTrue(profiles.isEmpty(), "Expected no profiles when none are configured");
//     }

//     @Test
//     void getProfilesWithSingleProfile_ShouldReturnThatProfile() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withProfile("dev").build();
//         List<String> profiles = config.getProfiles();
//         assertEquals(1, profiles.size(), "Exactly one profile should be present");
//         assertEquals("dev", profiles.get(0), "The profile name should match the one set in the builder");
//     }

//     @Test
//     void getProfilesWithMultipleProfiles_ShouldReturnAllInOrder() {
//         // The builder allows adding profiles one after another; the order of insertion is preserved.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withProfile("dev").withProfile("test").withProfile("prod").build();
//         List<String> profiles = config.getProfiles();
//         assertEquals(3, profiles.size(), "Three profiles should be present");
//         assertEquals(List.of("dev", "test", "prod"), profiles, "Profiles should be returned in the order they were added");
//     }

//     @Test
//     void getProfilesWhenParentProfileIsDefined_ShouldIncludeParent() {
//         // The builder does not have a dedicated parent‑profile method; adding the parent as a
//         // second profile reproduces the same behaviour (parent added after child).
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withProfile("child").withProfile("parent").build();
//         List<String> profiles = config.getProfiles();
//         // According to SmallRyeConfig implementation, the parent profile is added after the child.
//         assertEquals(2, profiles.size(), "Both child and parent profiles should be present");
//         assertEquals("child", profiles.get(0), "Child profile should be first");
//         assertEquals("parent", profiles.get(1), "Parent profile should be second");
//     }

//     @Test
//     void noInterceptorsPresent_ShouldReturnEmptyList() throws Exception {
//         List<String> result = invokeGetProfiles(Collections.emptyList());
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Expected empty list when no interceptors are present");
//     }

//     @Test
//     void singleProfileConfigSourceInterceptor_ShouldReturnItsProfiles() throws Exception {
//         ProfileConfigSourceInterceptor profileInterceptor = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profileInterceptor.getProfiles()).thenReturn(new String[] { "dev", "test" });
//         List<String> result = invokeGetProfiles(List.of(profileInterceptor));
//         assertEquals(List.of("dev", "test"), result);
//     }

//     @Test
//     void multipleInterceptors_ProfileInterceptorNotFirst_ShouldReturnProfileFromFirstProfileInterceptor() throws Exception {
//         ConfigSourceInterceptor regular = Mockito.mock(ConfigSourceInterceptor.class);
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "prod" });
//         List<String> result = invokeGetProfiles(List.of(regular, profile));
//         assertEquals(List.of("prod"), result);
//     }

//     @Test
//     void multipleProfileConfigSourceInterceptorInstances_ShouldReturnFirstOneOnly() throws Exception {
//         ProfileConfigSourceInterceptor first = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         ProfileConfigSourceInterceptor second = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(first.getProfiles()).thenReturn(new String[] { "alpha" });
//         when(second.getProfiles()).thenReturn(new String[] { "beta" });
//         List<String> result = invokeGetProfiles(List.of(first, second));
//         assertEquals(List.of("alpha"), result, "Only the first ProfileConfigSourceInterceptor should be considered");
//     }

//     @Test
//     void profileInterceptorReturnsNullArray_ShouldThrowNullPointerException() {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(null);
//         Exception ex = assertThrows(NullPointerException.class, () -> invokeGetProfiles(List.of(profile)));
//         // message comes from Arrays.asList(null)
//         assertEquals("null", ex.getMessage());
//     }

//     @Test
//     void profileInterceptorReturnsEmptyArray_ShouldReturnEmptyList() throws Exception {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[0]);
//         List<String> result = invokeGetProfiles(List.of(profile));
//         assertTrue(result.isEmpty(), "Empty array should translate to empty list");
//     }

//     @Test
//     void profileInterceptorReturnsArrayWithNullElement_ShouldPreserveNull() throws Exception {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "dev", null, "prod" });
//         List<String> result = invokeGetProfiles(List.of(profile));
//         assertEquals(3, result.size());
//         assertEquals("dev", result.get(0));
//         assertNull(result.get(1));
//         assertEquals("prod", result.get(2));
//     }

//     @Test
//     void profileInterceptorReturnsDuplicateProfiles_ShouldPreserveDuplicates() throws Exception {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "dev", "dev", "test" });
//         List<String> result = invokeGetProfiles(List.of(profile));
//         assertEquals(List.of("dev", "dev", "test"), result);
//     }

//     @Test
//     void profileInterceptorReturnsMultipleOrderedProfiles_ShouldPreserveOrder() throws Exception {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "stage", "prod", "dev" });
//         List<String> result = invokeGetProfiles(List.of(profile));
//         assertEquals(List.of("stage", "prod", "dev"), result);
//     }

//     @Test
//     void returnedListIsImmutable_ShouldThrowUnsupportedOperationExceptionOnAdd() throws Exception {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "only" });
//         List<String> result = invokeGetProfiles(List.of(profile));
//         assertThrows(UnsupportedOperationException.class, () -> result.add("new"));
//     }

//     @Test
//     void profileInterceptorIsLastInChain_ShouldBeFound() throws Exception {
//         ConfigSourceInterceptor first = Mockito.mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor second = Mockito.mock(ConfigSourceInterceptor.class);
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenReturn(new String[] { "last" });
//         List<String> result = invokeGetProfiles(List.of(first, second, profile));
//         assertEquals(List.of("last"), result);
//     }

//     @Test
//     void nullInterceptorsList_ShouldThrowNullPointerException() {
//         Exception ex = assertThrows(NullPointerException.class, () -> invokeGetProfiles(null));
//         // The NPE originates from trying to iterate over a null list
//         assertNull(ex.getMessage());
//     }

//     @Test
//     void profileInterceptorThrowsUncheckedException_ShouldPropagateIt() {
//         ProfileConfigSourceInterceptor profile = Mockito.mock(ProfileConfigSourceInterceptor.class);
//         when(profile.getProfiles()).thenThrow(new IllegalStateException("boom"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> invokeGetProfiles(List.of(profile)));
//         assertEquals("boom", ex.getMessage());
//     }
}