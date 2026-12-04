package ru.skypro.homework;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import javax.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MarketplacePersistenceTests {

    @Autowired private UserRepository users;
    @Autowired private AdRepository ads;
    @Autowired private CommentRepository comments;
    @Autowired private UserMapper userMapper;
    @Autowired private AdMapper adMapper;
    @Autowired private CommentMapper commentMapper;
    @Autowired private PasswordEncoder encoder;
    @Autowired private EntityManager entityManager;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void savesRelatedEntitiesAndMapsThemToTheApi() {
        UserEntity author = saveAuthor();
        AdEntity ad = saveAd(author);
        CreateOrUpdateComment message = new CreateOrUpdateComment();
        message.setText("Стол ещё продаётся?");
        long postedAt = 1_700_000_000_000L;
        int commentId =
                comments.saveAndFlush(commentMapper.toEntity(message, ad, author, postedAt))
                        .getId();
        entityManager.clear();

        AdEntity loaded = ads.findAllByAuthor_Id(author.getId()).get(0);
        assertThat(
                        entityManager
                                .getEntityManagerFactory()
                                .getPersistenceUnitUtil()
                                .isLoaded(loaded, "author"))
                .isFalse();
        ExtendedAd listed = adMapper.toExtendedDto(loaded);
        assertThat(listed.getPk()).isEqualTo(ad.getId());
        assertThat(listed.getEmail()).isEqualTo(author.getEmail());
        assertThat(listed.getPhone()).isEqualTo(author.getPhone());

        Comment comment =
                commentMapper.toDto(comments.findByIdAndAd_Id(commentId, ad.getId()).orElseThrow());
        assertThat(comment.getAuthor()).isEqualTo(author.getId());
        assertThat(comment.getAuthorFirstName()).isEqualTo("Ирина");
        assertThat(comment.getCreatedAt()).isEqualTo(postedAt);
        assertThat(comment.getText()).isEqualTo(message.getText());
        assertThat(
                        commentMapper
                                .toComments(
                                        comments.findAllByAd_IdOrderByCreatedAtAscIdAsc(ad.getId()))
                                .getCount())
                .isEqualTo(1);

        UserEntity profile = users.findByEmail(author.getEmail()).orElseThrow();
        assertThat(userMapper.toDto(profile).getEmail()).isEqualTo(author.getEmail());
        assertThat(encoder.matches("password123", profile.getPasswordHash())).isTrue();
        UpdateUser changes = new UpdateUser();
        changes.setFirstName("Мария");
        userMapper.update(changes, profile);
        assertThat(userMapper.toUpdateDto(profile).getFirstName()).isEqualTo("Мария");
        assertThat(profile.getLastName()).isEqualTo("Иванова");
        assertThat(profile.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void deletingAnAdCascadesToItsComments() {
        UserEntity author = saveAuthor();
        AdEntity ad = saveAd(author);
        CreateOrUpdateComment message = new CreateOrUpdateComment();
        message.setText("Ещё актуально?");
        int commentId =
                comments.saveAndFlush(commentMapper.toEntity(message, ad, author, 0L)).getId();

        ads.delete(ad);
        ads.flush();
        entityManager.clear();

        assertThat(comments.findById(commentId)).isEmpty();
        assertThat(users.findById(author.getId())).isPresent();
    }

    @Test
    void databaseRejectsAdPricesOutsideTheApiRange() {
        UserEntity author = saveAuthor();

        assertThatThrownBy(
                        () ->
                                jdbc.update(
                                        "INSERT INTO ads (author_id, price) VALUES (?, ?)",
                                        author.getId(),
                                        -1))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_ads_price");
    }

    private UserEntity saveAuthor() {
        Register registration = new Register();
        registration.setUsername("irina@example.com");
        registration.setPassword("password123");
        registration.setFirstName("Ирина");
        registration.setLastName("Иванова");
        registration.setPhone("+7 (999) 123-45-67");
        registration.setRole(Role.ADMIN);
        String passwordHash = encoder.encode(registration.getPassword());
        return users.saveAndFlush(userMapper.toEntity(registration, passwordHash, Role.USER));
    }

    private AdEntity saveAd(UserEntity author) {
        CreateOrUpdateAd details = new CreateOrUpdateAd();
        details.setTitle("Рабочий стол");
        details.setDescription("Стол в хорошем состоянии");
        details.setPrice(1500);
        return ads.saveAndFlush(adMapper.toEntity(details, author));
    }
}
