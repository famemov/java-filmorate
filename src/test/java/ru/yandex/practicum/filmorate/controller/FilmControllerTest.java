package ru.yandex.practicum.filmorate.controller;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilmControllerTest {
    private final FilmController controller = new FilmController();

    @Test
    void filmNeedsAName() {
        checkInvalidName(null);
        checkInvalidName("");
        checkInvalidName(" ");
    }

    private void checkInvalidName(String name) {
        Film film = validFilm();
        film.setName(name);
        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void savesFilmAtTheLimits() {
        Film film = validFilm();
        film.setDescription("а".repeat(200));
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1);

        Film created = controller.createFilm(film);

        assertNotNull(created.getId());
        assertEquals(List.of(created), controller.getFilms());
    }

    @Test
    void rejectsLongDescription() {
        Film film = validFilm();
        film.setDescription("а".repeat(201));
        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void rejectsEarlyReleaseDate() {
        Film film = validFilm();
        film.setReleaseDate(LocalDate.of(1895, 12, 27));
        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void filmNeedsAReleaseDate() {
        Film film = validFilm();
        film.setReleaseDate(null);
        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void filmNeedsAPositiveDuration() {
        checkInvalidDuration(null);
        checkInvalidDuration(0);
        checkInvalidDuration(-1);
    }

    private void checkInvalidDuration(Integer duration) {
        Film film = validFilm();
        film.setDuration(duration);
        assertThrows(ValidationException.class, () -> controller.createFilm(film));
    }

    @Test
    void keepsFilmAfterInvalidUpdate() {
        Film saved = controller.createFilm(validFilm());
        Film update = validFilm();
        update.setId(saved.getId());
        update.setDuration(0);

        assertThrows(ValidationException.class, () -> controller.updateFilm(update));
        assertEquals(90, controller.getFilms().getFirst().getDuration());
    }

    private Film validFilm() {
        Film film = new Film();
        film.setName("Фильм");
        film.setDescription("Описание");
        film.setReleaseDate(LocalDate.of(2000, 1, 1));
        film.setDuration(90);
        return film;
    }
}
