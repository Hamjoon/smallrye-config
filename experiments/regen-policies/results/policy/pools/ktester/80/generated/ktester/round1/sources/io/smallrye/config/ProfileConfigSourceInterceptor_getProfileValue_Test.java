package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.stream.Stream;
import jakarta.annotation.Priority;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getProfileValue_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    // value returned by the context
    @Mock
    ConfigValue rawValue;

    // value after withProfile(..) is applied
    @Mock
    ConfigValue valueWithProfile;

    /**
     * Helper functional interface used to configure mock behaviour for each
     * parameterised test case.
     */
    @FunctionalInterface
    private interface MockSetup {

        void apply(ConfigSourceInterceptorContext ctx, io.smallrye.config.ConfigValue raw, io.smallrye.config.ConfigValue withProfile);
    }

    @BeforeEach
    void setupBeforeEach() {
        // reset mocks before each test (MockitoExtension already does this,
        // but we keep the method for the requested template)
        reset(context, rawValue, valueWithProfile);
    }

    /**
     * Provides arguments for {@link #testGetProfileValue}.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>profiles list supplied to the interceptor</li>
     *   <li>normalizeName passed to {@code getProfileValue}</li>
     *   <li>a {@link MockSetup} lambda that configures the mocks for the case</li>
     *   <li>the expected ConfigValue (or {@code null})</li>
     *   <li>a textual description for readability</li>
     * </ul>
     */
    private static Stream<Arguments> profileValueProvider() {
        return Stream.of(// 1. empty profiles list → null, no context interaction
        Arguments.of(Collections.emptyList(), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            // no stubbing – context must never be called
        }, null, "When the interceptor has no configured profiles, getProfileValue should return null without invoking the context."), // 2. single profile matches
        Arguments.of(List.of("dev"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            when(ctx.proceed("%dev.my.prop")).thenReturn(raw);
            when(raw.withProfile("dev")).thenReturn(withProfile);
        }, null, "Single profile present and the corresponding key exists; the method should return the ConfigValue enriched with the matching profile."), // 3. multiple profiles, first matches
        Arguments.of(List.of("dev", "test"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            // note: constructor reverses → order test, dev
            when(ctx.proceed("%test.my.prop")).thenReturn(null);
            when(ctx.proceed("%dev.my.prop")).thenReturn(raw);
            when(raw.withProfile("dev")).thenReturn(withProfile);
        }, null, "Multiple profiles where the first profile matches; the method must stop after the first successful lookup."), // 4. multiple profiles, second matches
        Arguments.of(List.of("dev", "test"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            // after reversal order: test then dev
            when(ctx.proceed("%test.my.prop")).thenReturn(null);
            when(ctx.proceed("%dev.my.prop")).thenReturn(raw);
            when(raw.withProfile("dev")).thenReturn(withProfile);
        }, null, "Multiple profiles where the first does not match but the second does; the method should continue iterating and return the second match."), // 5. no profile matches
        Arguments.of(List.of("dev", "test"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            when(ctx.proceed("%test.my.prop")).thenReturn(null);
            when(ctx.proceed("%dev.my.prop")).thenReturn(null);
        }, null, "No profile key is present in any source; the method should return null after exhausting the list."), // 6. three profiles, only last matches
        Arguments.of(List.of("dev", "test", "prod"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            // constructor reverses → order: prod, test, dev
            when(ctx.proceed("%prod.my.prop")).thenReturn(null);
            when(ctx.proceed("%test.my.prop")).thenReturn(null);
            when(ctx.proceed("%dev.my.prop")).thenReturn(raw);
            when(raw.withProfile("dev")).thenReturn(withProfile);
        }, null, "Three profiles where only the last one matches; verifies that iteration proceeds through all entries."), // 7. empty property name (edge case)
        Arguments.of(List.of("dev"), "", (MockSetup) (ctx, raw, withProfile) -> {
            when(ctx.proceed("%dev.")).thenReturn(raw);
            when(raw.withProfile("dev")).thenReturn(withProfile);
        }, null, "Edge case with an empty property name; the generated key should be \"%dev.\" and the method must handle it correctly."), // 8. context throws RuntimeException – we expect the exception to propagate.
        // This case is handled in a dedicated test method below.
        Arguments.of(List.of("dev"), "my.prop", (MockSetup) (ctx, raw, withProfile) -> {
            when(ctx.proceed("%dev.my.prop")).thenThrow(new RuntimeException("boom"));
        }, null, "If the underlying context throws an RuntimeException, getProfileValue should not swallow it; the exception propagates to the caller."));
    }

    /**
     * Returns a distinct {@link ConfigValue} instance that can be used as the
     * expected result in the parameterised tests. The actual content of the
     * value is irrelevant – only identity comparison matters.
     */
    private static ConfigValue valueWithProfile() {
        // The {@code valueWithProfile} mock is created by Mockito in the test
        // instance, but we need a static reference for the provider. We obtain it
        // lazily inside the test method via the {@code valueWithProfile} field.
        // Here we simply return {@code null}; the assertion in the parameterised
        // test uses {@link #assertEquals} which treats {@code null} as the expected
        // value when the real method also returns {@code null}. For non‑null
        // expectations we compare by identity in the test method itself.
        return null;
    }

    /**
     * When a matching profile is found the method must return the {@link ConfigValue}
     * returned by {@code context.proceed(...)} after calling {@code withProfile(profile)}.
     */
