package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getProfiles_Test {

    private SmallRyeConfig config;

    /**
     * Dummy interceptor used only to satisfy the type system – it never
     * participates in the tests.
     */
    private static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Not needed for the tests – return null.
            return null;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return Collections.emptyIterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        config = null;
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    /**
     * Helper that builds a {@link SmallRyeConfig} with the supplied interceptors.
     * All default and discovered interceptors are disabled so that only the
     * explicitly added ones are present.
     */
//     private SmallRyeConfig buildConfig(ConfigSourceInterceptor... interceptors) {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         for (ConfigSourceInterceptor interceptor : interceptors) {
//             // The current builder API requires a priority argument.
//             // Using 0 for all interceptors keeps the original insertion‑order semantics.
//             builder.addInterceptor(interceptor, 0);
//         }
//         return builder.build();
//     }

    @Test
    void getProfiles_whenNoProfileConfigured_returnsEmptyList() {
        config = new SmallRyeConfigBuilder().build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles, "The returned list should never be null");
        assertTrue(profiles.isEmpty(), "When no profile is configured the list should be empty");
    }

    @Test
    void getProfiles_whenSingleProfileConfigured_returnsThatProfile() {
        config = new SmallRyeConfigBuilder().withProfile("my-profile").build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertEquals(1, profiles.size(), "Exactly one profile should be present");
        assertEquals("my-profile", profiles.get(0), "The profile name should match the one configured");
    }

    @Test
    void getProfiles_whenMultipleProfilesConfigured_returnsAllInOrder() {
        config = new SmallRyeConfigBuilder().withProfile("first").withProfile("second").withProfile("third").build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertEquals(3, profiles.size(), "Three profiles should be present");
        assertEquals(List.of("first", "second", "third"), profiles, "Profiles should be returned in the order they were added");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenNoProfileConfigSourceInterceptorPresent_returnsEmptyList() {
        // No interceptors are added – the builder does not add any by default.
        config = new SmallRyeConfigBuilder().build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles, "Returned list must never be null");
        assertTrue(profiles.isEmpty(), "When no ProfileConfigSourceInterceptor is present the list should be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenSingleProfileReturned_returnsThatProfile() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(List.of("dev"));
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertEquals(1, profiles.size(), "Exactly one profile should be present");
        assertEquals("dev", profiles.get(0), "The profile name should match the one returned by the interceptor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenMultipleProfilesReturned_returnsAllInOrder() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        List<String> expected = List.of("dev", "test", "prod");
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(expected);
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertEquals(expected, profiles, "The list of profiles must be returned in the same order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_returnedListIsUnmodifiable() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(List.of("dev"));
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertThrows(UnsupportedOperationException.class, () -> profiles.add("test"), "Modifying the returned list should throw UnsupportedOperationException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenInterceptorReturnsNull_returnsEmptyList() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        // Simulate a buggy interceptor that returns null
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(null);
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles, "The method must never return null");
        assertTrue(profiles.isEmpty(), "A null result from the interceptor should be treated as an empty list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenInterceptorReturnsEmptyList_returnsEmptyList() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(Collections.emptyList());
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty(), "An explicit empty list from the interceptor should be returned unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenMultipleInterceptorsFirstWins_returnsFirstInterceptorProfiles() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor first = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor second = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        Mockito.when(((ProfileConfigSourceInterceptor) first).getProfiles()).thenReturn(List.of("dev"));
        Mockito.when(((ProfileConfigSourceInterceptor) second).getProfiles()).thenReturn(List.of("test", "prod"));
        // Both have the same priority (insertion order decides which wins).
        config = buildConfig(first, second);
        List<String> profiles = config.getProfiles();
        assertEquals(List.of("dev"), profiles, "Only the profiles from the first (higher‑priority) interceptor should be used");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenInterceptorReturnsMutableList_modificationsAreReflected() {
        List<String> mutable = new ArrayList<>(List.of("dev"));
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(mutable);
        config = buildConfig(interceptor);
        // Modify the original list after the config has been built
        mutable.add("test");
        List<String> profiles = config.getProfiles();
        assertEquals(List.of("dev", "test"), profiles, "Changes to the original mutable list must be visible through getProfiles()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenInterceptorReturnsDuplicates_preservesOrderAndDuplicates() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        List<String> withDuplicates = List.of("dev", "dev", "test");
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(withDuplicates);
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertEquals(withDuplicates, profiles, "The returned list must preserve duplicates and order exactly as supplied");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getProfiles_whenInterceptorReturnsOrderedList_preservesOrder() {
        @SuppressWarnings("unchecked")
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class, Mockito.withSettings().extraInterfaces(ProfileConfigSourceInterceptor.class));
        List<String> ordered = List.of("prod", "test", "dev");
        Mockito.when(((ProfileConfigSourceInterceptor) interceptor).getProfiles()).thenReturn(ordered);
        config = buildConfig(interceptor);
        List<String> profiles = config.getProfiles();
        assertEquals(ordered, profiles, "The order of profiles must be exactly the same as returned by the interceptor");
    }
}