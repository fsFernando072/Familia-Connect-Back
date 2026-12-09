package school.sptech.FamiliaConnect.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class TokenRedefinicaoInvalidoException extends RuntimeException {

    public TokenRedefinicaoInvalidoException(String message) {
        super(message);
    }
}
