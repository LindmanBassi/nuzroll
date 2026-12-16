package dev.lindmanbassi.nuzroll.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public abstract class NuzrollException extends RuntimeException {

    protected NuzrollException(String mensagem) {
        super(mensagem);
    }

    public ProblemDetail toProblemDetail() {
        var pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);

        pd.setTitle("Erro interno do Nuzroll");
        pd.setDetail("Tente novamente em instantes");
        return pd;
    }
}
