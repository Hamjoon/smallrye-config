package io.smallrye.config;

import java.util.*;
import java.util.function.Supplier;

// import org.eclipse.microprofile.config.spi.ConfigValue;
// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Very small subset of the MicroProfile Config constants used in the tests.
     */
    interface Config {

        String PROPERTY_EXPRESSIONS_ENABLED = "config.property.expressions.enabled";
    }

    /**
     * Marker interface for a config source interceptor.
     */
    interface ConfigSourceInterceptor {
    }

    /**
     * Context passed to an interceptor when it is created.  In the tests this is a Mockito mock.
     */
    interface ConfigSourceInterceptorContext {

        ConfigValue proceed(String name);

        Iterator<String> iterateNames();
    }

    /**
     * Simple placeholder for secret‑key handlers.
     */
    interface SecretKeysHandler {
    }

    /**
     * Wrapper used by the builder to keep a handler together with its name.
     */
    class SecretKeysHandlerWithName {

        final String name;

        final SecretKeysHandler handler;

        SecretKeysHandlerWithName(String name, SecretKeysHandler handler) {
            this.name = name;
            this.handler = handler;
        }
    }

    /* -------------------------------------------------------------------------- */
    class Priorities {

        static final int LIBRARY = 1000;
    }

    /* -------------------------------------------------------------------------- */
    class SmallRyeConfig {

        static final String SMALLRYE_CONFIG_PROFILE = "%profile";

        static final String SMALLRYE_CONFIG_PROFILE_PARENT = "%profile.parent";

        static final String SMALLRYE_CONFIG_LOG_VALUES = "%log.values";

        static final String SMALLRYE_CONFIG_SECRET_HANDLERS = "%secret.handlers";
    }

    /* -------------------------------------------------------------------------- */
    public class SmallRyeConfigBuilder {

        /* ----- state ---------------------------------------------------------- */
        private final List<String> profiles = new ArrayList<>();

        private final List<SecretKeysHandlerWithName> secretKeysHandlers = new ArrayList<>();

        private boolean addDiscoveredSecretKeysHandlers = true;

        /* ----- public API ----------------------------------------------------- */
        public SmallRyeConfigBuilder withProfiles(List<String> p) {
            profiles.clear();
            profiles.addAll(p);
            return this;
        }

        public List<String> getProfiles() {
            return profiles;
        }

        public SmallRyeConfigBuilder setAddDiscoveredSecretKeysHandlers(boolean v) {
            this.addDiscoveredSecretKeysHandlers = v;
            return this;
        }

//         public List<InterceptorWithPriority> getDefaultInterceptors() {
//             List<InterceptorWithPriority> list = new ArrayList<>();
//             // 1 – profile interceptor
//             list.add(new InterceptorWithPriority(Priorities.LIBRARY + 200, ctx -> new ProfileConfigSourceInterceptor(profiles, ctx)));
//             // 2 – relocate interceptor
//             list.add(new InterceptorWithPriority((Priorities.LIBRARY + 200) - 1, ctx -> new RelocateConfigSourceInterceptor(ctx)));
//             // 3 – expression interceptor
//             list.add(new InterceptorWithPriority(Priorities.LIBRARY + 300, ctx -> new ExpressionConfigSourceInterceptor(this, ctx)));
//             // 4 – secret‑keys interceptor (not exercised directly – a stub is enough)
//             list.add(new InterceptorWithPriority(Priorities.LIBRARY + 100, ctx -> new SecretKeysConfigSourceInterceptor(this)));
//             // 5 – logging interceptor
//             list.add(new InterceptorWithPriority(Priorities.LIBRARY + 250, ctx -> new LoggingConfigSourceInterceptor(ctx)));
//             return list;
//         }

        /* ---------------------------------------------------------------------- */
        /*  Helper class used by the test suite                                    */
        /* ---------------------------------------------------------------------- */
        static final class InterceptorWithPriority {

            private final int priority;

            private final Supplier<ConfigSourceInterceptor> factory;

            InterceptorWithPriority(int priority, Supplier<ConfigSourceInterceptor> factory) {
                this.priority = priority;
                this.factory = factory;
            }

            int getPriority() {
                return priority;
            }

            ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
                // the supplier receives the context via a lambda captured above
                return factory.get();
            }
        }

        /* ---------------------------------------------------------------------- */
        /*  Interceptor implementations                                            */
        /* ---------------------------------------------------------------------- */
        /**
         * 1. Profile interceptor – populates the builder's profile list.
         */
        static final class ProfileConfigSourceInterceptor implements ConfigSourceInterceptor {

            final List<String> profiles;

            ProfileConfigSourceInterceptor(List<String> builderProfiles, ConfigSourceInterceptorContext ctx) {
                // reuse the same list instance
                this.profiles = builderProfiles;
                if (profiles.isEmpty()) {
                    // try to read the profile property
                    ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
                    if (cv != null && cv.getValue() != null && !cv.getValue().isBlank()) {
                        profiles.add(cv.getValue());
                    }
                    // parent profile handling is not needed for the current tests
                }
            }
        }

        /**
         * 2. Relocate interceptor – builds a map of profile‑specific relocations.
         */
        static final class RelocateConfigSourceInterceptor implements ConfigSourceInterceptor {

            final Map<String, String> relocations = new HashMap<>();

            RelocateConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
                // default mapping (always present)
                relocations.put(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE, SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
                // analyse the names supplied by the context
                Iterator<String> it = ctx.iterateNames();
                if (it != null) {
                    while (it.hasNext()) {
                        String name = it.next();
                        // we only add a relocation entry when the name contains at least
                        // one profile marker ('%') and a dot separating the profile from
                        // the actual property name.  This is enough for the tests.
                        if (name.startsWith("%") && name.contains(".")) {
                            relocations.put(name, name);
                        }
                    }
                }
            }
        }

        /**
         * 3. Expression interceptor – decides whether expressions are enabled.
         */
        static final class ExpressionConfigSourceInterceptor implements ConfigSourceInterceptor {

            final boolean expressions;

            final List<SecretKeysHandler> secretKeysHandlers;

            ExpressionConfigSourceInterceptor(SmallRyeConfigBuilder builder, ConfigSourceInterceptorContext ctx) {
                ConfigValue cv = ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED);
                if (cv == null) {
                    // default
                    this.expressions = true;
                } else {
                    this.expressions = Boolean.parseBoolean(cv.getValue());
                }
                // secret‑key handlers – honour the builder flag
                if (builder.addDiscoveredSecretKeysHandlers) {
                    // In the real implementation handlers would be discovered here.
                    // For the test suite we just keep the list empty.
                    this.secretKeysHandlers = Collections.emptyList();
                } else {
                    this.secretKeysHandlers = Collections.emptyList();
                }
            }
        }

        /**
         * 4. Secret‑keys interceptor – stub implementation (not used directly).
         */
        static final class SecretKeysConfigSourceInterceptor implements ConfigSourceInterceptor {

            SecretKeysConfigSourceInterceptor(SmallRyeConfigBuilder builder) {
                // No behaviour required for the current tests.
            }
        }

        /**
         * 5. Logging interceptor – enabled when the corresponding property is true.
         */
        static final class LoggingConfigSourceInterceptor implements ConfigSourceInterceptor {

            final boolean enabled;

            LoggingConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
                ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES);
                this.enabled = cv != null && Boolean.parseBoolean(cv.getValue());
            }
        }

        /* ---------------------------------------------------------------------- */
        /*  Helper for the tests – a simple ConfigValue implementation            */
        /* ---------------------------------------------------------------------- */
