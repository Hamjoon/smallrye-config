package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import jakarta.annotation.Priority;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.SmallRyeConfigBuilder.SecretKeysHandlerWithName;
import org.eclipse.microprofile.config.Config;
// import org.eclipse.microprofile.config.spi.ConfigValue;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Simple {@link ConfigValue} mock that only returns the supplied value.
     */
    private static ConfigValue configValue(String value) {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getValue()).thenReturn(value);
        return cv;
    }

    @Test
    void testDefaultInterceptorsCountAndPriorities() {
        // Act
        List<InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
        // Assert the expected number of default interceptors (5 as per the source)
        assertEquals(5, interceptors.size(), "SmallRyeConfigBuilder should provide exactly 5 default interceptors");
        // Verify the priority of each interceptor in the order they are added
        // 1. Profile interceptor
        assertEquals(Priorities.LIBRARY + 200, interceptors.get(0).getPriority(), "First interceptor (profile) should have priority LIBRARY + 200");
        // 2. Relocate interceptor
        assertEquals((Priorities.LIBRARY + 200) - 1, interceptors.get(1).getPriority(), "Second interceptor (relocate) should have priority (LIBRARY + 200) - 1");
        // 3. Expression interceptor
        assertEquals(Priorities.LIBRARY + 300, interceptors.get(2).getPriority(), "Third interceptor (expression) should have priority LIBRARY + 300");
        // 4. Secret keys interceptor
        assertEquals(Priorities.LIBRARY + 100, interceptors.get(3).getPriority(), "Fourth interceptor (secret keys) should have priority LIBRARY + 100");
        // 5. Logging interceptor
        assertEquals(Priorities.LIBRARY + 250, interceptors.get(4).getPriority(), "Fifth interceptor (logging) should have priority LIBRARY + 250");
    }

    /**
     * Returns the value of a (possibly private) field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new AssertionError("Unable to read field '" + fieldName + "' from " + target, e);
        }
    }

    @Test
    void profileInterceptor_populatesBuilderWhenEmpty_andProfilePropertyPresent() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // SMALLRYE_CONFIG_PROFILE returns "dev"
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE)).thenReturn(configValue("dev"));
        // SMALLRYE_CONFIG_PROFILE_PARENT returns null
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(null);
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
        // ---- assert --------------------------------------------------
        // builder's profile list must now contain "dev"
        List<String> builderProfiles = builder.getProfiles();
        assertEquals(List.of("dev"), builderProfiles, "Builder should have collected the profile from the context");
        // the interceptor must hold the *same* list instance (see implementation)
        List<String> interceptorProfiles = getField(interceptor, "profiles");
        assertSame(builderProfiles, interceptorProfiles, "ProfileConfigSourceInterceptor must use the builder's profile list instance");
    }

    @Test
    void profileInterceptor_usesPrepopulatedProfiles_andDoesNotQueryContext() {
        // ---- arrange -------------------------------------------------
        // pre‑populate builder with a profile
        builder.withProfiles(List.of("prod"));
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // any call to context.proceed would be a test failure
        when(ctx.proceed(anyString())).thenThrow(new AssertionError("Context should not be consulted"));
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
        // ---- assert --------------------------------------------------
        List<String> builderProfiles = builder.getProfiles();
        assertEquals(List.of("prod"), builderProfiles, "Builder's pre‑populated profiles must stay unchanged");
        List<String> interceptorProfiles = getField(interceptor, "profiles");
        assertSame(builderProfiles, interceptorProfiles, "Interceptor must reuse the builder's existing profile list");
    }

    @Test
    void profileInterceptor_noProfileProperties_returnsEmptyList() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE)).thenReturn(null);
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(null);
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(0).getInterceptor(ctx);
        // ---- assert --------------------------------------------------
        assertTrue(builder.getProfiles().isEmpty(), "Builder's profile list must stay empty");
        List<String> interceptorProfiles = getField(interceptor, "profiles");
        assertTrue(interceptorProfiles.isEmpty(), "Interceptor must contain an empty profile list");
    }

    @Test
    void relocateInterceptor_singleProfileProperty_createsDefaultMappingOnly() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // iterator returns a single %dev.my.prop name
        when(ctx.iterateNames()).thenReturn(List.of("%dev.my.prop", "regular.prop").iterator());
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(1).getInterceptor(ctx);
        @SuppressWarnings("unchecked")
        Map<String, String> relocations = getField(interceptor, "relocations");
        // ---- assert --------------------------------------------------
        // default mapping must always be present
        assertEquals(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE, relocations.get(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE), "Default profile mapping must be present");
        // for a single‑profile property the implementation does **not** add a custom entry
        // (the map therefore contains only the default entry)
        assertEquals(1, relocations.size(), "Only the default relocation should be present for a single‑profile property");
    }

    @Test
    void relocateInterceptor_multipleProfileProperties_createsEntriesForEachProfile() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // two names that each contain two profiles (e.g. %dev%test.my.prop)
        when(ctx.iterateNames()).thenReturn(List.of("%dev%test.my.prop", "%dev%test.other").iterator());
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(1).getInterceptor(ctx);
        @SuppressWarnings("unchecked")
        Map<String, String> relocations = getField(interceptor, "relocations");
        // ---- assert --------------------------------------------------
        // default mapping must be present
        assertTrue(relocations.containsKey(SmallRyeConfig.SMALLRYE_CONFIG_PROFILE));
        // we expect at least the two specific relocations generated for each profile
        assertTrue(relocations.containsKey("%dev.my.prop") || relocations.containsKey("%dev%test.my.prop"), "Relocation map should contain entries for the discovered profiles");
        // map size must be greater than 1 (default + at least one generated entry)
        assertTrue(relocations.size() > 1, "Relocation map should contain more than the default entry");
    }

    @Test
    void expressionInterceptor_expressionsDisabled_createsInterceptorWithFlagFalse() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(configValue("false"));
        // No secret‑key handlers registered and discovery disabled
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(2).getInterceptor(ctx);
        boolean expressions = getField(interceptor, "expressions");
        @SuppressWarnings("unchecked")
        List<SecretKeysHandler> handlers = getField(interceptor, "secretKeysHandlers");
        // ---- assert --------------------------------------------------
        assertFalse(expressions, "Expressions must be disabled when the property is false");
        assertTrue(handlers.isEmpty(), "No secret‑key handlers should be added when discovery is disabled");
    }

    @Test
    void expressionInterceptor_expressionsEnabledByDefault_whenPropertyMissing() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        // No secret‑key handlers registered and discovery disabled
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(2).getInterceptor(ctx);
        boolean expressions = getField(interceptor, "expressions");
        // ---- assert --------------------------------------------------
        assertTrue(expressions, "Expressions must be enabled by default when the property is absent");
    }

    @Test
    void loggingInterceptor_enabled_whenPropertyTrue() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(configValue("true"));
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(4).getInterceptor(ctx);
        boolean enabled = getField(interceptor, "enabled");
        // ---- assert --------------------------------------------------
        assertTrue(enabled, "Logging interceptor must be enabled when the property is true");
    }

    @Test
    void loggingInterceptor_disabled_whenPropertyMissingOrFalse() {
        // ---- arrange -------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // property missing -> null
        when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(null);
        // ---- act -----------------------------------------------------
        List<InterceptorWithPriority> list = builder.getDefaultInterceptors();
        ConfigSourceInterceptor interceptor = list.get(4).getInterceptor(ctx);
        boolean enabled = getField(interceptor, "enabled");
        // ---- assert --------------------------------------------------
        assertFalse(enabled, "Logging interceptor must be disabled when the property is missing");
    }
}