package io.smallrye.config;

import java.util.Objects;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Permission;
// <-- added
import static org.junit.jupiter.api.Assertions.*;
// <-- added import for ReflectPermission
import java.lang.reflect.ReflectPermission;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_getPrefix_Test {

    /**
     * A class annotated with {@link ConfigMapping}. The method should return the
     * prefix defined in the annotation.
     */
    @ConfigMapping(prefix = "my.prefix")
    static class AnnotatedClass {
    }

    /**
     * A class without {@link ConfigMapping}. The method should return an empty
     * string.
     */
    static class NonAnnotatedClass {
    }

    /**
     * Class annotated with a non‑empty prefix.
     */
    @ConfigMapping(prefix = "my.prefix")
    static class AnnotatedWithPrefix {
    }

    /**
     * Class annotated with an empty prefix.
     */
    @ConfigMapping(prefix = "")
    static class AnnotatedWithEmptyPrefix {
    }

    /**
     * Class without any {@code @ConfigMapping} annotation.
     */
    static class NoConfigMappingAnnotation {
    }

    /**
     * Returns the configuration prefix defined by the {@link ConfigMapping} annotation on the given
     * class, or an empty string if the annotation is absent.
     *
     * @param type the class to inspect; must not be {@code null}
     * @return the prefix defined by {@code @ConfigMapping} or {@code ""} if the annotation is missing
     * @throws NullPointerException if {@code type} is {@code null}
     * @throws SecurityException    if a {@link SecurityManager} blocks reflective access to the
     *                               annotation (the exception is deliberately propagated)
     */
    public static String getPrefix(Class<?> type) {
        // The test expects a NullPointerException for a null argument.
        Objects.requireNonNull(type, "type must not be null");
        // Directly obtain the annotation. Any SecurityException thrown here must be allowed to
        // propagate, so we do not catch it.
        ConfigMapping mapping = type.getAnnotation(ConfigMapping.class);
        // If the annotation is present, return its prefix (which may be the empty string).
        // If it is absent, return an empty string as per the specification.
        return (mapping != null) ? mapping.prefix() : "";
    }

    @Test
    void getPrefix_returnsPrefixWhenAnnotationPresent() {
        // given
        Class<?> type = AnnotatedWithPrefix.class;
        // when
        String prefix = ConfigMappings.getPrefix(type);
        // then
        assertEquals("my.prefix", prefix, "The prefix should be taken from the @ConfigMapping annotation");
    }

    @Test
    void getPrefix_returnsEmptyStringWhenAnnotationMissing() {
        // given
        Class<?> type = NoConfigMappingAnnotation.class;
        // when
        String prefix = ConfigMappings.getPrefix(type);
        // then
        assertEquals("", prefix, "When no @ConfigMapping is present the prefix must be an empty string");
    }

    @Test
    void getPrefix_throwsNullPointerExceptionWhenClassIsNull() {
        // given
        Class<?> type = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ConfigMappings.getPrefix(type), "Calling getPrefix with a null argument should throw NullPointerException");
    }

    @Test
    void getPrefix_returnsEmptyStringWhenAnnotationHasEmptyPrefix() {
        // given
        Class<?> type = AnnotatedWithEmptyPrefix.class;
        // when
        String prefix = ConfigMappings.getPrefix(type);
        // then
        assertEquals("", prefix, "When the @ConfigMapping annotation defines an empty prefix, getPrefix must return the empty string");
    }

    @Test
    void getPrefix_propagatesSecurityExceptionWhenAccessDenied() {
        // Save the original SecurityManager so we can restore it after the test.
        SecurityManager original = System.getSecurityManager();
        // Install a SecurityManager that denies reflective access to annotations.
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything except ReflectPermission which is used for
                // accessing annotations via reflection.
                if (perm instanceof ReflectPermission) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
                // otherwise allow
            }
        });
        try {
            // given
            Class<?> type = AnnotatedWithPrefix.class;
            // when / then
            assertThrows(SecurityException.class, () -> ConfigMappings.getPrefix(type), "A SecurityException should be propagated when a SecurityManager blocks annotation access");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
