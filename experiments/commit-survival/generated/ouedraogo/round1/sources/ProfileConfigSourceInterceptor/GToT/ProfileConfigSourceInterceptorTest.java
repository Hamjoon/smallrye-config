package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ProfileConfigSourceInterceptorTest {

    private static ConfigValue mockConfigValue(String name, String value, int sourceOrdinal) {
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getName()).thenReturn(name);
        Mockito.when(cv.getValue()).thenReturn(value);
        Mockito.when(cv.getSourceOrdinal()).thenReturn(sourceOrdinal);
        // the comparator used in the implementation only looks at source ordinal and position,
        // so we also stub getConfigSourceOrdinal() to the same value.
        Mockito.when(cv.getConfigSourceOrdinal()).thenReturn(sourceOrdinal);
        // make withName and withProfile return the same mock for chaining simplicity
        Mockito.when(cv.withName(Mockito.anyString())).thenAnswer(inv -> {
            ConfigValue newCv = mockConfigValue(inv.getArgument(0), value, sourceOrdinal);
            return newCv;
        });
        Mockito.when(cv.withProfile(Mockito.anyString())).thenAnswer(inv -> {
            ConfigValue newCv = mockConfigValue(name, value, sourceOrdinal);
            // we don't need to store profile for the tests, just ensure the method can be called
            return newCv;
        });
        return cv;
    }

    /** Simple implementation of ConfigSourceInterceptorContext used in the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> names = new ArrayList<>();

        void add(String name, ConfigValue value) {
            values.put(name, value);
            names.add(name);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in current tests
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Constructors                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_nullProfile_resultsInEmptyProfiles() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor((String) null);
        assertArrayEquals(new String[0], interceptor.getProfiles());
    }

    @Test
    public void constructor_stringProfile_multipleValuesAreTrimmedAndReversed() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev, prod , test");
        // convertProfile returns [dev, prod, test]; reverse -> [test, prod, dev]
        assertArrayEquals(new String[] { "test", "prod", "dev" }, interceptor.getProfiles());
    }

    @Test
    public void constructor_listProfile_isReversed() {
        List<String> list = Arrays.asList("alpha", "beta");
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(list);
        // reversed order
        assertArrayEquals(new String[] { "beta", "alpha" }, interceptor.getProfiles());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. activeName static method                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void activeName_nameWithoutPercent_isReturnedUnchanged() {
        String result = ProfileConfigSourceInterceptor.activeName("my.prop", new String[] { "dev" });
        assertEquals("my.prop", result);
    }

    @Test
    public void activeName_singleProfileMatch_isStripped() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev.my.prop", new String[] { "dev", "prod" });
        assertEquals("my.prop", result);
    }

    @Test
    public void activeName_singleProfileNoMatch_isReturnedUnchanged() {
        String result = ProfileConfigSourceInterceptor.activeName("%test.my.prop", new String[] { "dev", "prod" });
        assertEquals("%test.my.prop", result);
    }

    @Test
    public void activeName_multipleProfilesMatch_isStripped() {
        String result = ProfileConfigSourceInterceptor.activeName("%dev,prod.my.prop", new String[] { "prod", "dev" });
        assertEquals("my.prop", result);
    }

    @Test
    public void activeName_multipleProfilesNoMatch_isReturnedUnchanged() {
        String result = ProfileConfigSourceInterceptor.activeName("%qa,stage.my.prop", new String[] { "dev", "prod" });
        assertEquals("%qa,stage.my.prop", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. convertProfile static method                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void convertProfile_nullInput_returnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void convertProfile_emptyString_returnsEmptyList() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(result.isEmpty());
    }

    @Test
    public void convertProfile_commasAndSpaces_areTrimmed() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(" dev , prod , test ");
        assertThat(result, contains("dev", "prod", "test"));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. getProfileValue                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getProfileValue_foundInFirstProfile_returnsValueWithProfile() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue cv = mockConfigValue("%dev.my.prop", "value", 100);
        ctx.add("%dev.my.prop", cv);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev", "prod"));
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNotNull(result);
        // verify that withProfile was called – the mock returns a new instance,
        // so we just check that the name is unchanged.
        assertEquals("my.prop", result.getName());
    }

    @Test
    public void getProfileValue_notFound_returnsNull() {
        SimpleContext ctx = new SimpleContext(); // empty context
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(Arrays.asList("dev"));
        ConfigValue result = interceptor.getProfileValue(ctx, "my.prop");
        assertNull(result);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. getValue – main decision matrix                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_noProfiles_delegatesDirectly() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue original = mockConfigValue("my.prop", "orig", 200);
        ctx.add("my.prop", original);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor(new ArrayList<>());
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(original, result);
    }

    @Test
    public void getValue_profileValueFound_originalHigherOrdinalReturned() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue profileValue = mockConfigValue("%dev.my.prop", "profile", 100);
        ConfigValue originalValue = mockConfigValue("my.prop", "original", 300); // higher ordinal

        ctx.add("%dev.my.prop", profileValue);
        ctx.add("my.prop", originalValue);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // original has higher ordinal, should be returned unchanged
        assertSame(originalValue, result);
    }

    @Test
    public void getValue_profileValueFound_originalLowerOrdinalReturnedProfile() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue profileValue = mockConfigValue("%dev.my.prop", "profile", 300);
        ConfigValue originalValue = mockConfigValue("my.prop", "original", 100); // lower ordinal

        ctx.add("%dev.my.prop", profileValue);
        ctx.add("my.prop", originalValue);

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // profile value should be returned (with name normalized)
        assertEquals("my.prop", result.getName());
        // the mock returns a new instance for withName, so we just verify it's not the original
        assertNotSame(originalValue, result);
    }

    @Test
    public void getValue_profileValueFound_originalNull_returnsProfile() {
        SimpleContext ctx = new SimpleContext();
        ConfigValue profileValue = mockConfigValue("%dev.my.prop", "profile", 200);
        ctx.add("%dev.my.prop", profileValue);
        // no entry for "my.prop"

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertEquals("my.prop", result.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  6. iterateNames – name normalization                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void iterateNames_namesAreNormalizedAccordingToProfiles() {
        SimpleContext ctx = new SimpleContext();
        ctx.add("%dev.foo", mockConfigValue("%dev.foo", "v1", 100));
        ctx.add("bar", mockConfigValue("bar", "v2", 100));

        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev");
        Iterator<String> iterator = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);

        assertThat(result, containsInAnyOrder("foo", "bar"));
    }

    /* ---------------------------------------------------------------------- */
    /*  7. getProfiles accessor                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getProfiles_returnsInternalArrayReference() {
        ProfileConfigSourceInterceptor interceptor = new ProfileConfigSourceInterceptor("dev,prod");
        String[] profiles = interceptor.getProfiles();
        assertArrayEquals(new String[] { "prod", "dev" }, profiles);
    }
}
