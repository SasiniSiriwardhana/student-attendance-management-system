package com.sams.service;

import com.sams.dao.UserDAO;
import com.sams.entity.User;
import com.sams.service.impl.UserServiceImpl;
import com.sams.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private static class InMemoryUserDAO implements UserDAO {
        private final Map<Integer, User> store = new HashMap<>();
        private int seq = 1;
        boolean updatedCalled = false;

        @Override
        public void save(User entity) {
            if (entity.getUserId() == null) {
                entity.setUserId(seq++);
            }
            store.put(entity.getUserId(), entity);
        }

        @Override
        public void update(User entity) {
            updatedCalled = true;
            store.put(entity.getUserId(), entity);
        }

        @Override
        public void delete(Integer id) {
            store.remove(id);
        }

        @Override
        public User findById(Integer id) {
            return store.get(id);
        }

        @Override
        public List<User> findAll() {
            return List.copyOf(store.values());
        }

        @Override
        public User findByUsername(String username) {
            return store.values().stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst()
                    .orElse(null);
        }
    }

    @Test
    void addUserHashesPlainTextPassword() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        UserService service = new UserServiceImpl(dao);

        User user = new User("admin", "admin123", "Admin");
        service.addUser(user);

        assertTrue(PasswordUtil.isHashed(user.getPassword()));
        assertTrue(PasswordUtil.verifyPassword("admin123", user.getPassword()));
    }

    @Test
    void authenticateUpgradesLegacyPlainTextPasswordToBCrypt() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        User legacy = new User("lecturer1", "pass123", "Lecturer");
        dao.save(legacy);

        UserService service = new UserServiceImpl(dao);
        User authenticated = service.authenticate("lecturer1", "pass123");

        assertNotNull(authenticated);
        assertTrue(dao.updatedCalled);
        assertTrue(PasswordUtil.isHashed(authenticated.getPassword()));
    }

    @Test
    void authenticateRejectsBlankOrInvalidCredentials() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        UserService service = new UserServiceImpl(dao);
        service.addUser(new User("admin", "secret", "Admin"));

        assertNull(service.authenticate("", "secret"));
        assertNull(service.authenticate("admin", ""));
        assertNull(service.authenticate("admin", "wrong"));
        assertNull(service.authenticate("unknown", "secret"));
    }
}
