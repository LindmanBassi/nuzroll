package dev.lindmanbassi.nuzroll.exception;

import dev.lindmanbassi.nuzroll.dto.CampoInvalidoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;

public class ParametroInvalidoException extends NuzrollException {

    private final String campo;

    public ParametroInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    @Override
    public ProblemDetail toProblemDetail() {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

        pd.setTitle("Parâmetros inválidos");
        pd.setDetail("Existem filtros inválidos na requisição");
        pd.setProperty("campos-invalidos", List.of(new CampoInvalidoResponse(campo, getMessage())));
        return pd;
    }
}
