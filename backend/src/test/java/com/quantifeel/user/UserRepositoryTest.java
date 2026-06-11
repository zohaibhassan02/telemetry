package com.quantifeel.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.quantifeel.RepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

@RepositoryTest
class UserRepositoryTest {

    @Autowired
    private UserRepository users;

    @Autowired
    private TestEntityManager em;

    @Test
    void persistsAndAssignsIdentity() {
        User saved = users.save(new User("op@quantifeel.io", "hash", Role.OPERATOR));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getRole()).isEqualTo(Role.OPERATOR);
    }

    @Test
    void findByEmailReturnsMatch() {
        users.save(new User("admin@quantifeel.io", "hash", Role.ADMIN));

        assertThat(users.findByEmail("admin@quantifeel.io"))
                .isPresent()
                .get()
                .extracting(User::getRole)
                .isEqualTo(Role.ADMIN);
        assertThat(users.findByEmail("missing@quantifeel.io")).isEmpty();
    }

    @Test
    void existsByEmailReflectsPersistence() {
        users.save(new User("exists@quantifeel.io", "hash", Role.OPERATOR));

        assertThat(users.existsByEmail("exists@quantifeel.io")).isTrue();
        assertThat(users.existsByEmail("nobody@quantifeel.io")).isFalse();
    }

    @Test
    void emailIsUnique() {
        users.save(new User("dupe@quantifeel.io", "hash", Role.OPERATOR));

        assertThatThrownBy(() -> {
            users.save(new User("dupe@quantifeel.io", "hash2", Role.ADMIN));
            em.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