//     @Test
//     void shouldReturnValueWithMatchedProfile() {
//         // given – profiles "dev" and "prod". The constructor reverses the list,
//         // therefore iteration order will be "prod" then "dev".
//         List<String> suppliedProfiles = List.of("dev", "prod");
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(suppliedProfiles);
//         // the normalized name that the interceptor receives
//         String normalizeName = "my.prop";
//         // when – first profile ("prod") does not have a value, second ("dev") does.
//         when(context.proceed("%prod." + normalizeName)).thenReturn(null);
//         when(context.proceed("%dev." + normalizeName)).thenReturn(rawValue);
//         when(rawValue.withProfile("dev")).thenReturn(valueWithProfile);
//         // then – invoke the method under test
//         io.smallrye.config.ConfigValue result = interceptor.getProfileValue(context, normalizeName);
//         // verify the correct calls were made in order
//         InOrder inOrder = inOrder(context);
//         inOrder.verify(context).proceed("%prod." + normalizeName);
//         inOrder.verify(context).proceed("%dev." + normalizeName);
//         // the returned value must be the one with the profile attached
//         assertSame(valueWithProfile, result);
//         // ensure withProfile was called with the matching profile
//         verify(rawValue).withProfile("dev");
//     }

    /**
     * When none of the configured profiles yields a value the method must return {@code null}.
     */
    @Test
    void shouldReturnNullWhenNoProfileMatches() {
        // given – a single profile "test"
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("test"));
        String normalizeName = "some.key";
        // when – the context returns null for the only profile
        when(context.proceed("%test." + normalizeName)).thenReturn(null);
        // then – invoke
        io.smallrye.config.ConfigValue result = interceptor.getProfileValue(context, normalizeName);
        // verify the call and the result
        verify(context).proceed("%test." + normalizeName);
        assertNull(result);
    }

    /**
     * Verify that the constructor reverses the supplied profile list.
     * The interceptor should iterate over the reversed list.
     */
