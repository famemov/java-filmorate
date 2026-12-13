package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserControllerTest {
    private final UserController controller = new UserController();

    @Test
    void rejectsBlankEmailOrEmailWithoutAtSign() {
        checkRejectsBlankEmailOrEmailWithoutAtSign(null);
        checkRejectsBlankEmailOrEmailWithoutAtSign("");
        checkRejectsBlankEmailOrEmailWithoutAtSign(" ");
        checkRejectsBlankEmailOrEmailWithoutAtSign("user.example.com");
    }

    private void checkRejectsBlankEmailOrEmailWithoutAtSign(String email) {
        User user = validUser();
        user.setEmail(email);
        assertThrows(ValidationException.class, () -> controller.create(user));
    }

    @Test
    void rejectsBlankLoginOrLoginWithWhitespace() {
        checkRejectsBlankLoginOrLoginWithWhitespace(null);
        checkRejectsBlankLoginOrLoginWithWhitespace("");
        checkRejectsBlankLoginOrLoginWithWhitespace(" ");
        checkRejectsBlankLoginOrLoginWithWhitespace("user login");
        checkRejectsBlankLoginOrLoginWithWhitespace("user\tlogin");
    }

    private void checkRejectsBlankLoginOrLoginWithWhitespace(String login) {
        User user = validUser();
        user.setLogin(login);
        assertThrows(ValidationException.class, () -> controller.create(user));
    }

    @Test
    void usesLoginWhenNameIsBlank() {
        checkUsesLoginWhenNameIsBlank(null);
        checkUsesLoginWhenNameIsBlank("");
        checkUsesLoginWhenNameIsBlank(" ");
    }

    private void checkUsesLoginWhenNameIsBlank(String name) {
        User user = validUser();
        user.setName(name);
        assertEquals(user.getLogin(), controller.create(user).getName());
    }

    @Test
    void acceptsBirthdayToday() {
        User user = validUser();
        user.setBirthday(LocalDate.now());
        assertNotNull(controller.create(user).getId());
    }

    @Test
    void rejectsBirthdayTomorrow() {
        User user = validUser();
        user.setBirthday(LocalDate.now().plusDays(1));
        assertThrows(ValidationException.class, () -> controller.create(user));
    }

    @Test
    void rejectsInvalidUpdateAndKeepsSavedUser() {
        User saved = controller.create(validUser());
        User update = validUser();
        update.setId(saved.getId());
        update.setLogin("invalid login");

        assertThrows(ValidationException.class, () -> controller.update(update));
        assertEquals("user", controller.userPage().getFirst().getLogin());
    }

    private User validUser() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setLogin("user");
        user.setName("Имя");
        user.setBirthday(LocalDate.of(2000, 1, 1));
        return user;
    }
}
