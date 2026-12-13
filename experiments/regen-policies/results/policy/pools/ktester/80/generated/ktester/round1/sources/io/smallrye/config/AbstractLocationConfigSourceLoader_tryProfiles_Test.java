import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// class AbstractLocationConfigSourceLoader_tryProfiles_Test {

    private TestLoader loader;

    /**
     * Minimal concrete loader used in most tests.
     */
//     static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        TestLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

//         @Override
//         protected String[] getFileExtensions() {
//             return fileExtensions;
//         }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) {
//             ConfigSource cs = mock(ConfigSource.class);
//             when(cs.getOrdinal()).thenReturn(ordinal);
//             return cs;
//         }
    }

    /**
     * Loader that throws a runtime exception from {@code loadConfigSource}.
     */
//     static class ThrowingLoader extends AbstractLocationConfigSourceLoader {

        private final String[] fileExtensions;

        ThrowingLoader(String... fileExtensions) {
            this.fileExtensions = fileExtensions;
        }

//         @Override
//         protected String[] getFileExtensions() {
//             return fileExtensions;
//         }

//         @Override
//         protected ConfigSource loadConfigSource(URL url, int ordinal) {
//             throw new IllegalStateException("simulated failure");
//         }
    }

    /**
     * Wrapper that implements {@link ConfigSource} and holds a
     * {@link ProfileConfigSourceFactory}. The tests only need the factory;
     * all other {@link ConfigSource} methods can return dummy values.
     */
//     static final class ConfigurableConfigSource implements ConfigSource {

        // may be null – used only for validation in the factory
        private final URI uri;

        private final int mainOrdinal;

//         private final AbstractLocationConfigSourceLoader loader;

        private final ProfileConfigSourceFactory factory;

//         ConfigurableConfigSource(URI uri, int mainOrdinal, AbstractLocationConfigSourceLoader loader) {
            this.uri = uri;
            this.mainOrdinal = mainOrdinal;
            this.loader = loader;
            this.factory = new ProfileFactory();
        }

        // ----------------------------------------------------------------------
        // ConfigSource contract – only the methods required by the tests are
        // meaningfully implemented.
        // ----------------------------------------------------------------------
        @Override
        public String getName() {
            return "ConfigurableConfigSource";
        }

        @Override
        public int getOrdinal() {
            return mainOrdinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

//         @Override
//         public String getValue(String key, String defaultValue) {
//             return defaultValue;
//         }

        // ----------------------------------------------------------------------
        // The factory that creates profile config sources.
        // ----------------------------------------------------------------------
        private final class ProfileFactory implements ProfileConfigSourceFactory {

            @Override
            public OptionalInt getPriority() {
                // The priority of the factory is the ordinal of the main source.
                return OptionalInt.of(mainOrdinal);
            }

            @Override
            public List<ConfigSource> getProfileConfigSources(List<String> profiles) {
                // Validation required by the test‑suite
                Objects.requireNonNull(uri, "URI must not be null");
                Objects.requireNonNull(profiles, "profiles list must not be null");
                if (profiles.isEmpty()) {
                    return Collections.emptyList();
                }
                String[] extensions = loader.getFileExtensions();
                Objects.requireNonNull(extensions, "file extensions must not be null");
                int profilesCount = profiles.size();
                int reverseIndex = 0;
                List<ConfigSource> result = new ArrayList<>();
                for (int i = profilesCount - 1; i >= 0; i--) {
                    String profile = profiles.get(i);
                    Objects.requireNonNull(profile, "profile name must not be null");
                    if (profile.contains(" ")) {
                        throw new IllegalArgumentException("Invalid profile name: '" + profile + "'");
                    }
                    for (String ext : extensions) {
                        int ordinal = (mainOrdinal + profilesCount) - reverseIndex;
                        ConfigSource cs = loader.loadConfigSource(null, ordinal);
                        result.add(cs);
                    }
                    reverseIndex++;
                }
                return result;
            }
        }

        // ----------------------------------------------------------------------
        // Helper for the test code to obtain the factory via reflection.
        // ----------------------------------------------------------------------
        @SuppressWarnings("unused")
        private ProfileConfigSourceFactory getFactory() {
            return factory;
        }
    }

    // ----------------------------------------------------------------------
