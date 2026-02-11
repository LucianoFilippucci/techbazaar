# Analisi tecnica del progetto TechBazaar

## Panoramica generale
TechBazaar è un backend **Spring Boot 3.5** orientato a un e-commerce con funzionalità avanzate (wishlist, coupon, aste, ordini, notifiche real-time e ricerca full-text).  
Lo stack dati è eterogeneo:

- **PostgreSQL** per dati relazionali (utenti, prodotti, ordini, indirizzi, ruoli).
- **MongoDB** per componenti di messaggistica/notifiche.
- **Elasticsearch** per la ricerca prodotti.

L’applicazione usa **JWT** per autenticazione stateless e include configurazione WebSocket + sicurezza a livello metodo.

## Architettura applicativa
La codebase segue una struttura a layer classica:

- `controllers/` (10 classi): espone API REST per auth, utenti, prodotti, carrello, coupon, aste, ordini, recensioni e notifiche.
- `services/` (11 classi): contiene la logica business.
- `repositories/` (19 classi): accesso ai datastore (JPA, Mongo, Elasticsearch).
- `entities/` (20 classi): modello dati.

Questa separazione rende il progetto leggibile e favorisce manutenzione/evoluzione modulare.

## Sicurezza e accesso
La configurazione sicurezza mostra un’impostazione coerente con API moderne:

- CSRF disabilitato (scenario API stateless).
- Session policy `STATELESS`.
- filtro JWT custom prima di `UsernamePasswordAuthenticationFilter`.
- endpoint pubblici limitati (auth, categorie, dettaglio/search prodotti, alcune route recensioni, websocket).

Osservazione: l’uso combinato di endpoint pubblici e protezione globale `anyRequest().authenticated()` è corretto e facile da estendere.

## API e dominio funzionale
Le API risultano abbastanza complete per un marketplace:

- **Auth/Utenti**: login, signup, refresh token, upgrade a store, gestione indirizzi, cambio email.
- **Catalogo**: categorie, CRUD prodotto, ricerca.
- **Commerce core**: carrello, coupon, ordini utente/store.
- **Community**: recensioni e like.
- **Engagement**: wishlist e aste.
- **Realtime**: notifiche/room con websocket.

Il dominio è ampio e ben coperto da controller dedicati.

## Configurazione e deployment
`application.yaml` usa variabili d’ambiente per credenziali/host/secret, buona pratica per ambienti CI/CD e containerizzati.  
Sono presenti secret JWT multipli (access, refresh, reset password) e config dedicate per Mailtrap ed Elasticsearch.

## Stato test
Attualmente è presente un test minimale di bootstrap (`contextLoads`) senza test funzionali/unitari specifici su service/controller.

### Impatto
- buona verifica di startup,
- copertura logica business quasi assente,
- maggiore rischio regressioni nelle aree più complesse (ordini, coupon, sicurezza, aste).

## Punti di forza
1. **Layering chiaro** controller-service-repository.
2. **Dominio ricco** (e-commerce + social + realtime).
3. **Sicurezza moderna** basata su JWT stateless.
4. **Uso multi-datastore** coerente con i casi d’uso (relazionale + documentale + search).

## Aree di miglioramento prioritario
1. **Test strategy**
   - aggiungere test unitari sui service con mock repository;
   - aggiungere test MVC per validare status code e payload endpoint critici;
   - aggiungere almeno smoke test su flussi auth/cart/order.

2. **Standardizzazione error handling**
   - centralizzare eccezioni in `@ControllerAdvice` con payload errore uniforme;
   - evitare risposte vuote quando possibile, favorendo error code semanticamente chiari.

3. **Validazione input**
   - introdurre bean validation (`@Valid`, constraint DTO) per request body/path params;
   - ridurre logica di validazione ad-hoc nei controller.

4. **Osservabilità**
   - introdurre logging strutturato nei service critici;
   - valutare metriche applicative (Micrometer/Actuator) su ordini, latenza, error rate.

5. **Qualità naming/coerenza**
   - correggere incongruenze nominali minori (es. typo in alcune eccezioni) per migliorare leggibilità API interne.

## Valutazione complessiva
Il progetto mostra una base architetturale solida e una copertura funzionale ampia per un marketplace tech.  
La priorità principale per aumentare affidabilità e scalabilità del team è una **fase di hardening** focalizzata su test automatici, gestione errori e osservabilità.

## Come implementare la standardizzazione error handling con `@RestControllerAdvice`
Di seguito una traccia operativa applicabile subito al progetto.

### 1) Definire un payload errore unico
Creare un DTO comune per tutte le risposte di errore API.

```java
package it.lucianofilippucci.techbazaar.helpers.DTO;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String errorCode,
        String message,
        String path
) {}
```

### 2) Centralizzare la mappatura eccezioni in un unico handler globale
Creare una classe in `configuration` (o `helpers`) con `@RestControllerAdvice`.

```java
package it.lucianofilippucci.techbazaar.configuration;

import it.lucianofilippucci.techbazaar.helpers.DTO.ApiErrorResponse;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductNotFound(ProductNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "PRODUCT_NOT_FOUND",
                ex.getMessage(),
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(UnauthorizedAccess.class)
    public ResponseEntity<ApiErrorResponse> handleUnauthorized(UnauthorizedAccess ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                "UNAUTHORIZED_ACCESS",
                ex.getMessage(),
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("Validation error");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                message,
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_ERROR",
                "Unexpected server error",
                request.getRequestURI()
        ));
    }
}
```

### 3) Snellire i controller
Nei controller conviene evitare `try/catch` ripetuti sulle eccezioni business già mappate nel `GlobalExceptionHandler`.  
I controller possono delegare ai service e lasciare che sia l’advice a convertire le eccezioni in risposte HTTP consistenti.

### 4) Convenzione consigliata per `errorCode`
Usare codici stabili e machine-readable, es.:

- `PRODUCT_NOT_FOUND`
- `USER_NOT_FOUND`
- `VALIDATION_ERROR`
- `COUPON_NOT_VALID`
- `INTERNAL_ERROR`

### 5) Piano di adozione incrementale
1. Mappare prima le 3-5 eccezioni più frequenti (`NotFound`, `Unauthorized`, `Validation`).
2. Aggiornare progressivamente i controller rimuovendo `try/catch` duplicati.
3. Aggiungere test MVC che verifichino schema e status delle risposte errore.