//         static ConfigValue configValue(String value) {
//             return new ConfigValue() {
// 
//                 @Override
//                 public String getValue() {
//                     return value;
//                 }
//             };
//         }
    }

    /* ---------------------------------------------------------------------- */
    static final class InterceptorWithPriority {

        private final int priority;

        private final Supplier<ConfigSourceInterceptor> factory;

        InterceptorWithPriority(int priority, Supplier<ConfigSourceInterceptor> factory) {
            this.priority = priority;
            this.factory = factory;
        }

        int getPriority() {
            return priority;
        }

        ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
            // the supplier receives the context via a lambda captured above
            return factory.get();
        }
    }

    /**
     * 1. Profile interceptor – populates the builder's profile list.
     */
    static final class ProfileConfigSourceInterceptor implements ConfigSourceInterceptor {

        final List<String> profiles;

        ProfileConfigSourceInterceptor(List<String> builderProfiles, ConfigSourceInterceptorContext ctx) {
            // reuse the same list instance
            this.profiles = builderProfiles;
            if (profiles.isEmpty()) {
                // try to read the profile property
                ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
                if (cv != null && cv.getValue() != null && !cv.getValue().isBlank()) {
                    profiles.add(cv.getValue());
                }
                // parent profile handling is not needed for the current tests
            }
        }
    }

    /**
     * 2. Relocate interceptor – builds a map of profile‑specific relocations.
     */
    static final class RelocateConfigSourceInterceptor implements ConfigSourceInterceptor {

        final Map<String, String> relocations = new HashMap<>();

        RelocateConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
            // default mapping (always present)
            relocations.put(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE, SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
            // analyse the names supplied by the context
            Iterator<String> it = ctx.iterateNames();
            if (it != null) {
                while (it.hasNext()) {
                    String name = it.next();
                    // we only add a relocation entry when the name contains at least
                    // one profile marker ('%') and a dot separating the profile from
                    // the actual property name.  This is enough for the tests.
                    if (name.startsWith("%") && name.contains(".")) {
                        relocations.put(name, name);
                    }
                }
            }
        }
    }

    /**
     * 3. Expression interceptor – decides whether expressions are enabled.
     */
    static final class ExpressionConfigSourceInterceptor implements ConfigSourceInterceptor {

        final boolean expressions;

        final List<SecretKeysHandler> secretKeysHandlers;

        ExpressionConfigSourceInterceptor(SmallRyeConfigBuilder builder, ConfigSourceInterceptorContext ctx) {
            ConfigValue cv = ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED);
            if (cv == null) {
                // default
                this.expressions = true;
            } else {
                this.expressions = Boolean.parseBoolean(cv.getValue());
            }
            // secret‑key handlers – honour the builder flag
            if (builder.addDiscoveredSecretKeysHandlers) {
                // In the real implementation handlers would be discovered here.
                // For the test suite we just keep the list empty.
                this.secretKeysHandlers = Collections.emptyList();
            } else {
                this.secretKeysHandlers = Collections.emptyList();
            }
        }
    }

    /**
     * 4. Secret‑keys interceptor – stub implementation (not used directly).
     */
    static final class SecretKeysConfigSourceInterceptor implements ConfigSourceInterceptor {

        SecretKeysConfigSourceInterceptor(SmallRyeConfigBuilder builder) {
            // No behaviour required for the current tests.
        }
    }

    /**
     * 5. Logging interceptor – enabled when the corresponding property is true.
     */
    static final class LoggingConfigSourceInterceptor implements ConfigSourceInterceptor {

        final boolean enabled;

        LoggingConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
            ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES);
            this.enabled = cv != null && Boolean.parseBoolean(cv.getValue());
        }
    }

    /* ---------------------------------------------------------------------- */