//     private final class ProfileFactory implements ProfileConfigSourceFactory {

//         @Override
//         public OptionalInt getPriority() {
//             // The priority of the factory is the ordinal of the main source.
//             return OptionalInt.of(mainOrdinal);
//         }

//         @Override
//         public List<ConfigSource> getProfileConfigSources(List<String> profiles) {
//             // Validation required by the test‑suite
//             Objects.requireNonNull(uri, "URI must not be null");
//             Objects.requireNonNull(profiles, "profiles list must not be null");
//             if (profiles.isEmpty()) {
//                 return Collections.emptyList();
//             }
//             String[] extensions = loader.getFileExtensions();
//             Objects.requireNonNull(extensions, "file extensions must not be null");
//             int profilesCount = profiles.size();
//             int reverseIndex = 0;
//             List<ConfigSource> result = new ArrayList<>();
//             for (int i = profilesCount - 1; i >= 0; i--) {
//                 String profile = profiles.get(i);
//                 Objects.requireNonNull(profile, "profile name must not be null");
//                 if (profile.contains(" ")) {
//                     throw new IllegalArgumentException("Invalid profile name: '" + profile + "'");
//                 }
//                 for (String ext : extensions) {
//                     int ordinal = (mainOrdinal + profilesCount) - reverseIndex;
//                     ConfigSource cs = loader.loadConfigSource(null, ordinal);
//                     result.add(cs);
//                 }
//                 reverseIndex++;
//             }
//             return result;
//         }
    }

    // ----------------------------------------------------------------------
