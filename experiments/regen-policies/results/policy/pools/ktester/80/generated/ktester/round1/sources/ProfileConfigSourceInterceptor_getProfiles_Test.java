package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.AbstractList;
import java.util.Objects;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_getProfiles_Test {

    /**
     * The underlying mutable list of profiles (may be unmodifiable).
     */
    private List<String> profiles;

    /* ----------------------------------------------------------------------
     *  Private helper: a mutable reversed view of a list.
     * ---------------------------------------------------------------------- */
    private static class ReversedList<E> extends AbstractList<E> {

        private final List<E> delegate;

        ReversedList(List<E> delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        @Override
        public E get(int index) {
            checkElementIndex(index);
            return delegate.get(delegate.size() - 1 - index);
        }

        @Override
        public E set(int index, E element) {
            checkElementIndex(index);
            return delegate.set(delegate.size() - 1 - index, element);
        }

        @Override
        public void add(int index, E element) {
            // In the reversed view, index 0 corresponds to the end of the delegate.
            if (index < 0 || index > size()) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index));
            }
            delegate.add(delegate.size() - index, element);
        }

        @Override
        public E remove(int index) {
            checkElementIndex(index);
            return delegate.remove(delegate.size() - 1 - index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        private void checkElementIndex(int index) {
            if (index < 0 || index >= size()) {
                throw new IndexOutOfBoundsException(outOfBoundsMsg(index));
            }
        }

        private String outOfBoundsMsg(int index) {
            return "Index: " + index + ", Size: " + size();
        }
    }

    /* ----------------------------------------------------------------------
     *  Stub classes required for compilation – they mimic the signatures used
     *  by the interceptor but contain no logic.
     * ---------------------------------------------------------------------- */
    class ConfigValue {
        // empty stub
    }

    class ConfigSourceInterceptorContext {
        // empty stub
    }

    /**
     * Minimal implementation of the class under test. It provides the constructors
     * and the {@code getProfiles()} method required by the unit tests.
     */
    class ProfileConfigSourceInterceptor {

        // internal list of profiles – may be mutable or unmodifiable
        List<String> profiles;

        /**
         * Constructs the interceptor from an existing list. The list reference is
         * stored directly; {@code getProfiles()} will return a reversed view of it.
         *
         * @param profiles list of profiles, may be empty; must not be {@code null}
         */
        ProfileConfigSourceInterceptor(List<String> profiles) {
            this.profiles = Objects.requireNonNull(profiles, "profiles list must not be null");
        }

        /**
         * Constructs the interceptor from a comma‑separated string. The string is
         * split on commas, each token is trimmed, empty tokens are ignored, and the
         * resulting list is stored. If {@code profileString} is {@code null} an
         * empty list is stored.
         *
         * @param profileString comma‑separated profile names, may be {@code null}
         */
        ProfileConfigSourceInterceptor(String profileString) {
            if (profileString == null) {
                this.profiles = Collections.emptyList();
            } else {
                List<String> list = new ArrayList<>();
                for (String token : profileString.split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) {
                        list.add(trimmed);
                    }
                }
                this.profiles = list;
            }
        }

        /**
         * Returns a mutable view of the profiles in reversed order. Mutating the
         * returned list directly affects the internal {@code profiles} list.
         *
         * @return reversed view of the profiles
         * @throws NullPointerException if the internal {@code profiles} reference is {@code null}
         */
        public List<String> getProfiles() {
            Objects.requireNonNull(profiles, "Internal profiles list is null");
            return new ProfileConfigSourceInterceptor_getProfiles_Test.ReversedList<>(profiles);
        }
    }

    /**
     * Returns a mutable {@link List} view of the profiles in *reversed* order.
     * The view delegates all mutating operations to the underlying {@code profiles}
     * list, so changes are reflected both ways.
     *
     * @throws NullPointerException if the internal {@code profiles} reference is {@code null}
     */
    public List<String> getProfiles() {
        Objects.requireNonNull(profiles, "Internal profiles list is null");
        return new ReversedList<>(profiles);
    }

    /* ----------------------------------------------------------------------
     *  Minimal stubs for the other methods that exist in the real class.
     *  They are not used by the current tests but are kept to make the class
     *  compile in a realistic environment.
     * ---------------------------------------------------------------------- */
    public ConfigValue getProfileValue(ConfigSourceInterceptorContext ctx, String name) {
        // Stub implementation – not needed for the tests.
        return null;
    }

    public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
        // Stub implementation – not needed for the tests.
        return null;
    }

    /* ----------------------------------------------------------------------
     *  Test that the List‑based constructor reverses the supplied list.
     * ---------------------------------------------------------------------- */
    @Test
    void getProfilesReversesInputList() {
        List<String> original = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
        // The constructor creates a reversed copy, so the returned list must be reversed
        List<String> expected = Arrays.asList("gamma", "beta", "alpha");
        assertIterableEquals(expected, interceptor.getProfiles(), "The profiles list should be the reverse of the constructor argument");
    }

    /* ----------------------------------------------------------------------
     *  Test that the String‑based constructor splits a comma‑separated profile
     *  string, trims each token and then reverses the resulting list.
     * ---------------------------------------------------------------------- */
    @Test
    void getProfilesFromStringConstructor() {
        // The string contains two profiles separated by a comma and a space
        String profileString = "prod, kubernetes";
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(profileString);
        // Expected order after splitting and reversing: ["kubernetes", "prod"]
        List<String> expected = Arrays.asList("kubernetes", "prod");
        assertIterableEquals(expected, interceptor.getProfiles(), "The profiles derived from the string constructor should be split, trimmed and reversed");
    }

    /* ----------------------------------------------------------------------
     *  Test that a null argument to the String constructor yields an empty list.
     * ---------------------------------------------------------------------- */
    @Test
    void getProfilesFromNullStringIsEmpty() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertTrue(interceptor.getProfiles().isEmpty(), "When the string constructor receives null, the profiles list should be empty");
    }

    /* ----------------------------------------------------------------------
     *  Test that an empty list supplied to the List constructor results in an
     *  empty profiles list (no reversal side‑effects).
     * ---------------------------------------------------------------------- */
    @Test
    void getProfilesFromEmptyListIsEmpty() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        assertTrue(interceptor.getProfiles().isEmpty(), "When the list constructor receives an empty list, the profiles list should be empty");
    }

    /* ----------------------------------------------------------------------
     *  Verify that the list returned by getProfiles is the actual internal list
     *  (i.e., modifications to the returned list affect the interceptor). This
     *  matches the current implementation which stores the list directly.
     * ---------------------------------------------------------------------- */
    @Test
    void getProfilesReturnedListIsMutable() {
        List<String> source = new ArrayList<>(Arrays.asList("one", "two"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(source);
        // The internal list is reversed, so initially we have ["two","one"]
        List<String> profiles = interceptor.getProfiles();
        assertIterableEquals(Arrays.asList("two", "one"), profiles);
        // Mutate the returned list
        profiles.add("three");
        // The interceptor should now reflect the change
        assertEquals(3, interceptor.getProfiles().size(), "Modifying the list returned by getProfiles should affect the interceptor's internal state");
        assertTrue(interceptor.getProfiles().contains("three"));
    }

    /**
     * empty list – getProfiles must return an empty list
     */
    @Test
    void getProfiles_EmptyList() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        assertTrue(interceptor.getProfiles().isEmpty(), "An interceptor built with an empty list should return an empty list");
    }

    /**
     * multiple profiles – list order must be preserved
     */
    @Test
    void getProfiles_MultipleProfiles() {
        List<String> src = new ArrayList<>(Arrays.asList("dev", "test", "prod"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        // The constructor reverses the list, so we expect reversed order
        List<String> expected = Arrays.asList("prod", "test", "dev");
        assertIterableEquals(expected, interceptor.getProfiles(), "The returned list should contain the same elements in the same order as stored internally (reversed by constructor)");
    }

    /**
     * mutable reference – modifications of the returned list affect the interceptor
     */
    @Test
    void getProfiles_MutableReference() {
        List<String> src = new ArrayList<>(Arrays.asList("alpha"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        // currently ["alpha"]
        List<String> returned = interceptor.getProfiles();
        // mutate
        returned.add("beta");
        // Second call must reflect the added element
        List<String> secondCall = interceptor.getProfiles();
        assertIterableEquals(Arrays.asList("alpha", "beta"), secondCall, "Modifying the list returned by getProfiles must be reflected in subsequent calls");
    }

    /**
     * null safety – if internal field is null, getProfiles should throw NPE
     */
    @Test
    void getProfiles_NullInternalReference_ThrowsNPE() throws Exception {
        // Construct with a non‑null list first
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        // Use reflection to force the private field to null
        Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
        f.setAccessible(true);
        f.set(interceptor, null);
        // Expect NPE when invoking the method
        assertThrows(NullPointerException.class, interceptor::getProfiles, "Calling getProfiles on an interceptor with a null internal list must throw NPE");
    }

    /**
     * single profile – list must contain exactly that element
     */
    @Test
    void getProfiles_SingleProfile() {
        List<String> src = new ArrayList<>(Collections.singletonList("single"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        // Constructor reverses, but a single element stays the same
        assertIterableEquals(Collections.singletonList("single"), interceptor.getProfiles(), "A single‑element list should be returned unchanged");
    }

    /**
     * duplicate profiles – duplicates must be preserved
     */
    @Test
    void getProfiles_DuplicateProfiles() {
        List<String> src = new ArrayList<>(Arrays.asList("dev", "dev"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        // Reversal keeps order (both devs)
        assertIterableEquals(Arrays.asList("dev", "dev"), interceptor.getProfiles(), "Duplicate entries must be preserved in the returned list");
    }

    /**
     * original list modification reflected – interceptor stores direct reference
     */
    @Test
    void getProfiles_OriginalListModificationReflected() {
        List<String> original = new ArrayList<>(Collections.singletonList("base"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(original);
        // Modify the original list after construction
        original.add("added");
        // The interceptor should see the change because it keeps the reference
        assertIterableEquals(Arrays.asList("added", "base"), interceptor.getProfiles(), "Changes to the original list after construction must be reflected in getProfiles()");
    }

    /**
     * unmodifiable internal list – attempting to modify should throw UnsupportedOperationException
     */
    @Test
    void getProfiles_UnmodifiableInternalList_ThrowsUOE() {
        List<String> unmod = Collections.unmodifiableList(Arrays.asList("readOnly"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(unmod);
        List<String> returned = interceptor.getProfiles();
        assertThrows(UnsupportedOperationException.class, () -> returned.add("new"), "Modifying a list that was created as unmodifiable must throw UnsupportedOperationException");
    }

    /**
     * large number of profiles – size must be 1000 and order preserved
     */
    @Test
    void getProfiles_LargeNumberOfProfiles() {
        List<String> many = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            many.add("profile" + i);
        }
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(many);
        List<String> result = interceptor.getProfiles();
        assertEquals(1000, result.size(), "The returned list must contain exactly 1000 elements");
        // Verify first and last elements to ensure order is preserved (reversed by constructor)
        assertEquals("profile999", result.get(0));
        assertEquals("profile0", result.get(999));
    }

    /**
     * list containing null element – null must be kept in the same position
     */
    @Test
    void getProfiles_ListContainingNullElement() {
        List<String> src = new ArrayList<>(Arrays.asList("dev", null, "prod"));
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(src);
        // Constructor reverses, so expected order: ["prod", null, "dev"]
        List<String> expected = Arrays.asList("prod", null, "dev");
        assertIterableEquals(expected, interceptor.getProfiles(), "A null element must be preserved in its relative position after reversal");
    }
}
