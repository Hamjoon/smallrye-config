package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class PropertyName_hashCode_Test {

    // ----------------------------------------------------------------------
    @Nested
    @DisplayName("hashCode edge‑case scenarios")
    class HashCodeEdgeCases {

        /**
         * Provides test data extracted from the JSON specification.
         *
         * @return a stream of arguments: {@code name}, {@code expectedHash}
         */
        static Stream<Arguments> hashCodeProvider() {
            return Stream.of(// 1. Empty property name – hash stays 0
            Arguments.of("", 0), // 2. Name with only regular characters – hash stays 0
            Arguments.of("abc", 0), // 3. Name starts with a dot – first qualifying char contributes its ASCII value (46)
            Arguments.of(".abc", 46), // 4. Two dots in the name – each dot updates the hash
            //    hash = ((0 * 31) + '.') = 46
            //    hash = (31 * 46) + '.' = 1472
            Arguments.of("a.b.c", 1472), // 5. Brackets contribute '[' (91) then ']' (93)
            //    hash = (0 * 31) + '[' = 91
            //    hash = (31 * 91) + ']' = 2914
            Arguments.of("[foo]", 2914), // 6. All special characters inside quotes – they are ignored
            Arguments.of("\".[]\"", 0), // 7. Quoted segment followed by a dot – only the dot contributes
            Arguments.of("\"abc\".def", 46), // 8. Mixed quoted and unquoted parts – dot inside quotes ignored,
            //    brackets after the quote contribute
            Arguments.of("a\".b\"[c]", 2914), // 9. Brackets inside quotes – ignored
            Arguments.of("\"[.]\"", 0), // 10. Dots outside quotes with a quoted segment in between – both outer dots contribute
            //     First dot: 46
            //     Second dot: 31*46 + 46 = 1472
            Arguments.of(".\"[.]\".", 1472));
        }

        @ParameterizedTest(name = "hashCode(''{0}'') = {1}")
        @MethodSource("hashCodeProvider")
        void hashCodeComputesExpectedValue(String name, int expectedHash) {
            // Arrange
            PropertyName pn = new PropertyName(name);
            // Act
            int actual = pn.hashCode();
            // Assert
            assertEquals(expectedHash, actual, () -> String.format("Unexpected hash for name \"%s\". Expected %d but got %d.", name, expectedHash, actual));
        }
    }

    @Test
    void hashCodeConsistentWithEquals() {
        // Same literal – hash codes must be identical
        assertEquals(new PropertyName("foo").hashCode(), new PropertyName("foo").hashCode());
        // Simple dotted name
        assertEquals(new PropertyName("foo.bar").hashCode(), new PropertyName("foo.bar").hashCode());
        // Wild‑card mapping – "foo.*" should map to "foo.bar"
        assertEquals(new PropertyName("foo.*").hashCode(), new PropertyName("foo.bar").hashCode());
        // Wild‑card in the middle of the path
        assertEquals(new PropertyName("foo.*.bar").hashCode(), new PropertyName("foo.bar.bar").hashCode());
        // Quoted segment – should be treated the same as the wildcard
        assertEquals(new PropertyName("foo.*.bar").hashCode(), new PropertyName("foo.\"bar\".bar").hashCode());
        // Re‑hashing the same quoted string
        assertEquals(new PropertyName("foo.\"bar\".bar").hashCode(), new PropertyName("foo.\"bar\".bar").hashCode());
        // Wild‑card with a hyphenated quoted segment
        assertEquals(new PropertyName("foo.*.bar").hashCode(), new PropertyName("foo.\"bar-baz\".bar").hashCode());
        assertEquals(new PropertyName("foo.\"bar-baz\".bar").hashCode(), new PropertyName("foo.\"bar-baz\".bar").hashCode());
        // Ensure different logical names produce different hash codes
        assertNotEquals(new PropertyName("foo.bar.baz[*]").hashCode(), new PropertyName("foo.bar.*").hashCode());
    }

    @Test
    void hashCodeHandlesArrayNotationAndWildcards() {
        // Array wildcard vs concrete index – should be equal
        assertEquals(new PropertyName("foo.bar[*]").hashCode(), new PropertyName("foo.bar[0]").hashCode());
        // Mixed wildcard and concrete index
        assertEquals(new PropertyName("foo.*[*]").hashCode(), new PropertyName("foo.bar[0]").hashCode());
        // Different concrete index but same wildcard pattern
        assertEquals(new PropertyName("foo.*[*]").hashCode(), new PropertyName("foo.baz[1]").hashCode());
        // Wildcard with non‑numeric index – should NOT be equal
        assertNotEquals(new PropertyName("foo.*[*]").hashCode(), new PropertyName("foo.baz[x]").hashCode());
        // Two‑level wildcard vs concrete path
        assertEquals(new PropertyName("foo.*[*].bar[*]").hashCode(), new PropertyName("foo.baz[0].bar[0]").hashCode());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("hashCode throws NPE when name field is null")
    void hashCode_nullName_throwsNPE() throws Exception {
        // Use reflection to instantiate PropertyName with a null name,
        // even if the public constructor does not allow it.
        Constructor<PropertyName> ctor = PropertyName.class.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);
        PropertyName pn = ctor.newInstance((String) null);
        // The call should raise NPE because the implementation dereferences `name`.
        assertThrows(NullPointerException.class, pn::hashCode, "hashCode() should throw NullPointerException when the internal name is null");
    }
}
