package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_convertProfile_6_SBTest {

    @Test
    public void testConvertProfile() {
        // null input should yield an empty list
        List<String> resultNull = ProfileConfigSourceInterceptor.convertProfile(null);
        assertThat(resultNull, is(empty()));

        // empty string should also yield an empty list
        List<String> resultEmpty = ProfileConfigSourceInterceptor.convertProfile("");
        assertThat(resultEmpty, is(empty()));

        // single profile without commas
        List<String> resultSingle = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertThat(resultSingle, contains("dev"));

        // multiple profiles separated by commas, with surrounding whitespace
        List<String> resultMultiple = ProfileConfigSourceInterceptor.convertProfile(" dev , test ,prod ");
        assertThat(resultMultiple, contains("dev", "test", "prod"));

        // profiles with extra empty entries (e.g., consecutive commas) should be ignored
        List<String> resultWithEmpty = ProfileConfigSourceInterceptor.convertProfile("alpha,,beta, ,gamma");
        assertThat(resultWithEmpty, contains("alpha", "beta", "gamma"));
    }
}
