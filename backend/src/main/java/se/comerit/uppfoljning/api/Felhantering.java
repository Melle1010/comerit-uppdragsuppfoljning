package se.comerit.uppfoljning.api;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Gör om fel till svar med ett läsbart meddelande på svenska. */
@RestControllerAdvice
public class Felhantering {

    public record Fel(String meddelande) {
    }

    @ExceptionHandler(HittadesInteException.class)
    ResponseEntity<Fel> hittadesInte(HittadesInteException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new Fel(e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Fel> ogiltigt(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new Fel(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<Fel> felTyp(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(new Fel("Ogiltigt värde för " + e.getName()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Fel> valideringsfel(MethodArgumentNotValidException e) {
        String text = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(new Fel(text));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Fel> konflikt(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new Fel("Datan krockar med befintliga uppgifter, t.ex. ett namn som redan finns."));
    }

}