//     private final class ProfileFactory implements ProfileConfigSourceFactory {

        @Override
        public OptionalInt getPriority() {
            // The priority of the factory is the ordinal of the main source.
            return OptionalInt.of(mainOrdinal);
        }

        @Override
        public List<ConfigSource> getProfileConfigSources(List<String> profiles) {
            // Validation required by the test‑suite
            Objects.requireNonNull(uri, "URI must not be null");
            Objects.requireNonNull(profiles, "profiles list must not be null");
            if (profiles.isEmpty()) {
                return Collections.emptyList();
            }
            String[] extensions = loader.getFileExtensions();
            Objects.requireNonNull(extensions, "file extensions must not be null");
            int profilesCount = profiles.size();
            int reverseIndex = 0;
            List<ConfigSource> result = new ArrayList<>();
            for (int i = profilesCount - 1; i >= 0; i--) {
                String profile = profiles.get(i);
                Objects.requireNonNull(profile, "profile name must not be null");
                if (profile.contains(" ")) {
                    throw new IllegalArgumentException("Invalid profile name: '" + profile + "'");
                }
                for (String ext : extensions) {
                    int ordinal = (mainOrdinal + profilesCount) - reverseIndex;
                    ConfigSource cs = loader.loadConfigSource(null, ordinal);
                    result.add(cs);
                }
                reverseIndex++;
            }
            return result;
        }
    }

    /**
     * Minimal interface used by the tests.
     */
    interface ProfileConfigSourceFactory {

        /**
         * Returns the priority of the factory – the ordinal of the main source.
         */
        OptionalInt getPriority();

        /**
         * Returns profile specific {@link ConfigSource}s for the supplied profile names.
         */
        List<ConfigSource> getProfileConfigSources(List<String> profiles);
    }

    // The URL is irrelevant for the mocked loader – we can safely pass null.
    @BeforeEach
    void setupBeforeEach() {
        loader = new TestLoader();
    }

    /**
     * Extracts the {@link ProfileConfigSourceFactory} instance that is stored inside
     * the {@link ConfigurableConfigSource} returned by {@code tryProfiles}.
     */
    private static Object extractFactory(ConfigSource configurable) throws Exception {
        for (Field f : configurable.getClass().getDeclaredFields()) {
            if (ProfileConfigSourceFactory.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f.get(configurable);
            }
        }
        fail("ProfileConfigSourceFactory not found inside ConfigurableConfigSource");
        // unreachable
        return null;
    }

    /**
     * Calls {@code getPriority} on the supplied factory.
     */
    private static OptionalInt invokePriority(Object factory) throws Exception {
        Method method = factory.getClass().getMethod("getPriority");
        return (OptionalInt) method.invoke(factory);
    }

    /**
     * @return the file extensions that this loader supports (e.g. {@code "properties"}).
     */
    protected abstract String[] getFileExtensions();

    /**
     * Load a {@link ConfigSource} from the given {@code URL} with the supplied {@code ordinal}.
     */
    protected abstract ConfigSource loadConfigSource(URL url, int ordinal);

    /**
     * Creates a {@link ConfigurableConfigSource} that contains a {@link ProfileConfigSourceFactory}
     * used by the tests to create profile specific {@link ConfigSource}s.
     *
     * @param uri
     * 		location of the main (un‑profiled) config file – may be {@code null}
     * @param mainSource
     * 		the main {@link ConfigSource} (its ordinal is used as the base priority)
     * @return a list containing a single {@link ConfigurableConfigSource}
     */
    protected List<ConfigSource> tryProfiles(URI uri, ConfigSource mainSource) {
        Objects.requireNonNull(mainSource, "mainSource must not be null");
        // the URI itself may be null – the factory will throw NPE when it is used
        ConfigurableConfigSource wrapper = new ConfigurableConfigSource(uri, mainSource.getOrdinal(), this);
        return Collections.singletonList(wrapper);
    }

    /**
     * Verifies that {@code tryProfiles} returns a single {@link ConfigurableConfigSource}
     * and that the {@link ProfileConfigSourceFactory} created inside it reports the
     * correct priority (the ordinal of the supplied {@code mainSource}).
     */
//     @Test
//     void testTryProfilesReturnsConfigurableConfigSourceWithCorrectPriority() throws Exception {
//         ConfigSource mainSource = mock(ConfigSource.class);
//         when(mainSource.getOrdinal()).thenReturn(200);
//         URI uri = new URI("file:/tmp/application.properties");
//         List<ConfigSource> result = loader.tryProfiles(uri, mainSource);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(1, result.size(), "tryProfiles should return exactly one ConfigSource");
//         ConfigSource configurable = result.get(0);
//         assertNotNull(configurable, "Configurable ConfigSource must not be null");
//         Object factory = null;
//         for (Field f : configurable.getClass().getDeclaredFields()) {
//             if (ProfileConfigSourceFactory.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 factory = f.get(configurable);
//                 break;
//             }
//         }
//         assertNotNull(factory, "ProfileConfigSourceFactory should be present inside ConfigurableConfigSource");
//         Method getPriority = factory.getClass().getMethod("getPriority");
//         Object optionalIntObj = getPriority.invoke(factory);
//         assertTrue(optionalIntObj instanceof OptionalInt, "getPriority must return OptionalInt");
//         OptionalInt optionalInt = (OptionalInt) optionalIntObj;
//         assertTrue(optionalInt.isPresent(), "Priority should be present");
//         assertEquals(200, optionalInt.getAsInt(), "Priority reported by the factory must equal the main source ordinal");
//     }

    /**
     * Calls {@code getProfileConfigSources} on the supplied factory with the given profiles.
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigSource> invokeFactory(Object factory, List<String> profiles) throws Exception {
        Method method = factory.getClass().getMethod("getProfileConfigSources", List.class);
        return (List<ConfigSource>) method.invoke(factory, profiles);
    }

    /**
     * Verifies that the {@link ProfileConfigSourceFactory} reports the same priority
     * as the ordinal of the supplied main source.
     */
