package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.security.Permission;
import java.util.stream.Stream;

class SysPropConfigSource_getValue_Test {

    private static final String PROP_NAME = "my.prop";

    private static final String PROP_VALUE = "hello";

    private static final String PROFILED_PROP_NAME = "%my.prop";

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean environment before each test
        System.clearProperty(PROP_NAME);
        System.clearProperty(PROFILED_PROP_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any system properties that might have been set during a test
        System.clearProperty(PROP_NAME);
        System.clearProperty("%" + PROP_NAME);
        // Reset any custom SecurityManager that a test may have installed
        System.setSecurityManager(null);
    }

    /**
     * Creates a {@link SysPropConfigSource} instance with the desired
     * {@code hasProfiledName} flag using reflection.
     */
    private static SysPropConfigSource createSource(boolean hasProfiledName) throws Exception {
        SysPropConfigSource source = new SysPropConfigSource();
        Field f = SysPropConfigSource.class.getDeclaredField("hasProfiledName");
        f.setAccessible(true);
        f.setBoolean(source, hasProfiledName);
        return source;
    }

    /**
     * Installs a {@link SecurityManager} that throws {@link SecurityException}
     * for any attempt to read a system property.
     */
    private static void installDenyAllSecurityManager() {
        SecurityManager denyAll = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // allow everything else
            }

