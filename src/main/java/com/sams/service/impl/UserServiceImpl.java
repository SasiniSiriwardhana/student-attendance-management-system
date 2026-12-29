package com.sams.service.impl;
import com.sams.dao.UserDAO;
import com.sams.dao.impl.UserDAOImpl;
import com.sams.entity.User;
import com.sams.service.UserService;
import com.sams.util.PasswordUtil;
import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserDAO userDAO;

    public UserServiceImpl() {
        this(new UserDAOImpl());
    }

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim());
        if (user != null && PasswordUtil.verifyPassword(password, user.getPassword())) {
            // Upgrade legacy plain-text passwords to BCrypt on successful login
            if (!PasswordUtil.isHashed(user.getPassword())) {
                user.setPassword(PasswordUtil.hashPassword(password));
                userDAO.update(user);
            }
            return user;
        }
        return null;
    }

    @Override
    public void addUser(User user) {
        if (user.getPassword() != null && !PasswordUtil.isHashed(user.getPassword())) {
            user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        }
        userDAO.save(user);
    }

    @Override
    public void updateUser(User user) {
        if (user.getPassword() != null && !PasswordUtil.isHashed(user.getPassword())) {
            user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        }
        userDAO.update(user);
    }

    @Override
    public void deleteUser(int id) { userDAO.delete(id); }

    @Override
    public User getUserById(int id) { return userDAO.findById(id); }

    @Override
    public List<User> getAllUsers() { return userDAO.findAll(); }
}