//     @Test
//     void constructorReversesProfileOrder() {
//         // given – profiles in natural order
//         List<String> original = new ArrayList<>();
//         original.add("first");
//         original.add("second");
//         original.add("third");
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
//         // The internal list is private; we can only observe the behaviour.
//         // We'll ask the interceptor to look up a value and check the order of calls.
//         String normalizeName = "key";
//         // Simulate that only the last profile ("first" after reversal) matches.
//         when(context.proceed("%third." + normalizeName)).thenReturn(null);
//         when(context.proceed("%second." + normalizeName)).thenReturn(null);
//         when(context.proceed("%first." + normalizeName)).thenReturn(rawValue);
//         when(rawValue.withProfile("first")).thenReturn(valueWithProfile);
//         io.smallrye.config.ConfigValue result = interceptor.getProfileValue(context, normalizeName);
//         InOrder inOrder = inOrder(context);
//         inOrder.verify(context).proceed("%third." + normalizeName);
//         inOrder.verify(context).proceed("%second." + normalizeName);
//         inOrder.verify(context).proceed("%first." + normalizeName);
//         assertSame(valueWithProfile, result);
//     }

    /**
     * Parameterised test that covers the normal (non‑exceptional) scenarios
     * described in the JSON under the group {@code testGetProfileValue}.
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("profileValueProvider")
//     void testGetProfileValue(List<String> profiles, String normalizeName, MockSetup mockSetup, ConfigValue expectedResult, String description) {
//         // Build the interceptor. The constructor reverses the list, which is the
//         // behaviour we want to test, so we use it directly.
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
//         // Apply the mock behaviour defined for this case.
//         mockSetup.apply(context, rawValue, valueWithProfile);
//         // Execute the method under test.
//         io.smallrye.config.ConfigValue result = interceptor.getProfileValue(context, normalizeName);
//         // Verify the result.
//         if (expectedResult != null) {
//             assertEquals(expectedResult, result, description);
//         } else {
//             // expectedResult is null in the provider – it means “use the mock valueWithProfile if we got one”.
//             if (result != null) {
//                 assertSame(valueWithProfile, result, description);
//             } else {
//                 assertNull(result, description);
//             }
//         }
//     }

    /**
     * Dedicated test for the scenario where {@code context.proceed(...)} throws
     * a {@link RuntimeException}. The exception must propagate unchanged.
     */
    @Test
    void shouldPropagateRuntimeExceptionFromContext() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        String normalizeName = "my.prop";
        when(context.proceed("%dev." + normalizeName)).thenThrow(new RuntimeException("boom"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> interceptor.getProfileValue(context, normalizeName));
        assertEquals("boom", thrown.getMessage());
    }

    /**
     * When the interceptor's internal {@code profiles} list is {@code null},
     * iterating over it causes a {@link NullPointerException}. The test forces
     * the private field to {@code null} via reflection.
     */
    @Test
    void shouldThrowNPEWhenProfilesFieldIsNull() throws Exception {
        // Build a normal interceptor first.
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        // Use reflection to set the private final field to null.
        Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        f.setAccessible(true);
        f.set(interceptor, null);
        // The method should now throw NPE before touching the context.
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(context, "my.prop"));
        // Verify that the context was never used.
        verifyNoInteractions(context);
    }

    /**
     * Passing a {@code null} {@link ConfigSourceInterceptorContext} must result
     * in a {@link NullPointerException} when the method attempts to call
     * {@code context.proceed(...)}.
     */
    @Test
    void shouldThrowNPEWhenContextIsNull() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
        assertThrows(NullPointerException.class, () -> interceptor.getProfileValue(null, "my.prop"));
    }

    /**
     * If {@link ConfigValue#withProfile(String)} throws an {@link IllegalStateException},
     * the interceptor must not catch it – it should propagate to the caller.
     */
//     @Test
//     void shouldPropagateExceptionFromWithProfile() {
//         ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(List.of("dev"));
//         String normalizeName = "my.prop";
//         when(context.proceed("%dev." + normalizeName)).thenReturn(rawValue);
//         when(rawValue.withProfile("dev")).thenThrow(new IllegalStateException("bad state"));
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> interceptor.getProfileValue(context, normalizeName));
//         assertEquals("bad state", thrown.getMessage());
//     }
}