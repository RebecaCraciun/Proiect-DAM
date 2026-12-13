package ro.dam.salafitness.application.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ro.dam.salafitness.domain.exception.BusinessRuleException;
import ro.dam.salafitness.domain.exception.EntitateNegasitaException;

import java.util.Map;
import java.util.TreeMap;

/**
 * Traduce exceptiile domeniului in coduri HTTP: 400 date invalide, 401 autentificare esuata, 403 rol nepotrivit,
 * 404 entitate inexistenta, 409 regula de business incalcata.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String REGULA_AUTENTIFICARE = "UC02";

    @ExceptionHandler(EntitateNegasitaException.class)
    public ResponseEntity<ErrorResponse> entitateNegasita(EntitateNegasitaException e) {
        return raspuns(HttpStatus.NOT_FOUND, null, e.getMessage(), null);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> regulaIncalcata(BusinessRuleException e) {
        HttpStatus status = REGULA_AUTENTIFICARE.equals(e.getCodRegula()) ? HttpStatus.UNAUTHORIZED : HttpStatus.CONFLICT;
        return raspuns(status, e.getCodRegula(), e.getMessage(), null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accesInterzis(AccessDeniedException e) {
        return raspuns(HttpStatus.FORBIDDEN, null, "Nu aveti dreptul sa faceti aceasta operatie", null);
    }

    /** Validarea DTO-urilor de intrare (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> cerereInvalida(MethodArgumentNotValidException e) {
        Map<String, String> campuri = new TreeMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campuri.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return raspuns(HttpStatus.BAD_REQUEST, null, "Datele trimise nu sunt valide", campuri);
    }

    /** Validarea entitatilor, facuta de fabrici si servicii (RV01-RV23). */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> entitateInvalida(ConstraintViolationException e) {
        Map<String, String> campuri = new TreeMap<>();
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            campuri.putIfAbsent(v.getPropertyPath().toString(), v.getMessage());
        }
        return raspuns(HttpStatus.BAD_REQUEST, null, "Datele trimise nu sunt valide", campuri);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> jsonInvalid(HttpMessageNotReadableException e) {
        return raspuns(HttpStatus.BAD_REQUEST, null, "Corpul cererii lipseste sau nu este JSON valid", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> parametruInvalid(MethodArgumentTypeMismatchException e) {
        return raspuns(HttpStatus.BAD_REQUEST, null, "Parametrul " + e.getName() + " nu are un format valid", null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> parametruLipsa(MissingServletRequestParameterException e) {
        return raspuns(HttpStatus.BAD_REQUEST, null, "Lipseste parametrul " + e.getParameterName(), null);
    }

    /** Constrangerile bazei de date, de exemplu doua inregistrari simultane cu acelasi email. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> constrangereIncalcata(DataIntegrityViolationException e) {
        log.warn("Constrangere a bazei de date incalcata", e);
        return raspuns(HttpStatus.CONFLICT, null, "Operatia incalca o constrangere a bazei de date", null);
    }

    private static ResponseEntity<ErrorResponse> raspuns(HttpStatus status, String codRegula, String mesaj,
                                                         Map<String, String> campuri) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), codRegula, mesaj, campuri));
    }
}
