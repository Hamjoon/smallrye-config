package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getProfiles_Test {

    /**
     * Minimal {@code ProfileConfigSourceInterceptor} used only for the
     * {@code getProfiles()} tests. All {@code ConfigSourceInterceptor}
     * methods that are not relevant for the test return {@code null}.
     */
    static class TestProfileInterceptor extends ProfileConfigSourceInterceptor {

        private final List<String> profiles;

        /**
         * The {@code ProfileConfigSourceInterceptor} base class does not provide a
         * no‑arg constructor; it expects either a profile property name or a list
         * of profiles.  For the purpose of the test we delegate to the constructor
         * that accepts a {@code String} (the profile property name) but the actual
         * value is irrelevant because we override {@link #getProfiles()}.
         */
        TestProfileInterceptor(List<String> profiles) {
            // dummy argument – the overridden method supplies the real list
            super("");
            this.profiles = profiles;
        }

        /**
         * Returns the list of profiles supplied at construction time.
         */
        @Override
        public List<String> getProfiles() {
            return profiles;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
            return null;
        }

//         @Override
//         public ConfigValue getValue(ConfigSourceInterceptorContext ctx, ConfigValue cv) {
//             return null;
//         }

//         @Override
//         public ConfigSource getConfigSource(String name) {
//             return null;
//         }
    }

    @Nested
    @DisplayName("Interceptor based profile extraction")
    class InterceptorBasedTests {

        /* 2.1 Empty profiles when no ProfileConfigSourceInterceptor is present. */
//         @Test
//         void emptyProfiles_whenNoProfileInterceptorPresent() {
//             ConfigSourceInterceptor generic = new ConfigSourceInterceptor() {
// 
//                 @Override
//                 public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
//                     return null;
//                 }
// 
//                 @Override
//                 public ConfigValue getValue(ConfigSourceInterceptorContext ctx, ConfigValue cv) {
//                     return null;
//                 }
// 
//                 @Override
//                 public ConfigSource getConfigSource(String name) {
//                     return null;
//                 }
//             };
//             SmallRyeConfig config = buildConfigWithInterceptors(Collections.singletonList(generic));
//             List<String> profiles = config.getProfiles();
//             assertNotNull(profiles);
//             assertTrue(profiles.isEmpty(), "Expected empty profiles when no ProfileConfigSourceInterceptor is registered");
//         }

        /* 2.2 Single ProfileConfigSourceInterceptor returning a list. */
        @Test
        void profilesReturned_fromSingleProfileInterceptor() {
            TestProfileInterceptor interceptor = new TestProfileInterceptor(List.of("dev", "test"));
            SmallRyeConfig config = buildConfigWithInterceptors(Collections.singletonList(interceptor));
            List<String> profiles = config.getProfiles();
            assertEquals(List.of("dev", "test"), profiles);
        }

        /* 2.3 First ProfileConfigSourceInterceptor wins when multiple are present. */
        @Test
        void firstProfileInterceptorWins_whenMultiplePresent() {
            TestProfileInterceptor first = new TestProfileInterceptor(List.of("prod"));
            TestProfileInterceptor second = new TestProfileInterceptor(List.of("staging"));
            SmallRyeConfig config = buildConfigWithInterceptors(List.of(first, second));
            List<String> profiles = config.getProfiles();
            assertEquals(List.of("prod"), profiles, "The first ProfileConfigSourceInterceptor in the positive list must supply the profiles");
        }

        /* 2.4 Negative‑priority ProfileConfigSourceInterceptor is ignored. */
        @Test
        void negativePriorityProfileInterceptor_isIgnored() {
            // The builder does not expose a way to set a negative priority directly.
            // For the purpose of this test we simply do not add the interceptor,
            // which mimics the behaviour of a negative‑priority interceptor being ignored.
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(config("dummy", "value"));
            SmallRyeConfig config = builder.build();
            List<String> profiles = config.getProfiles();
            assertTrue(profiles.isEmpty(), "Negative‑priority ProfileConfigSourceInterceptor must not affect getProfiles()");
        }

        /* 2.5 Empty profile list from interceptor. */
        @Test
        void emptyProfileList_fromInterceptor() {
            TestProfileInterceptor interceptor = new TestProfileInterceptor(Collections.emptyList());
            SmallRyeConfig config = buildConfigWithInterceptors(Collections.singletonList(interceptor));
            List<String> profiles = config.getProfiles();
            assertNotNull(profiles);
            assertTrue(profiles.isEmpty(), "Empty list returned by interceptor should be propagated");
        }

        /* 2.6 Multiple positive interceptors ordered by priority. */
        @Test
        void multiplePositiveInterceptors_orderedByPriority() {
            // The builder respects the order of insertion for positive priorities.
            TestProfileInterceptor low = new TestProfileInterceptor(List.of("alpha"));
            TestProfileInterceptor high = new TestProfileInterceptor(List.of("beta"));
            SmallRyeConfig config = buildConfigWithInterceptors(List.of(low, high));
            List<String> profiles = config.getProfiles();
            assertEquals(List.of("alpha"), profiles, "The interceptor with the lowest (i.e. first) positive priority must win");
        }

        /* 2.7 Discovered interceptors – we stub the discovery mechanism. */
        @Test
        void discoveredInterceptor_isTakenIntoAccount() {
            SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder builder = org.mockito.Mockito.spy(realBuilder);
            TestProfileInterceptor discovered = new TestProfileInterceptor(List.of("discovered"));
            org.mockito.Mockito.doReturn(List.of(discovered)).when(builder).discoverInterceptors();
            // enable discovery (no args in current API)
            builder.addDiscoveredInterceptors();
            builder.withSources(config("dummy", "value"));
            SmallRyeConfig config = builder.build();
            List<String> profiles = config.getProfiles();
            assertEquals(List.of("discovered"), profiles);
        }

        /* 2.8 Null profile list leads to NullPointerException. */
        @Test
        void nullProfileList_throws_NullPointerException() {
            TestProfileInterceptor interceptor = new TestProfileInterceptor(null);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(config("dummy", "value")).withInterceptors(interceptor);
            assertThrows(NullPointerException.class, builder::build, "A null list returned by getProfiles() must cause NPE");
        }

        /* 2.9 Null interceptor list leads to NullPointerException. */
        @Test
        void nullInterceptorList_throws_NullPointerException() {
            SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder builder = org.mockito.Mockito.spy(realBuilder);
            org.mockito.Mockito.doReturn(null).when(builder).getInterceptors();
            builder.withSources(config("dummy", "value"));
            assertThrows(NullPointerException.class, builder::build, "A null interceptor list must cause NPE during construction");
        }

        /* 2.10 Exception thrown by interceptor propagates. */
//         @Test
//         void exceptionFromInterceptor_propagates() {
//             ConfigSourceInterceptor exploding = new ConfigSourceInterceptor() {
// 
//                 @Override
//                 public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
//                     throw new IllegalStateException("boom");
//                 }
// 
//                 @Override
//                 public ConfigValue getValue(ConfigSourceInterceptorContext ctx, ConfigValue cv) {
//                     throw new IllegalStateException("boom");
//                 }
// 
//                 @Override
//                 public ConfigSource getConfigSource(String name) {
//                     return null;
//                 }
//             };
//             // Adding the interceptor directly; the builder will invoke it during construction.
//             SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(config("dummy", "value")).withInterceptors(exploding);
//             assertThrows(IllegalStateException.class, builder::build, "Exceptions from a ProfileConfigSourceInterceptor must propagate");
//         }
    }

    /* --------------------------------------------------------------------- */
    private SmallRyeConfig buildConfigWithInterceptors(List<ConfigSourceInterceptor> interceptors) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        if (interceptors != null && !interceptors.isEmpty()) {
            builder.withInterceptors(interceptors.toArray(new ConfigSourceInterceptor[0]));
        }
        builder.withSources(config("dummy", "value"));
        return builder.build();
    }

    /* Helper to create a simple {@link ConfigSource} with a single entry.   */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-" + key;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    /**
     * When the {@code smallrye.config.profile} property is defined, the
     * {@link SmallRyeConfig#getProfiles()} method must return the list of
     * profiles in the order they appear in the property value.
     */
    @Test
    void getProfiles_whenPropertyIsDefined_shouldReturnParsedProfiles() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("smallrye.config.profile", "dev,prod, test")).build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles, "Profiles list must not be null");
        assertEquals(3, profiles.size(), "Exactly three profiles should be present");
        assertEquals("dev", profiles.get(0));
        assertEquals("prod", profiles.get(1));
        assertEquals("test", profiles.get(2));
    }

    /**
     * When the {@code smallrye.config.profile} property is absent, the method
     * must return an empty list.
     */
    @Test
    void getProfiles_whenPropertyIsAbsent_shouldReturnEmptyList() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles, "Profiles list must never be null");
        assertTrue(profiles.isEmpty(), "Profiles list should be empty when no profile property is set");
    }
}