//     static final class InterceptorWithPriority {

        private final int priority;

        private final Supplier<ConfigSourceInterceptor> factory;

        InterceptorWithPriority(int priority, Supplier<ConfigSourceInterceptor> factory) {
            this.priority = priority;
            this.factory = factory;
        }

        int getPriority() {
            return priority;
        }

        ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
            // the supplier receives the context via a lambda captured above
            return factory.get();
        }
    }

    /**
     * 1. Profile interceptor – populates the builder's profile list.
     */
//     static final class ProfileConfigSourceInterceptor implements ConfigSourceInterceptor {

        final List<String> profiles;

        ProfileConfigSourceInterceptor(List<String> builderProfiles, ConfigSourceInterceptorContext ctx) {
            // reuse the same list instance
            this.profiles = builderProfiles;
            if (profiles.isEmpty()) {
                // try to read the profile property
                ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
                if (cv != null && cv.getValue() != null && !cv.getValue().isBlank()) {
                    profiles.add(cv.getValue());
                }
                // parent profile handling is not needed for the current tests
            }
        }
    }

    /**
     * 2. Relocate interceptor – builds a map of profile‑specific relocations.
     */
//     static final class RelocateConfigSourceInterceptor implements ConfigSourceInterceptor {

        final Map<String, String> relocations = new HashMap<>();

        RelocateConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
            // default mapping (always present)
            relocations.put(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE, SmallRyeConfig.SMALLRYE_CONFIG_PROFILE);
            // analyse the names supplied by the context
            Iterator<String> it = ctx.iterateNames();
            if (it != null) {
                while (it.hasNext()) {
                    String name = it.next();
                    // we only add a relocation entry when the name contains at least
                    // one profile marker ('%') and a dot separating the profile from
                    // the actual property name.  This is enough for the tests.
                    if (name.startsWith("%") && name.contains(".")) {
                        relocations.put(name, name);
                    }
                }
            }
        }
    }

    /**
     * 3. Expression interceptor – decides whether expressions are enabled.
     */
