package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import io.smallrye.config.ConfigMappings;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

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
