package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class ProfileConfigSourceInterceptor_getProfiles_Test {

    /**
     * Helper that mimics the behaviour of {@code sun.misc.Unsafe} allocation without calling any
     * constructor. This works on all Java versions supported by the project.
     */
    private static abstract class UnsafeAllocator {

        abstract Object newInstance(Class<?> c) throws Exception;

        static UnsafeAllocator create() {
            // Try to obtain {@code sun.misc.Unsafe} and use {@code allocateInstance}.
            return new UnsafeAllocator() {

                @Override
                Object newInstance(Class<?> c) throws Exception {
                    try {
                        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                        Field f = unsafeClass.getDeclaredField("theUnsafe");
                        f.setAccessible(true);
                        Object unsafe = f.get(null);
                        java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
                        return allocateInstance.invoke(unsafe, c);
                    } catch (Throwable ignored) {
                        // Fallback – use the default (no‑arg) constructor if it exists.
                        java.lang.reflect.Constructor<?> ctor = c.getDeclaredConstructor();
                        ctor.setAccessible(true);
                        return ctor.newInstance();
                    }
                }
            };
        }
    }

    private static Stream<Arguments> provideProfilesForGetProfiles() {
        return Stream.of(// case: two profiles
        Arguments.of(List.of("dev", "test"), new String[] { "dev", "test" }, "When the interceptor is created with two profile names, getProfiles() should return an array containing exactly those names (reversed by the constructor)."), // case: empty list
        Arguments.of(List.of(), new String[] {}, "When the interceptor is created with an empty profile list, getProfiles() should return an empty array."));
    }

    @Test
    void getProfilesFromListConstructor_ShouldReverseOrder() {
        List<String> profiles = List.of("first", "second", "third");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profiles);
        String[] expected = new String[] { "third", "second", "first" };
        assertArrayEquals(expected, interceptor.getProfiles(), "The profiles array should be the reverse of the supplied list");
    }

    @Test
    void getProfilesFromListConstructor_WithEmptyList_ShouldReturnEmptyArray() {
        List<String> empty = List.of();
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(empty);
        assertNotNull(interceptor.getProfiles(), "The returned array must not be null");
        assertEquals(0, interceptor.getProfiles().length, "The array length should be zero for an empty profile list");
    }

    @Test
    void getProfilesFromStringConstructor_SingleProfile() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("single");
        String[] profiles = interceptor.getProfiles();
        assertNotNull(profiles, "Profiles array must not be null");
        assertEquals(1, profiles.length, "There should be exactly one profile");
        assertEquals("single", profiles[0], "The single profile should be preserved");
    }

    @Test
    void getProfilesArrayIsLiveReference() {
        List<String> original = List.of("alpha", "beta");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
        String[] firstCall = interceptor.getProfiles();
        firstCall[0] = "modified";
        String[] secondCall = interceptor.getProfiles();
        assertSame(firstCall, secondCall, "Subsequent calls should return the same array instance");
        assertEquals("modified", secondCall[0], "The mutation should be visible in subsequent calls");
    }

    /**
     * Parameterised test covering the two scenarios described in the JSON:
     * <ul>
     *   <li>Two profiles supplied → array contains both values (order is verified after accounting for the
     *       constructor's reversal behaviour).</li>
     *   <li>Empty profile list → empty array.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideProfilesForGetProfiles")
    void getProfiles_VariousInputs(List<String> input, String[] expected, String description) {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(input);
        String[] actual = interceptor.getProfiles();
        assertNotNull(actual, "Returned array must not be null");
        // The implementation reverses the supplied list, therefore we reverse the expected array.
        String[] expectedReversed = new String[expected.length];
        for (int i = 0; i < expected.length; i++) {
            expectedReversed[i] = expected[expected.length - 1 - i];
        }
        assertArrayEquals(expectedReversed, actual, "The returned array should contain the supplied profiles in reverse order");
    }

    /**
     * Simulates a situation where the internal {@code profiles} field is {@code null}.
     * This can happen when the object is instantiated via reflection without invoking the
     * normal constructors. The test verifies that {@code getProfiles()} returns {@code null}
     * in that scenario.
     */
    @Test
    void getProfiles_InternalFieldNull_ShouldReturnNull() throws Exception {
        // Allocate an instance without invoking any constructor.
        ProfileConfigSourceInterceptor interceptor = (ProfileConfigSourceInterceptor) UnsafeAllocator.create().newInstance(ProfileConfigSourceInterceptor.class);
        // Force the private 'profiles' field to null via reflection.
        Field profilesField = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        profilesField.set(interceptor, null);
        // Verify that getProfiles() now returns null.
        assertNull(interceptor.getProfiles(), "When the internal 'profiles' field is null, getProfiles() must return null.");
    }
}