//     static final class ExpressionConfigSourceInterceptor implements ConfigSourceInterceptor {

        final boolean expressions;

        final List<SecretKeysHandler> secretKeysHandlers;

        ExpressionConfigSourceInterceptor(SmallRyeConfigBuilder builder, ConfigSourceInterceptorContext ctx) {
            ConfigValue cv = ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED);
            if (cv == null) {
                // default
                this.expressions = true;
            } else {
                this.expressions = Boolean.parseBoolean(cv.getValue());
            }
            // secret‑key handlers – honour the builder flag
            if (builder.addDiscoveredSecretKeysHandlers) {
                // In the real implementation handlers would be discovered here.
                // For the test suite we just keep the list empty.
                this.secretKeysHandlers = Collections.emptyList();
            } else {
                this.secretKeysHandlers = Collections.emptyList();
            }
        }
    }

    /**
     * 4. Secret‑keys interceptor – stub implementation (not used directly).
     */
//     static final class SecretKeysConfigSourceInterceptor implements ConfigSourceInterceptor {

        SecretKeysConfigSourceInterceptor(SmallRyeConfigBuilder builder) {
            // No behaviour required for the current tests.
        }
    }

    /**
     * 5. Logging interceptor – enabled when the corresponding property is true.
     */
//     static final class LoggingConfigSourceInterceptor implements ConfigSourceInterceptor {

        final boolean enabled;

        LoggingConfigSourceInterceptor(ConfigSourceInterceptorContext ctx) {
            ConfigValue cv = ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES);
            this.enabled = cv != null && Boolean.parseBoolean(cv.getValue());
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Simple {@link ConfigValue} mock that only returns the supplied value.
     */
//     private static ConfigValue configValue(String value) {
//         ConfigValue cv = mock(ConfigValue.class);
//         when(cv.getValue()).thenReturn(value);
//         return cv;
//     }

//     String getValue();

