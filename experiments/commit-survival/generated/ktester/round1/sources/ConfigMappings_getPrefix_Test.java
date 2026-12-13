package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ConfigMappings_getPrefix_Test {

    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedMapping {
        // only the annotation is relevant for the test
    }

    static class NotAnnotated {
        // plain class without @ConfigMapping
    }

    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedWithPrefix {
    }

    @ConfigMapping(prefix = "")
    interface AnnotatedWithEmptyPrefix {
    }

    @ConfigMapping(prefix = " ")
    interface AnnotatedWithSpacePrefix {
    }

    @ConfigMapping(prefix = "my.prefix.")
    interface AnnotatedWithDotSuffix {
    }

    @ConfigMapping(prefix = "super.prefix")
    static class SuperAnnotated {
    }

    static class SubclassAnnotatedWithPrefix extends SuperAnnotated {
    }

    /**
     * Provides a stream of arguments: the class to inspect and the expected prefix.
     */
    private static Stream<Arguments> providePrefixCases() {
        return Stream.of(// annotated with a non‑empty prefix
        Arguments.of(AnnotatedWithPrefix.class, "my.prefix"), // annotated with an explicit empty prefix
        Arguments.of(AnnotatedWithEmptyPrefix.class, ""), // class without @ConfigMapping
        Arguments.of(NotAnnotated.class, ""), // primitive type (cannot be annotated)
        Arguments.of(int.class, ""), // array type (cannot be annotated)
        Arguments.of(String[].class, ""), // subclass – annotation is not inherited
        Arguments.of(SubclassAnnotatedWithPrefix.class, ""), // prefix consisting of a single space character
        Arguments.of(AnnotatedWithSpacePrefix.class, " "), // prefix with a trailing dot – should be returned unchanged
        Arguments.of(AnnotatedWithDotSuffix.class, "my.prefix."));
    }

    @Test
    void getPrefixReturnsAnnotationValue() {
        // given
        Class<?> type = AnnotatedWithPrefix.class;
        // when
        String prefix = ConfigMappings.getPrefix(type);
        // then
        assertEquals("my.prefix", prefix, "The prefix should be taken from the @ConfigMapping annotation");
    }

    @Test
    void getPrefixReturnsEmptyWhenNoAnnotationPresent() {
        // given
        Class<?> type = NotAnnotated.class;
        // when
        String prefix = ConfigMappings.getPrefix(type);
        // then
        assertEquals("", prefix, "When a class is not annotated with @ConfigMapping the prefix must be an empty string");
    }

    @Test
    void getPrefixThrowsNullPointerExceptionWhenClassIsNull() {
        // given
        Class<?> type = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigMappings.getPrefix(type), "Calling getPrefix with a null argument should throw NPE");
    }

    @ParameterizedTest(name = "getPrefix({0}) → \"{1}\"")
    @MethodSource("providePrefixCases")
    void getPrefixReturnsExpectedPrefix(Class<?> type, String expected) {
        // when
        String actual = ConfigMappings.getPrefix(type);
        // then
        assertEquals(expected, actual, () -> "Expected prefix \"" + expected + "\" for type " + type.getName());
    }
}
