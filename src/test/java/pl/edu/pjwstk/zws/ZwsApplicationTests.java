package pl.edu.pjwstk.zws;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pl.edu.pjwstk.zws.domain.UserAccount;
import pl.edu.pjwstk.zws.sso.SsoAdapter;
import pl.edu.pjwstk.zws.sso.SsoAuthResult;
import pl.edu.pjwstk.zws.sso.SsoAuthStatus;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ZwsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SsoAdapter ssoAdapter;

    @Test
    void publicEventListWorksWithoutLogin_F02() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void organizerPanelBlockedForAnonymous_F06() throws Exception {
        mockMvc.perform(get("/organizer/events"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userAccountEntityHasNoPasswordField_NF_Security() {
        boolean hasPassword = Arrays.stream(UserAccount.class.getDeclaredFields())
                .map(Field::getName)
                .anyMatch(name -> name.toLowerCase().contains("pass"));
        assertThat(hasPassword).isFalse();
    }

    @Test
    void ssoAdapterContractHandlesValidInvalidAndUnavailable_I01() {
        SsoAuthResult ok = ssoAdapter.exchangeAuthCode("PJATK-s33527");
        assertThat(ok.status()).isEqualTo(SsoAuthStatus.AUTHENTICATED);
        assertThat(ok.studentIndex()).isEqualTo("s33527");

        SsoAuthResult bad = ssoAdapter.exchangeAuthCode("EXT-99999");
        assertThat(bad.status()).isEqualTo(SsoAuthStatus.INVALID_CREDENTIALS);

        SsoAuthResult down = ssoAdapter.exchangeAuthCode("SIMULATE_DOWN");
        assertThat(down.status()).isEqualTo(SsoAuthStatus.PROVIDER_UNAVAILABLE);
    }
}
