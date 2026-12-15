package ru.skypro.homework;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.Map;
import javax.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MarketplaceAccessTests {

    private static final String OWNER = "owner@example.com";
    private static final String VISITOR = "visitor@example.com";
    private static final String ADMIN = "admin@example.com";
    private static final String PASSWORD = "password123";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;
    @Autowired private UserDetailsManager accounts;

    @Test
    void registeredUserIsAuthenticatedFromTheDatabase() throws Exception {
        register(OWNER);
        assertThat(
                        encoder.matches(
                                PASSWORD, users.findByEmail(OWNER).orElseThrow().getPasswordHash()))
                .isTrue();

        mvc.perform(get("/users/me").with(httpBasic(OWNER, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(OWNER))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mvc.perform(
                        post("/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        json.writeValueAsBytes(
                                                Map.of("username", OWNER, "password", PASSWORD))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyOwnerOrAdminCanModifyAnAdOrAComment() throws Exception {
        register(OWNER);
        register(VISITOR);
        register(ADMIN);
        jdbc.update("UPDATE app_users SET role = 'ADMIN' WHERE email = ?", ADMIN);
        entityManager.clear();

        int adId = createAd();
        var comment =
                mvc.perform(
                                post("/ads/{adId}/comments", adId)
                                        .with(httpBasic(OWNER, PASSWORD))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                json.writeValueAsBytes(
                                                        Map.of("text", "Описание актуально?"))))
                        .andExpect(status().isOk())
                        .andReturn();
        int commentId =
                json.readTree(comment.getResponse().getContentAsByteArray()).get("pk").asInt();

        mvc.perform(delete("/ads/{id}", adId).with(httpBasic(VISITOR, PASSWORD)))
                .andExpect(status().isForbidden());
        mvc.perform(
                        delete("/ads/{adId}/comments/{commentId}", adId, commentId)
                                .with(httpBasic(VISITOR, PASSWORD)))
                .andExpect(status().isForbidden());
        mvc.perform(
                        patch("/ads/{adId}/comments/{commentId}", adId, commentId)
                                .with(httpBasic(ADMIN, PASSWORD))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        json.writeValueAsBytes(
                                                Map.of("text", "Текст изменён администратором"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Текст изменён администратором"));
        mvc.perform(delete("/ads/{id}", adId).with(httpBasic(ADMIN, PASSWORD)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/ads/{id}/comments", adId).with(httpBasic(OWNER, PASSWORD)))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicAdsCanBeReadWithoutACredentialsHeader() throws Exception {
        mvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").isNumber())
                .andExpect(jsonPath("$.results").isArray());
    }

    @Test
    @WithMockUser(roles = "OBSERVER")
    void filterRejectsWritesForAnUnsupportedRole() throws Exception {
        mvc.perform(post("/ads")).andExpect(status().isForbidden());
        mvc.perform(patch("/ads/1")).andExpect(status().isForbidden());
        mvc.perform(delete("/ads/1/comments/1")).andExpect(status().isForbidden());
    }

    @Test
    void wrongLoginReturns401AndWrongCurrentPasswordReturns400() throws Exception {
        register(OWNER);
        mvc.perform(
                        post("/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        json.writeValueAsBytes(
                                                Map.of("username", OWNER, "password", "wrong"))))
                .andExpect(status().isUnauthorized());

        changePassword("wrongPass1", "replacement123", status().isBadRequest());
        changePassword(PASSWORD, "123", status().isBadRequest());
        changePassword(PASSWORD, "replacement123", status().isOk());
        mvc.perform(get("/users/me").with(httpBasic(OWNER, PASSWORD)))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/users/me").with(httpBasic(OWNER, "replacement123")))
                .andExpect(status().isOk());

        entityManager.clear();
        String hash = users.findByEmail(OWNER).orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo("replacement123");
        assertThat(encoder.matches("replacement123", hash)).isTrue();
    }

    @Test
    void managesCredentialsAndAccountStatusInTheDatabase() {
        String name = "manager@example.com";
        var account =
                User.withUsername(name).password(encoder.encode(PASSWORD)).roles("USER").build();

        accounts.createUser(account);
        assertThat(accounts.userExists(name)).isTrue();
        assertThat(accounts.loadUserByUsername(name).isEnabled()).isTrue();

        accounts.updateUser(User.withUserDetails(account).disabled(true).roles("ADMIN").build());
        var disabled = accounts.loadUserByUsername(name);
        assertThat(disabled.isEnabled()).isFalse();
        assertThat(disabled.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");

        accounts.deleteUser(name);
        assertThat(accounts.userExists(name)).isFalse();
        assertThatThrownBy(() -> accounts.loadUserByUsername(name))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    private void changePassword(String oldPassword, String newPassword, ResultMatcher expected)
            throws Exception {
        mvc.perform(
                        post("/users/set_password")
                                .with(httpBasic(OWNER, PASSWORD))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        json.writeValueAsBytes(
                                                Map.of(
                                                        "currentPassword",
                                                        oldPassword,
                                                        "newPassword",
                                                        newPassword))))
                .andExpect(expected);
    }

    private void register(String email) throws Exception {
        mvc.perform(
                        post("/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        json.writeValueAsBytes(
                                                Map.of("username", email, "password", PASSWORD))))
                .andExpect(status().isCreated());
    }

    private int createAd() throws Exception {
        MockMultipartFile properties =
                new MockMultipartFile(
                        "properties",
                        "",
                        MediaType.APPLICATION_JSON_VALUE,
                        json.writeValueAsBytes(
                                Map.of(
                                        "title",
                                        "Стол",
                                        "price",
                                        1500,
                                        "description",
                                        "Стол в хорошем состоянии")));
        try (InputStream png = new ClassPathResource("test-image.png").getInputStream()) {
            MockMultipartFile image =
                    new MockMultipartFile(
                            "image", "test-image.png", MediaType.IMAGE_PNG_VALUE, png);
            var response =
                    mvc.perform(
                                    multipart("/ads")
                                            .file(properties)
                                            .file(image)
                                            .with(httpBasic(OWNER, PASSWORD)))
                            .andExpect(status().isCreated())
                            .andReturn();
            return json.readTree(response.getResponse().getContentAsByteArray()).get("pk").asInt();
        }
    }

    @Test
    void avatarAndAdImagesAreServedFromDisk() throws Exception {
        register(OWNER);
        int id = createAd();
        byte[] png;
        try (InputStream input = new ClassPathResource("test-image.png").getInputStream()) {
            png = input.readAllBytes();
        }
        for (String resource : java.util.List.of("/users/me", "/ads/" + id)) {
            mvc.perform(
                            multipart(
                                            org.springframework.http.HttpMethod.PATCH,
                                            resource + "/image")
                                    .file(
                                            new MockMultipartFile(
                                                    "image", "photo.png", "image/png", png))
                                    .with(httpBasic(OWNER, PASSWORD)))
                    .andExpect(status().isOk());
            var response =
                    mvc.perform(get(resource).with(httpBasic(OWNER, PASSWORD)))
                            .andExpect(status().isOk())
                            .andReturn()
                            .getResponse();
            String url = json.readTree(response.getContentAsByteArray()).get("image").asText();
            assertThat(url).startsWith("/images/");
            assertThat(
                            java.nio.file.Files.readAllBytes(
                                    java.nio.file.Path.of(
                                            "target/test-images",
                                            url.substring("/images/".length()))))
                    .isEqualTo(png);
            assertThat(
                            jdbc.queryForObject(
                                    "SELECT COUNT(*) FROM images WHERE path = ?",
                                    Integer.class,
                                    url))
                    .isZero();
            var result = mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse();
            assertThat(result.getContentType()).isEqualTo("image/png");
            assertThat(result.getContentAsByteArray()).isEqualTo(png);
        }
    }

    @Test
    void existingDatabaseImagesRemainAvailable() throws Exception {
        String url = "/images/" + java.util.UUID.randomUUID();
        try (InputStream input = new ClassPathResource("test-image.png").getInputStream()) {
            byte[] png = input.readAllBytes();
            jdbc.update(
                    "INSERT INTO images (path, media_type, content) VALUES (?, ?, ?)",
                    url,
                    "image/png",
                    png);
            var result = mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse();
            assertThat(result.getContentAsByteArray()).isEqualTo(png);
        }
    }
}
