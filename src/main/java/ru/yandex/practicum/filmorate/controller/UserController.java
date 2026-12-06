package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    @GetMapping
    public List<User> userPage() {
        return List.copyOf(users.values());
    }

    @PostMapping
    public User create(@RequestBody User user) {
        validate(user);
        useLoginIfNameIsBlank(user);
        user.setId(nextId.getAndIncrement());
        users.put(user.getId(), user);
        log.info("Создан пользователь с id {}", user.getId());
        return user;
    }

    @PutMapping
    public User update(@RequestBody User user) {
        validate(user);
        if (user.getId() == null) {
            throw validationError("Id должен быть указан");
        }
        useLoginIfNameIsBlank(user);
        if (users.replace(user.getId(), user) == null) {
            log.warn("Пользователь с id {} не найден", user.getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден");
        }

        log.info("Обновлён пользователь с id {}", user.getId());
        return user;
    }

    private void validate(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank() || !user.getEmail().contains("@")) {
            throw validationError("Электронная почта должна содержать символ @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank()
                || user.getLogin().codePoints().anyMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c))) {
            throw validationError("Логин должен быть непустым и не содержать пробелов");
        }
        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            throw validationError("Дата рождения не может быть в будущем");
        }
    }

    private void useLoginIfNameIsBlank(User user) {
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
    }

    private ValidationException validationError(String message) {
        log.warn("Ошибка валидации пользователя: {}", message);
        return new ValidationException(message);
    }
}