            @Override
            public void checkPropertyAccess(String key) {
                throw new SecurityException("Access to system property '" + key + "' is denied");
            }
        };
        System.setSecurityManager(denyAll);
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> provider_falseStartsWithPercent() {
        return Stream.of(// expected null
        Arguments.of("%my.prop", null));
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> provider_falseNoPercent() {
        return Stream.of(Arguments.of("my.prop", "valueFromSystem"));
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> provider_falseEmptyName() {
        return Stream.of(// System.getProperty("") returns null by default
        Arguments.of("", null));
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> provider_trueStartsWithPercent() {
        return Stream.of(Arguments.of("%profile.prop", "profileValue"));
    }

    // ----------------------------------------------------------------------
    private static Stream<Arguments> provider_trueNoPercent() {
        return Stream.of(Arguments.of("regular.prop", "regularValue"));
    }

    @Test
    void getValueReturnsSystemProperty() {
        // given
        System.setProperty(PROP_NAME, PROP_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        String value = source.getValue(PROP_NAME);
        // then
        assertEquals(PROP_VALUE, value, "The value returned should match the system property");
    }

    @Test
    void getValueReturnsNullWhenPropertyNameStartsWithPercentAndNoProfiledName() {
        // given
        System.setProperty(PROFILED_PROP_NAME, PROP_VALUE);
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        String value = source.getValue(PROFILED_PROP_NAME);
        // then
        // The source does not have a profiled name (hasProfiledName == false),
        // therefore a leading '%' should cause a null result regardless of the system property.
        assertNull(value, "A property name starting with '%' should return null when no profiled name is present");
    }

    @Test
    void getValueReturnsNullForEmptyPropertyName() {
        // given
        SysPropConfigSource source = new SysPropConfigSource();
        // when
        String value = source.getValue("");
        // then
        assertNull(value, "An empty property name should result in null");
    }

    @ParameterizedTest(name = "hasProfiledName=false, propertyName=''{0}'' → expected null")
    @MethodSource("provider_falseStartsWithPercent")
    void test_falseHasProfiledName_propertyStartsWithPercent(String propertyName, String expected) throws Exception {
        // No system property should be consulted, but we set one to ensure it is ignored
        System.setProperty(propertyName, "shouldNotBeSeen");
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(propertyName);
        assertNull(result, "When hasProfiledName is false and name starts with '%', result must be null");
    }

    @ParameterizedTest(name = "hasProfiledName=false, propertyName=''{0}'' → expected ''{1}''")
    @MethodSource("provider_falseNoPercent")
    void test_falseHasProfiledName_propertyNoPercent(String propertyName, String expected) throws Exception {
        System.setProperty(propertyName, expected);
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(propertyName);
        assertEquals(expected, result, "The value should be read from the system property");
    }

    @ParameterizedTest(name = "hasProfiledName=false, empty property name → expected null")
    @MethodSource("provider_falseEmptyName")
    void test_falseHasProfiledName_emptyPropertyName(String propertyName, String expected) throws Exception {
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(propertyName);
        assertNull(result, "Empty property name should result in null (System.getProperty(\"\") is null)");
    }

    @ParameterizedTest(name = "hasProfiledName=true, propertyName=''{0}'' → expected ''{1}''")
    @MethodSource("provider_trueStartsWithPercent")
    void test_trueHasProfiledName_propertyStartsWithPercent(String propertyName, String expected) throws Exception {
        System.setProperty(propertyName, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(propertyName);
        assertEquals(expected, result, "When hasProfiledName is true, leading '%' is allowed");
    }

    @ParameterizedTest(name = "hasProfiledName=true, propertyName=''{0}'' → expected ''{1}''")
    @MethodSource("provider_trueNoPercent")
    void test_trueHasProfiledName_propertyNoPercent(String propertyName, String expected) throws Exception {
        System.setProperty(propertyName, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(propertyName);
        assertEquals(expected, result, "With a profiled name, any property name is resolved via system properties");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_nullPropertyName() throws Exception {
        SysPropConfigSource source = createSource(false);
        assertThrows(NullPointerException.class, () -> source.getValue(null), "Passing null should cause NullPointerException because the method calls isEmpty()");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_singlePercent() throws Exception {
        String prop = "%";
        // According to the guard, this should return null (starts with '%' and hasProfiledName=false)
        System.setProperty(prop, "shouldNotBeReturned");
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(prop);
        assertNull(result, "Single '%' with hasProfiledName=false must return null");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_singlePercent() throws Exception {
        String prop = "%";
        String expected = "singlePercentValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Single '%' is a valid property name when hasProfiledName=true");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_emptyPropertyName() throws Exception {
        SysPropConfigSource source = createSource(true);
        String result = source.getValue("");
        assertNull(result, "Empty property name still delegates to System.getProperty(\"\") which returns null");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_whitespacePropertyName() throws Exception {
        String prop = " ";
        String expected = "spaceValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Whitespace-only name is not empty and does not start with '%'");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_whitespacePropertyName() throws Exception {
        String prop = " ";
        String expected = "spaceValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Whitespace-only name works the same when hasProfiledName=true");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_leadingSpacePercent() throws Exception {
        String prop = " %my.prop";
        String expected = "leadingSpaceValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Leading space means the first char is not '%', guard is bypassed");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_leadingSpacePercent() throws Exception {
        String prop = " %my.prop";
        String expected = "leadingSpaceValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Even with profiled name, leading space bypasses the '%' guard");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_veryLongName() throws Exception {
        String prop = "very.long.property.name.with.many.sections.and.dots.and.numbers.1234567890";
        String expected = "longValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Long property name without leading '%' should be resolved");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_veryLongPercentName() throws Exception {
        String prop = "%very.long.property.name.with.many.sections.and.dots.and.numbers.1234567890";
        String expected = "longProfileValue";
        System.setProperty(prop, expected);
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(prop);
        assertEquals(expected, result, "Long property name starting with '%' is allowed when profiled");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_emptySystemProperty() throws Exception {
        String prop = "empty.prop";
        // empty string value
        System.setProperty(prop, "");
        SysPropConfigSource source = createSource(false);
        String result = source.getValue(prop);
        assertEquals("", result, "Empty string value should be returned as‑is");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_emptySystemProperty() throws Exception {
        String prop = "%empty.prop";
        // empty string value
        System.setProperty(prop, "");
        SysPropConfigSource source = createSource(true);
        String result = source.getValue(prop);
        assertEquals("", result, "Empty string value should be returned even with profiled name");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_falseHasProfiledName_securityException() throws Exception {
        installDenyAllSecurityManager();
        SysPropConfigSource source = createSource(false);
        assertThrows(SecurityException.class, () -> source.getValue("secure.prop"), "SecurityException should propagate when access to system property is denied");
    }

    @Test
    void test_falseHasProfiledName_securityExceptionEmptyName() throws Exception {
        installDenyAllSecurityManager();
        SysPropConfigSource source = createSource(false);
        assertThrows(SecurityException.class, () -> source.getValue(""), "SecurityException should propagate for empty property name when security manager denies access");
    }

    // ----------------------------------------------------------------------
    @Test
    void test_trueHasProfiledName_securityException() throws Exception {
        installDenyAllSecurityManager();
        SysPropConfigSource source = createSource(true);
        assertThrows(SecurityException.class, () -> source.getValue("secure.prop"), "SecurityException should propagate when profiled source tries to read a property");
    }

    @Test
    void test_trueHasProfiledName_securityExceptionPercentName() throws Exception {
        installDenyAllSecurityManager();
        SysPropConfigSource source = createSource(true);
        assertThrows(SecurityException.class, () -> source.getValue("%secure.prop"), "SecurityException should propagate for leading '%' when profiled source reads a property");
    }
}