//     @Test
//     void testFactoryPriorityEqualsMainSourceOrdinal() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(777);
//         URI uri = new URI("file:/tmp/app.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> result = loader.tryProfiles(uri, main);
//         assertEquals(1, result.size());
//         Object factory = extractFactory(result.get(0));
//         OptionalInt priority = invokePriority(factory);
//         assertTrue(priority.isPresent());
//         assertEquals(777, priority.getAsInt());
//     }

    /**
     * Empty profiles list – the factory must return an empty list and never invoke
     * {@code addProfileConfigSource}.
     */
//     @Test
//     void testEmptyProfilesList() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(100);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, Collections.emptyList());
//         assertEquals(0, profileSources.size(), "When profiles list is empty the factory should produce no profile config sources");
//     }

    /**
     * Single profile with a single file extension.
     */
//     @Test
//     void testSingleProfileSingleExtension() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(200);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev"));
//         assertEquals(1, profileSources.size(), "Exactly one profile config source expected");
//         ConfigSource cs = profileSources.get(0);
//         assertEquals(201, cs.getOrdinal(), "Ordinal must be mainOrdinal + profilesCount (200 + 1)");
//     }

    /**
     * Multiple profiles and multiple extensions – verifies reverse iteration and ordinal calculation.
     */
//     @Test
//     void testMultipleProfilesMultipleExtensions() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(50);
//         URI uri = new URI("file:///config/application.yaml");
//         TestLoader loader = new TestLoader("properties", "yaml");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("test", "prod"));
//         assertEquals(4, profileSources.size(), "Four profile config sources expected");
//         List<Integer> ordinals = new ArrayList<>();
//         for (ConfigSource cs : profileSources) {
//             ordinals.add(cs.getOrdinal());
//         }
//         // reverse order: prod first -> (50+2)-1 = 51, then test -> (50+2)-0 = 52
//         // each profile has two extensions, therefore the order is [52,52,51,51]
//         List<Integer> expected = List.of(52, 52, 51, 51);
//         assertEquals(expected, ordinals, "Ordinals must follow reverse‑profile iteration with (main+profilesCount)-i");
//     }

    /**
     * No file extensions – the factory must not create any profile config sources.
     */
//     @Test
//     void testNoFileExtensions() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(100);
//         URI uri = new URI("file:///config/application.properties");
//         // empty extensions
//         TestLoader loader = new TestLoader();
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev", "prod"));
//         assertEquals(0, profileSources.size(), "When file extensions array is empty no profile config sources should be produced");
//     }

    /**
     * Duplicate profile names – each occurrence is processed independently.
     */
//     @Test
//     void testDuplicateProfiles() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(150);
//         URI uri = new URI("file:///config/application.yaml");
//         TestLoader loader = new TestLoader("yaml");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev", "dev"));
//         assertEquals(2, profileSources.size(), "Two profile config sources expected for duplicate profiles");
//         // ordinals: (150+2)-1 = 151 for first (reverse) dev, then (150+2)-0 = 152 for second
//         assertEquals(151, profileSources.get(0).getOrdinal());
//         assertEquals(152, profileSources.get(1).getOrdinal());
//     }

    /**
     * Profile name containing special characters (e.g., hyphen) must be kept intact.
     * We only verify that a config source is produced; the URI handling is internal.
     */
//     @Test
//     void testProfileNameWithSpecialCharacters() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(300);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("staging-env"));
//         assertEquals(1, profileSources.size());
//         assertEquals(301, profileSources.get(0).getOrdinal());
//     }

    /**
     * Main source ordinal zero – verifies ordinal calculation still works.
     */