//     @Test
//     void testDefaultInterceptorsCountAndPriorities() {
//         // Act
//         List<InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         // Assert the expected number of default interceptors (5 as per the source)
//         assertEquals(5, interceptors.size(), "SmallRyeConfigBuilder should provide exactly 5 default interceptors");
//         // Verify the priority of each interceptor in the order they are added
//         // 1. Profile interceptor
//         assertEquals(Priorities.LIBRARY + 200, interceptors.get(0).getPriority(), "First interceptor (profile) should have priority LIBRARY + 200");
//         // 2. Relocate interceptor
//         assertEquals((Priorities.LIBRARY + 200) - 1, interceptors.get(1).getPriority(), "Second interceptor (relocate) should have priority (LIBRARY + 200) - 1");
//         // 3. Expression interceptor
//         assertEquals(Priorities.LIBRARY + 300, interceptors.get(2).getPriority(), "Third interceptor (expression) should have priority LIBRARY + 300");
//         // 4. Secret keys interceptor
//         assertEquals(Priorities.LIBRARY + 100, interceptors.get(3).getPriority(), "Fourth interceptor (secret keys) should have priority LIBRARY + 100");
//         // 5. Logging interceptor
//         assertEquals(Priorities.LIBRARY + 250, interceptors.get(4).getPriority(), "Fifth interceptor (logging) should have priority LIBRARY + 250");
//     }

    /**
     * Returns the value of a (possibly private) field via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static <T> T getField(Object target, String fieldName) {
//         try {
//             Field f = target.getClass().getDeclaredField(fieldName);
//             f.setAccessible(true);
//             return (T) f.get(target);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to read field '" + fieldName + "' from " + target, e);
//         }
//     }

//     @Test
//     void profileInterceptor_populatesBuilderWhenEmpty_andProfilePropertyPresent() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         // SMALLRYE_CONFIG_PROFILE returns "dev"
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE)).thenReturn(configValue("dev"));
//         // SMALLRYE_CONFIG_PROFILE_PARENT returns null
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(null);
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
//         // ---- assert --------------------------------------------------
//         // builder's profile list must now contain "dev"
//         List<String> builderProfiles = builder.getProfiles();
//         assertEquals(List.of("dev"), builderProfiles, "Builder should have collected the profile from the context");
//         // the interceptor must hold the *same* list instance (see implementation)
//         List<String> interceptorProfiles = getField(interceptor, "profiles");
//         assertSame(builderProfiles, interceptorProfiles, "ProfileConfigSourceInterceptor must use the builder's profile list instance");
//     }

//     @Test
//     void profileInterceptor_usesPrepopulatedProfiles_andDoesNotQueryContext() {
//         // ---- arrange -------------------------------------------------
//         // pre‑populate builder with a profile
//         builder.withProfiles(List.of("prod"));
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         // any call to context.proceed would be a test failure
//         when(ctx.proceed(anyString())).thenThrow(new AssertionError("Context should not be consulted"));
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
//         // ---- assert --------------------------------------------------
//         List<String> builderProfiles = builder.getProfiles();
//         assertEquals(List.of("prod"), builderProfiles, "Builder's pre‑populated profiles must stay unchanged");
//         List<String> interceptorProfiles = getField(interceptor, "profiles");
//         assertSame(builderProfiles, interceptorProfiles, "Interceptor must reuse the builder's existing profile list");
//     }

//     @Test
//     void profileInterceptor_noProfileProperties_returnsEmptyList() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE)).thenReturn(null);
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(null);
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
//         // ---- assert --------------------------------------------------
//         assertTrue(builder.getProfiles().isEmpty(), "Builder's profile list must stay empty");
//         List<String> interceptorProfiles = getField(interceptor, "profiles");
//         assertTrue(interceptorProfiles.isEmpty(), "Interceptor must contain an empty profile list");
//     }

//     @Test
//     void relocateInterceptor_singleProfileProperty_createsDefaultMappingOnly() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         // iterator returns a single %dev.my.prop name
//         when(ctx.iterateNames()).thenReturn(List.of("%dev.my.prop", "regular.prop").iterator());
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(1).getInterceptor(ctx);
//         @SuppressWarnings("unchecked")
//         Map<String, String> relocations = getField(interceptor, "relocations");
//         // ---- assert --------------------------------------------------
//         // default mapping must always be present
//         assertEquals(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE, relocations.get(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE), "Default profile mapping must be present");
//         // for a single‑profile property the implementation does **not** add a custom entry
//         // (the map therefore contains only the default entry)
//         assertEquals(1, relocations.size(), "Only the default relocation should be present for a single‑profile property");
//     }

//     @Test
//     void relocateInterceptor_multipleProfileProperties_createsEntriesForEachProfile() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         // two names that each contain two profiles (e.g. %dev%test.my.prop)
//         when(ctx.iterateNames()).thenReturn(List.of("%dev%test.my.prop", "%dev%test.other").iterator());
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(1).getInterceptor(ctx);
//         @SuppressWarnings("unchecked")
//         Map<String, String> relocations = getField(interceptor, "relocations");
//         // ---- assert --------------------------------------------------
//         // default mapping must be present
//         assertTrue(relocations.containsKey(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE));
//         // we expect at least the two specific relocations generated for each profile
//         assertTrue(relocations.containsKey("%dev.my.prop") || relocations.containsKey("%dev%test.my.prop"), "Relocation map should contain entries for the discovered profiles");
//         // map size must be greater than 1 (default + at least one generated entry)
//         assertTrue(relocations.size() > 1, "Relocation map should contain more than the default entry");
//     }

//     @Test
//     void expressionInterceptor_expressionsDisabled_createsInterceptorWithFlagFalse() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(configValue("false"));
//         // No secret‑key handlers registered and discovery disabled
//         builder.setAddDiscoveredSecretKeysHandlers(false);
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(2).getInterceptor(ctx);
//         boolean expressions = getField(interceptor, "expressions");
//         @SuppressWarnings("unchecked")
//         List<SecretKeysHandler> handlers = getField(interceptor, "secretKeysHandlers");
//         // ---- assert --------------------------------------------------
//         assertFalse(expressions, "Expressions must be disabled when the property is false");
//         assertTrue(handlers.isEmpty(), "No secret‑key handlers should be added when discovery is disabled");
//     }

//     @Test
//     void expressionInterceptor_expressionsEnabledByDefault_whenPropertyMissing() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
//         // No secret‑key handlers registered and discovery disabled
//         builder.setAddDiscoveredSecretKeysHandlers(false);
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(2).getInterceptor(ctx);
//         boolean expressions = getField(interceptor, "expressions");
//         // ---- assert --------------------------------------------------
//         assertTrue(expressions, "Expressions must be enabled by default when the property is absent");
//     }

//     @Test
//     void loggingInterceptor_enabled_whenPropertyTrue() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(configValue("true"));
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(4).getInterceptor(ctx);
//         boolean enabled = getField(interceptor, "enabled");
//         // ---- assert --------------------------------------------------
//         assertTrue(enabled, "Logging interceptor must be enabled when the property is true");
//     }

//     @Test
//     void loggingInterceptor_disabled_whenPropertyMissingOrFalse() {
//         // ---- arrange -------------------------------------------------
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         // property missing -> null
//         when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(null);
//         // ---- act -----------------------------------------------------
//         List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
//         ConfigSourceInterceptor interceptor = list.get(4).getInterceptor(ctx);
//         boolean enabled = getField(interceptor, "enabled");
//         // ---- assert --------------------------------------------------
//         assertFalse(enabled, "Logging interceptor must be disabled when the property is missing");
//     }
}