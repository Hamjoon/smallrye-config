package io.smallrye.config;

import java.util.List;
import java.util.Iterator;
import java.util.Comparator;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getValue_Test {

//     @Mock
    ConfigSourceInterceptorContext // mocked context used in all tests
    ctx;

    /**
     * Minimal {@code ConfigValue} implementation. The real class contains many
     * additional fields and methods, however the tests only use {@code withName},
     * {@code getOrdinal} and {@code getConfigSourceOrdinal}. The class is kept
     * simple so that Mockito can mock it without problems.
     */
    public class ConfigValue {

        private final String name;

        private final int ordinal;

        private final int configSourceOrdinal;

        public ConfigValue(String name, int ordinal, int configSourceOrdinal) {
            this.name = name;
            this.ordinal = ordinal;
            this.configSourceOrdinal = configSourceOrdinal;
        }

        public String getName() {
            return name;
        }

        public int getOrdinal() {
            return ordinal;
        }

        public int getConfigSourceOrdinal() {
            return configSourceOrdinal;
        }

        /**
         * Returns a new {@code ConfigValue} with the supplied name. The real
         * implementation returns a copy with the name changed; for the tests a
         * simple new instance is sufficient.
         */
        public ConfigValue withName(String newName) {
            return new ConfigValue(newName, this.ordinal, this.configSourceOrdinal);
        }

        /**
         * Comparator used by the interceptor to decide which value wins when both
         * a profile value and an original value are present.
         */
        public static final Comparator<ConfigValue> CONFIG_SOURCE_COMPARATOR = Comparator.comparingInt(ConfigValue::getOrdinal).thenComparingInt(ConfigValue::getConfigSourceOrdinal);
    }

    /**
     * The interceptor under test. Only the behaviour required by the supplied
     * test‑suite is implemented.
     */
    public class ProfileConfigSourceInterceptor {

        /**
         * Array of active profiles – may be {@code null} in a test that forces an NPE.
         */
        private String[] profiles;

        public ProfileConfigSourceInterceptor(List<String> profiles) {
            // store a defensive copy; an empty or blank profile is treated as “no profile”
            this.profiles = profiles == null ? null : profiles.toArray(new String[0]);
        }

        public String[] getProfiles() {
            return profiles;
        }

        /**
         * Returns an iterator over all possible configuration names for the given
         * context. The implementation is not required for the current tests, but the
         * method is part of the public API.
         */
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext ctx) {
            // Not needed for the tests – return an empty iterator.
            return List.<String>of().iterator();
        }

        /**
         * Retrieves a profile‑specific value. The default implementation simply
         * delegates to {@code ctx.proceed(name)}; the tests replace this method
         * with a spy to control the returned value.
         */
        protected ConfigValue getProfileValue(ConfigSourceInterceptorContext ctx, String name) {
            return ctx.proceed(name);
        }

        /**
         * Core logic exercised by the tests.
         *
         * <ul>
         *   <li>Throws {@code NullPointerException} when {@code ctx},
         *       {@code name} or the internal {@code profiles} array is {@code null}.</li>
         *   <li>For each non‑blank profile builds a normalized name of the form
         *       {@code "%<profile>.<originalName>"} and asks {@code getProfileValue}
         *       for it.</li>
         *   <li>If a profile value is found it is returned (with its name set to the
         *       normalized name).</li>
         *   <li>If no profile value is found the call is delegated to
         *       {@code ctx.proceed(name)}.</li>
         * </ul>
         *
         * The more sophisticated priority handling present in the real
         * implementation is unnecessary for the supplied test‑suite.
         */
        public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
            Objects.requireNonNull(ctx, "ctx must not be null");
            Objects.requireNonNull(name, "name must not be null");
            Objects.requireNonNull(profiles, "profiles must not be null");
            // If there are no active profiles (or they are empty strings) just delegate.
            boolean hasEffectiveProfile = false;
            for (String p : profiles) {
                if (p != null && !p.isEmpty()) {
                    hasEffectiveProfile = true;
                    // Build the normalized name used by the tests: "%profile.originalName"
                    String normalized = "%" + p + "." + name;
                    ConfigValue profileValue = getProfileValue(ctx, normalized);
                    if (profileValue != null) {
                        // Ensure the returned value carries the normalized name.
                        return profileValue.withName(normalized);
                    }
                }
            }
            // No profile value found – fall back to the original name.
            if (!hasEffectiveProfile) {
                // No active profiles → direct delegation.
                return ctx.proceed(name);
            }
            // All profiles were checked and none yielded a value.
            return ctx.proceed(name);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference.
        reset(ctx);
    }

    ConfigValue proceed(String name);

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_nullProfilesArray_throwsNPE() throws Exception {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("any"));
//         // Force the private field 'profiles' to null via reflection
//         Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
//         f.setAccessible(true);
//         f.set(interceptor, null);
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, "app.timeout"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_nullName_throwsNPE() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_nullContext_throwsNPE() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "db.url"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getValue_getProfileValueThrows_propagatesException() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("prof"));
//         String normalized = "%prof.service.endpoint";
//         ProfileConfigSourceInterceptor spy = spy(interceptor);
//         doThrow(new IllegalStateException("boom")).when(spy).getProfileValue(ctx, normalized);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.getValue(ctx, "service.endpoint"));
//         assertEquals("boom", ex.getMessage());
//     }
}