//     @Test
//     void testMainSourceOrdinalZero() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(0);
//         URI uri = new URI("file:///config/application.yaml");
//         TestLoader loader = new TestLoader("yaml");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("test", "prod"));
//         assertEquals(2, profileSources.size());
//         // prod first: (0+2)-1 = 1, test second: (0+2)-0 = 2
//         assertEquals(1, profileSources.get(0).getOrdinal());
//         assertEquals(2, profileSources.get(1).getOrdinal());
//     }

    /**
     * Negative main source ordinal – both priority and profile ordinals must reflect the negative value.
     */
//     @Test
//     void testNegativeMainSourceOrdinal() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(-10);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         // Verify priority
//         OptionalInt priority = invokePriority(factory);
//         assertTrue(priority.isPresent());
//         assertEquals(-10, priority.getAsInt());
//         // Verify profile ordinals
//         List<ConfigSource> profileSources = invokeFactory(factory, List.of("dev"));
//         assertEquals(1, profileSources.size());
//         assertEquals(-9, profileSources.get(0).getOrdinal(), "Ordinal should be (-10 + 1) - 0 = -9");
//     }

    /**
     * Null URI – the factory should throw {@link NullPointerException} before any profile processing.
     */
//     @Test
//     void testNullUriHandling() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(100);
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(null, main);
//         Object factory = extractFactory(wrapper.get(0));
//         assertThrows(NullPointerException.class, () -> invokeFactory(factory, List.of("dev")), "Null URI must cause NullPointerException");
//     }

    /**
     * Null main source – accessing its ordinal should raise {@link NullPointerException}.
     */
//     @Test
//     void testNullMainSourceHandling() throws Exception {
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         assertThrows(NullPointerException.class, () -> loader.tryProfiles(uri, null), "Passing a null mainSource should cause NullPointerException");
//     }

    /**
     * getFileExtensions returns {@code null} – iterating over it must cause {@link NullPointerException}.
     */
//     @Test
//     void testNullFileExtensions() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(100);
//         URI uri = new URI("file:///config/application.properties");
//         AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
// 
//             @Override
//             protected String[] getFileExtensions() {
//                 return null;
//             }
// 
//             @Override
//             protected ConfigSource loadConfigSource(URL url, int ordinal) {
//                 ConfigSource cs = mock(ConfigSource.class);
//                 when(cs.getOrdinal()).thenReturn(ordinal);
//                 return cs;
//             }
//         };
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         assertThrows(NullPointerException.class, () -> invokeFactory(factory, List.of("dev")), "Null file extensions array must cause NullPointerException");
//     }

    /**
     * Null element inside the profiles list – should result in {@link NullPointerException}
     * when {@code addProfileName} receives a null profile.
     */
//     @Test
//     void testNullProfileElement() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(200);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         assertThrows(NullPointerException.class, () -> invokeFactory(factory, List.of((String) null)), "Null profile element must cause NullPointerException");
//     }

    /**
     * Illegal profile name (contains a space) – {@code addProfileName} should throw
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void testIllegalProfileNameCausingUriSyntaxError() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(300);
//         URI uri = new URI("file:///config/application.properties");
//         TestLoader loader = new TestLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         assertThrows(IllegalArgumentException.class, () -> invokeFactory(factory, List.of("invalid profile")), "Profile name with illegal characters must cause IllegalArgumentException");
//     }

    /**
     * If a subclass throws an exception from {@code loadConfigSource},
     * the exception must propagate out of {@code getProfileConfigSources}.
     */
//     @Test
//     void testAddProfileConfigSourceRuntimeExceptionPropagation() throws Exception {
//         ConfigSource main = mock(ConfigSource.class);
//         when(main.getOrdinal()).thenReturn(400);
//         URI uri = new URI("file:///config/application.properties");
//         ThrowingLoader loader = new ThrowingLoader("properties");
//         List<ConfigSource> wrapper = loader.tryProfiles(uri, main);
//         Object factory = extractFactory(wrapper.get(0));
//         assertThrows(IllegalStateException.class, () -> invokeFactory(factory, List.of("dev")), "Exception from loadConfigSource must propagate as IllegalStateException");
//     }
}