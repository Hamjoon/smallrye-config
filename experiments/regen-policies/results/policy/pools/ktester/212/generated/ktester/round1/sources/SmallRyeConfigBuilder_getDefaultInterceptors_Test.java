package io.smallrye.config;

import jakarta.annotation.Priority;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_PROFILE;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_PROFILE_PARENT;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_SECRET_HANDLERS;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for every test – the class has a public no‑arg ctor.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

    /**
     * Extract the {@code expressionsEnabled} flag from {@link ExpressionConfigSourceInterceptor}.
     */
    private static boolean getExpressionsEnabled(ExpressionConfigSourceInterceptor i) throws Exception {
        Field f = ExpressionConfigSourceInterceptor.class.getDeclaredField("expressionsEnabled");
        f.setAccessible(true);
        return (boolean) f.get(i);
    }

    /**
     * Extract the {@code enabled} flag from {@link LoggingConfigSourceInterceptor}.
     */
    private static boolean getLoggingEnabled(LoggingConfigSourceInterceptor i) throws Exception {
        Field f = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        f.setAccessible(true);
        return (boolean) f.get(i);
    }

    private static Stream<Arguments> profileInterceptorProvider() {
        // case 1 – profiles.isEmpty() true, parent and profile properties present
        ConfigSourceInterceptorContext ctx1 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue parentVal = mock(ConfigValue.class);
        when(parentVal.getValue()).thenReturn("%dev%test");
        ConfigValue profileVal = mock(ConfigValue.class);
        when(profileVal.getValue()).thenReturn("prod");
        when(ctx1.proceed(SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(parentVal);
        when(ctx1.proceed(SMALLRYE_CONFIG_PROFILE)).thenReturn(profileVal);
        when(ctx1.proceed(anyString())).thenAnswer(inv -> null);
        // case 2 – builder already has a profile, no lookup performed
        ConfigSourceInterceptorContext ctx2 = mock(ConfigSourceInterceptorContext.class);
        when(ctx2.proceed(anyString())).thenReturn(null);
        // case 3 – null profile value leads to NPE
        ConfigSourceInterceptorContext ctx3 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue nullParent = mock(ConfigValue.class);
        when(nullParent.getValue()).thenReturn(null);
        when(ctx3.proceed(SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(nullParent);
        when(ctx3.proceed(SMALLRYE_CONFIG_PROFILE)).thenReturn(null);
        when(ctx3.proceed(anyString())).thenReturn(null);
        return Stream.of(Arguments.of("profiles.isEmpty() true – parent %dev%test and profile prod", ctx1, null, List.of("dev", "test", "prod"), false), Arguments.of("profiles already populated – no modification", ctx2, List.of("already"), List.of("already"), false), Arguments.of("null profile value causes NPE", ctx3, null, null, true));
    }

    private static Stream<Arguments> relocateInterceptorProvider() {
        // case 1 – multiple profiles
        Iterator<String> iterator1 = List.of("%dev.foo", "%dev%test.bar", "normal.key").iterator();
        ConfigSourceInterceptorContext ctx1 = mock(ConfigSourceInterceptorContext.class);
        when(ctx1.iterateNames()).thenReturn(iterator1);
        when(ctx1.proceed(anyString())).thenReturn(null);
        Map<String, String> expected1 = new LinkedHashMap<>();
        expected1.put(SMALLRYE_CONFIG_PROFILE, Config.PROFILE);
        expected1.put("%dev.bar", "%dev%test.bar");
        expected1.put("%test.bar", "%dev%test.bar");
        // case 2 – single profile
        Iterator<String> iterator2 = List.of("%prod.key").iterator();
        ConfigSourceInterceptorContext ctx2 = mock(ConfigSourceInterceptorContext.class);
        when(ctx2.iterateNames()).thenReturn(iterator2);
        when(ctx2.proceed(anyString())).thenReturn(null);
        Map<String, String> expected2 = new LinkedHashMap<>();
        expected2.put(SMALLRYE_CONFIG_PROFILE, Config.PROFILE);
        // case 3 – empty iterator
        Iterator<String> iterator3 = Collections.emptyIterator();
        ConfigSourceInterceptorContext ctx3 = mock(ConfigSourceInterceptorContext.class);
        when(ctx3.iterateNames()).thenReturn(iterator3);
        when(ctx3.proceed(anyString())).thenReturn(null);
        Map<String, String> expected3 = new LinkedHashMap<>();
        expected3.put(SMALLRYE_CONFIG_PROFILE, Config.PROFILE);
        // case 4 – duplicate relocation handling
        Iterator<String> iterator4 = List.of("%dev%test.foo", "%dev.foo").iterator();
        ConfigSourceInterceptorContext ctx4 = mock(ConfigSourceInterceptorContext.class);
        when(ctx4.iterateNames()).thenReturn(iterator4);
        when(ctx4.proceed(anyString())).thenReturn(null);
        Map<String, String> expected4 = new LinkedHashMap<>();
        expected4.put(SMALLRYE_CONFIG_PROFILE, Config.PROFILE);
        expected4.put("%dev.foo", "%dev%test.foo");
        expected4.put("%test.foo", "%dev%test.foo");
        // case 5 – malformed name (exception is asserted elsewhere)
        Iterator<String> iterator5 = List.of("%").iterator();
        ConfigSourceInterceptorContext ctx5 = mock(ConfigSourceInterceptorContext.class);
        when(ctx5.iterateNames()).thenReturn(iterator5);
        when(ctx5.proceed(anyString())).thenReturn(null);
        return Stream.of(Arguments.of("multiple profiles – map contains specific relocations", ctx1, expected1), Arguments.of("single profile – only default relocation", ctx2, expected2), Arguments.of("empty iterator – only default relocation", ctx3, expected3), Arguments.of("duplicate relocation – first mapping wins", ctx4, expected4), Arguments.of("malformed profile name – IllegalArgumentException", ctx5, null));
    }

    private static Stream<Arguments> expressionInterceptorProvider() {
        // Expressions disabled
        ConfigSourceInterceptorContext ctxExprFalse = mock(ConfigSourceInterceptorContext.class);
        ConfigValue exprFalse = mock(ConfigValue.class);
        when(exprFalse.getValue()).thenReturn("false");
        when(ctxExprFalse.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(exprFalse);
        when(ctxExprFalse.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 2 – whitelist A,B, discovery on (factories)
        ConfigSourceInterceptorContext ctxCase2 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue secretHandlersVal = mock(ConfigValue.class);
        when(secretHandlersVal.getValue()).thenReturn("handlerA,handlerB");
        when(ctxCase2.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase2.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(secretHandlersVal);
        when(ctxCase2.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 3 – whitelist "all", direct handler
        ConfigSourceInterceptorContext ctxCase3 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue secretHandlersAll = mock(ConfigValue.class);
        when(secretHandlersAll.getValue()).thenReturn("all");
        when(ctxCase3.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase3.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(secretHandlersAll);
        when(ctxCase3.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 4 – empty whitelist (treated as "all")
        ConfigSourceInterceptorContext ctxCase4 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue emptyWhitelist = mock(ConfigValue.class);
        when(emptyWhitelist.getValue()).thenReturn("");
        when(ctxCase4.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase4.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(emptyWhitelist);
        when(ctxCase4.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 5 – non‑matching whitelist
        ConfigSourceInterceptorContext ctxCase5 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue badWhitelist = mock(ConfigValue.class);
        when(badWhitelist.getValue()).thenReturn("nonexistent");
        when(ctxCase5.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase5.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(badWhitelist);
        when(ctxCase5.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 6 – ConfigValue for secret handlers is null -> NPE
        ConfigSourceInterceptorContext ctxCase6 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue nullValue = mock(ConfigValue.class);
        when(nullValue.getValue()).thenReturn(null);
        when(ctxCase6.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase6.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(nullValue);
        when(ctxCase6.iterateNames()).thenReturn(Collections.emptyIterator());
        // Case 7 – factory throws RuntimeException
        ConfigSourceInterceptorContext ctxCase7 = mock(ConfigSourceInterceptorContext.class);
        ConfigValue allVal = mock(ConfigValue.class);
        when(allVal.getValue()).thenReturn("all");
        when(ctxCase7.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
        when(ctxCase7.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(allVal);
        when(ctxCase7.iterateNames()).thenReturn(Collections.emptyIterator());
        return Stream.of(Arguments.of("Expressions disabled, discovery off", ctxExprFalse, false, false, null, Collections.emptyList(), Collections.emptyList(), false, false, 0), Arguments.of("Expressions default true, whitelist A,B, discovery on (factories)", ctxCase2, true, true, List.of("handlerA", "handlerB"), Collections.emptyList(), Collections.emptyList(), false, true, 2), Arguments.of("Whitelist \"all\", discovery on, direct handler", ctxCase3, true, true, List.of(), List.of(mock(SecretKeysHandler.class)), Collections.emptyList(), false, true, 1), Arguments.of("Empty whitelist treated as all, discovery on", ctxCase4, true, true, List.of(), List.of(mock(SecretKeysHandler.class)), Collections.emptyList(), false, true, 1), Arguments.of("Non‑matching whitelist filters out all", ctxCase5, true, true, List.of("nonexistent"), List.of(mock(SecretKeysHandler.class)), Collections.emptyList(), false, true, 0), Arguments.of("EnabledHandlers ConfigValue with null value throws NPE", ctxCase6, true, true, null, Collections.emptyList(), Collections.emptyList(), true, true, 0), Arguments.of("Factory throws RuntimeException during discovery", ctxCase7, true, true, List.of(), Collections.emptyList(), Collections.emptyList(), true, true, 0));
    }

    private static Stream<Arguments> loggingInterceptorProvider() {
        ConfigSourceInterceptorContext ctxTrue = mock(ConfigSourceInterceptorContext.class);
        ConfigValue valTrue = mock(ConfigValue.class);
        when(valTrue.getValue()).thenReturn("true");
        when(ctxTrue.proceed(SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(valTrue);
        ConfigSourceInterceptorContext ctxFalse = mock(ConfigSourceInterceptorContext.class);
        ConfigValue valFalse = mock(ConfigValue.class);
        when(valFalse.getValue()).thenReturn("false");
        when(ctxFalse.proceed(SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(valFalse);
        ConfigSourceInterceptorContext ctxMissing = mock(ConfigSourceInterceptorContext.class);
        when(ctxMissing.proceed(SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(null);
        ConfigSourceInterceptorContext ctxNonBoolean = mock(ConfigSourceInterceptorContext.class);
        ConfigValue valNonBool = mock(ConfigValue.class);
        when(valNonBool.getValue()).thenReturn("yes");
        when(ctxNonBoolean.proceed(SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(valNonBool);
        return Stream.of(Arguments.of("Logging enabled flag true", ctxTrue, true), Arguments.of("Logging enabled flag false", ctxFalse, false), Arguments.of("Logging flag missing – default false", ctxMissing, false), Arguments.of("Non‑boolean value – defaults to false", ctxNonBoolean, false));
    }

    /**
     * Extract the private {@code profiles} list from the builder.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getBuilderProfiles(SmallRyeConfigBuilder b) throws Exception {
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        f.setAccessible(true);
        return (List<String>) f.get(b);
    }

    /**
     * Extract the private {@code secretKeys} set from the builder.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getBuilderSecretKeys(SmallRyeConfigBuilder b) throws Exception {
        Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeys");
        f.setAccessible(true);
        return (Set<String>) f.get(b);
    }

    /**
     * Extract the private {@code relocations} map from a {@link RelocateConfigSourceInterceptor}.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getRelocations(RelocateConfigSourceInterceptor i) throws Exception {
        Field f = RelocateConfigSourceInterceptor.class.getDeclaredField("relocations");
        f.setAccessible(true);
        return (Map<String, String>) f.get(i);
    }

    /**
     * Extract the secret‑handlers list from {@link ExpressionConfigSourceInterceptor}.
     */
    @SuppressWarnings("unchecked")
    private static List<SecretKeysHandler> getSecretHandlers(ExpressionConfigSourceInterceptor i) throws Exception {
        Field f = ExpressionConfigSourceInterceptor.class.getDeclaredField("secretKeysHandlers");
        f.setAccessible(true);
        return (List<SecretKeysHandler>) f.get(i);
    }

    /**
     * Extract the secret‑keys set from {@link SecretKeysConfigSourceInterceptor}.
     */
    @SuppressWarnings("unchecked")
    private static Set<String> getSecretKeysSet(SecretKeysConfigSourceInterceptor i) throws Exception {
        Field f = SecretKeysConfigSourceInterceptor.class.getDeclaredField("secretKeys");
        f.setAccessible(true);
        return (Set<String>) f.get(i);
    }

    /* -------------------------------------------------------------
     *  Tests for SmallRyeConfigBuilder#getDefaultInterceptors()
     * ------------------------------------------------------------- */
//     @Test
//     void getDefaultInterceptors_returnsAllDefaultInterceptorsInCorrectOrderAndPriority() {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         assertNotNull(interceptors, "The returned list must not be null");
//         assertEquals(5, interceptors.size(), "Exactly five default interceptors are expected");
//         // Expected priorities in the order the builder adds them
//         int[] expectedPriorities = new int[] { // profile interceptor
//         Priorities.LIBRARY + 200, // relocate interceptor
//         Priorities.LIBRARY + 200, // expression interceptor
//         Priorities.LIBRARY + 200, // secret‑keys interceptor
//         Priorities.LIBRARY + 200, // logging interceptor (one less)
//         (Priorities.LIBRARY + 200) - 1 // (the original test had an extra entry; we keep the five expected)
//         };
//         for (int i = 0; i < interceptors.size(); i++) {
//             SmallRyeConfigBuilder.InterceptorWithPriority iwp = interceptors.get(i);
//             int actual = iwp.getPriority();
//             assertEquals(expectedPriorities[i], actual, "Interceptor at index " + i + " has an unexpected priority");
//             assertNotNull(iwp.getFactory(), "Interceptor at index " + i + " must contain a non‑null factory");
//             assertTrue(iwp.getFactory() instanceof ConfigSourceInterceptorFactory, "Interceptor at index " + i + " must be a ConfigSourceInterceptorFactory");
//         }
//     }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("profileInterceptorProvider")
//     void profileInterceptor_behaviour(String description, ConfigSourceInterceptorContext ctx, List<String> preExistingProfiles, List<String> expectedProfiles, boolean expectException) throws Exception {
//         if (preExistingProfiles != null) {
//             getBuilderProfiles(builder).addAll(preExistingProfiles);
//         }
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority profileIwp = interceptors.get(0);
//         ConfigSourceInterceptor interceptor = profileIwp.getFactory().getInterceptor(ctx);
//         if (expectException) {
//             assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, "any"));
//             return;
//         }
//         assertNotNull(interceptor, "Profile interceptor must not be null");
//         List<String> actual = new ArrayList<>(getBuilderProfiles(builder));
//         assertEquals(expectedProfiles, actual, "Builder's profiles after profile interceptor creation do not match");
//     }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("relocateInterceptorProvider")
//     void relocateInterceptor_behaviour(String description, ConfigSourceInterceptorContext ctx, Map<String, String> expectedRelocations) throws Exception {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority relocateIwp = interceptors.get(1);
//         ConfigSourceInterceptor interceptor = relocateIwp.getFactory().getInterceptor(ctx);
//         assertNotNull(interceptor, "Relocate interceptor must not be null");
//         RelocateConfigSourceInterceptor relocate = (RelocateConfigSourceInterceptor) interceptor;
//         Map<String, String> actual = getRelocations(relocate);
//         assertEquals(expectedRelocations, actual, "Relocation map does not match expected content");
//     }

//     @Test
//     void relocateInterceptor_malformedNameThrows() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         when(ctx.iterateNames()).thenReturn(List.of("%").iterator());
//         when(ctx.proceed(anyString())).thenReturn(null);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority relocateIwp = interceptors.get(1);
//         assertThrows(IllegalArgumentException.class, () -> relocateIwp.getFactory().getInterceptor(ctx), "Processing a name consisting of only '%' should raise IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("expressionInterceptorProvider")
//     void expressionInterceptor_behaviour(String description, ConfigSourceInterceptorContext ctx, boolean addDiscovered, boolean expressionsEnabled, List<String> secretHandlerWhitelist, List<SecretKeysHandler> discoveredHandlers, List<SecretKeysHandler> builderHandlers, boolean expectException, boolean expectedExpressions, int expectedHandlerCount) throws Exception {
//         builder.setAddDiscoveredSecretKeysHandlers(addDiscovered);
//         if (builderHandlers != null && !builderHandlers.isEmpty()) {
//             builder.withSecretKeysHandlers(builderHandlers.toArray(new SecretKeysHandler[0]));
//         }
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             if (addDiscovered) {
//                 ServiceLoader<SecretKeysHandler> slHandlers = mock(ServiceLoader.class);
//                 when(slHandlers.iterator()).thenReturn(discoveredHandlers.iterator());
//                 mocked.when(() -> ServiceLoader.load(SecretKeysHandler.class, any(ClassLoader.class))).thenReturn(slHandlers);
//                 ServiceLoader<SecretKeysHandlerFactory> slFactories = mock(ServiceLoader.class);
//                 when(slFactories.iterator()).thenReturn(Collections.emptyIterator());
//                 mocked.when(() -> ServiceLoader.load(SecretKeysHandlerFactory.class, any(ClassLoader.class))).thenReturn(slFactories);
//             }
//             List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//             SmallRyeConfigBuilder.InterceptorWithPriority exprIwp = interceptors.get(2);
//             ConfigSourceInterceptor interceptor = exprIwp.getFactory().getInterceptor(ctx);
//             if (expectException) {
//                 assertThrows(RuntimeException.class, () -> interceptor.getValue(ctx, "any"));
//                 return;
//             }
//             assertNotNull(interceptor, "Expression interceptor must not be null");
//             ExpressionConfigSourceInterceptor expr = (ExpressionConfigSourceInterceptor) interceptor;
//             boolean actualExpressions = getExpressionsEnabled(expr);
//             assertEquals(expectedExpressions, actualExpressions, "Expressions flag does not match expectation");
//             List<SecretKeysHandler> actualHandlers = getSecretHandlers(expr);
//             assertEquals(expectedHandlerCount, actualHandlers.size(), "Number of secret‑handlers does not match expectation");
//         }
//     }

//     @Test
//     void secretKeysInterceptor_containsBuilderSecretKeys() throws Exception {
//         builder.withSecretKeys("key1", "key2");
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority secretIwp = interceptors.get(3);
//         ConfigSourceInterceptor interceptor = secretIwp.getFactory().getInterceptor(null);
//         assertNotNull(interceptor, "Secret‑keys interceptor must not be null");
//         SecretKeysConfigSourceInterceptor secret = (SecretKeysConfigSourceInterceptor) interceptor;
//         Set<String> actual = getSecretKeysSet(secret);
//         assertEquals(Set.of("key1", "key2"), actual, "Secret‑keys interceptor must contain the keys supplied to the builder");
//     }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("loggingInterceptorProvider")
//     void loggingInterceptor_flagBehaviour(String description, ConfigSourceInterceptorContext ctx, boolean expectedEnabled) throws Exception {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority loggingIwp = interceptors.get(4);
//         ConfigSourceInterceptor interceptor = loggingIwp.getFactory().getInterceptor(ctx);
//         assertNotNull(interceptor, "Logging interceptor must not be null");
//         LoggingConfigSourceInterceptor logging = (LoggingConfigSourceInterceptor) interceptor;
//         boolean actual = getLoggingEnabled(logging);
//         assertEquals(expectedEnabled, actual, "Logging enabled flag does not match expectation");
//     }

//     @Test
//     void expressionInterceptor_builderHandlersCombinedWithDiscovered() throws Exception {
//         // Builder supplied handler
//         SecretKeysHandler builderHandler = mock(SecretKeysHandler.class);
//         when(builderHandler.getName()).thenReturn("builderHandler");
//         builder.withSecretKeysHandlers(builderHandler);
//         builder.setAddDiscoveredSecretKeysHandlers(true);
//         // Context – default expressions, whitelist "all"
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue allVal = mock(ConfigValue.class);
//         when(allVal.getValue()).thenReturn("all");
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
//         when(ctx.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(allVal);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         // Mock ServiceLoader – one discovered handler
//         SecretKeysHandler discovered = mock(SecretKeysHandler.class);
//         when(discovered.getName()).thenReturn("discoveredHandler");
//         ServiceLoader<SecretKeysHandler> slHandlers = mock(ServiceLoader.class);
//         when(slHandlers.iterator()).thenReturn(List.of(discovered).iterator());
//         ServiceLoader<SecretKeysHandlerFactory> slFactories = mock(ServiceLoader.class);
//         when(slFactories.iterator()).thenReturn(Collections.emptyIterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandler.class, any(ClassLoader.class))).thenReturn(slHandlers);
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandlerFactory.class, any(ClassLoader.class))).thenReturn(slFactories);
//             List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//             SmallRyeConfigBuilder.InterceptorWithPriority exprIwp = interceptors.get(2);
//             ConfigSourceInterceptor interceptor = exprIwp.getFactory().getInterceptor(ctx);
//             ExpressionConfigSourceInterceptor expr = (ExpressionConfigSourceInterceptor) interceptor;
//             List<SecretKeysHandler> handlers = getSecretHandlers(expr);
//             assertEquals(2, handlers.size(), "Two handlers (builder + discovered) expected");
//             assertEquals("builderHandler", handlers.get(0).getName(), "First handler must be the builder‑provided one");
//             assertEquals("discoveredHandler", handlers.get(1).getName(), "Second handler must be the discovered one");
//         }
//     }

//     @Test
//     void profileInterceptor_duplicateRemoval() throws Exception {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue parent = mock(ConfigValue.class);
//         when(parent.getValue()).thenReturn("%dev%test");
//         ConfigValue profile = mock(ConfigValue.class);
//         when(profile.getValue()).thenReturn("dev");
//         when(ctx.proceed(SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(parent);
//         when(ctx.proceed(SMALLRYE_CONFIG_PROFILE)).thenReturn(profile);
//         when(ctx.proceed(anyString())).thenReturn(null);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority profileIwp = interceptors.get(0);
//         profileIwp.getFactory().getInterceptor(ctx);
//         List<String> actual = getBuilderProfiles(builder);
//         assertEquals(List.of("dev", "test"), actual, "Duplicate profile 'dev' must be removed, order preserved");
//     }

//     @Test
//     void profileInterceptor_nullProfileValue_NPE() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue parent = mock(ConfigValue.class);
//         when(parent.getValue()).thenReturn(null);
//         when(ctx.proceed(SMALLRYE_CONFIG_PROFILE_PARENT)).thenReturn(parent);
//         when(ctx.proceed(SMALLRYE_CONFIG_PROFILE)).thenReturn(null);
//         when(ctx.proceed(anyString())).thenReturn(null);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority profileIwp = interceptors.get(0);
//         ConfigSourceInterceptor interceptor = profileIwp.getFactory().getInterceptor(ctx);
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, "any"), "A null profile string should cause NullPointerException");
//     }

//     @Test
//     void expressionInterceptor_enabledHandlersNullValue_NPE() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue secretHandlers = mock(ConfigValue.class);
//         when(secretHandlers.getValue()).thenReturn(null);
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
//         when(ctx.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(secretHandlers);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         builder.setAddDiscoveredSecretKeysHandlers(true);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//         SmallRyeConfigBuilder.InterceptorWithPriority exprIwp = interceptors.get(2);
//         ConfigSourceInterceptor interceptor = exprIwp.getFactory().getInterceptor(ctx);
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, "any"), "Null value inside SMALLRYE_CONFIG_SECRET_HANDLERS should cause NPE");
//     }

//     @Test
//     void expressionInterceptor_factoryThrowsRuntimeException() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue allVal = mock(ConfigValue.class);
//         when(allVal.getValue()).thenReturn("all");
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
//         when(ctx.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(allVal);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         builder.setAddDiscoveredSecretKeysHandlers(true);
//         SecretKeysHandlerFactory badFactory = mock(SecretKeysHandlerFactory.class);
//         when(badFactory.getName()).thenReturn("badFactory");
//         when(badFactory.getSecretKeysHandler(any())).thenThrow(new RuntimeException("boom"));
//         ServiceLoader<SecretKeysHandlerFactory> slFactories = mock(ServiceLoader.class);
//         when(slFactories.iterator()).thenReturn(List.of(badFactory).iterator());
//         ServiceLoader<SecretKeysHandler> slHandlers = mock(ServiceLoader.class);
//         when(slHandlers.iterator()).thenReturn(Collections.emptyIterator());
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandlerFactory.class, any(ClassLoader.class))).thenReturn(slFactories);
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandler.class, any(ClassLoader.class))).thenReturn(slHandlers);
//             List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//             SmallRyeConfigBuilder.InterceptorWithPriority exprIwp = interceptors.get(2);
//             assertThrows(RuntimeException.class, () -> exprIwp.getFactory().getInterceptor(ctx), "RuntimeException from factory should be propagated");
//         }
//     }

//     @Test
//     void expressionInterceptor_serviceLoaderThrowsServiceConfigurationError() {
//         ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
//         ConfigValue allVal = mock(ConfigValue.class);
//         when(allVal.getValue()).thenReturn("all");
//         when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
//         when(ctx.proceed(SMALLRYE_CONFIG_SECRET_HANDLERS)).thenReturn(allVal);
//         when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
//         builder.setAddDiscoveredSecretKeysHandlers(true);
//         try (MockedStatic<ServiceLoader> mocked = mockStatic(ServiceLoader.class)) {
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandler.class, any(ClassLoader.class))).thenThrow(new ServiceConfigurationError("bad provider"));
//             mocked.when(() -> ServiceLoader.load(SecretKeysHandlerFactory.class, any(ClassLoader.class))).thenReturn(mock(ServiceLoader.class));
//             List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
//             SmallRyeConfigBuilder.InterceptorWithPriority exprIwp = interceptors.get(2);
//             assertThrows(ServiceConfigurationError.class, () -> exprIwp.getFactory().getInterceptor(ctx), "ServiceConfigurationError should be propagated");
//         }
//     }
}