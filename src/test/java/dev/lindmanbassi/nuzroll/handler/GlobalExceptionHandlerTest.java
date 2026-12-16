package dev.lindmanbassi.nuzroll.handler;

import dev.lindmanbassi.nuzroll.exception.ParametroInvalidoException;
import dev.lindmanbassi.nuzroll.exception.RecursoNaoEncontradoException;
import dev.lindmanbassi.nuzroll.exception.RegraNegocioException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControllerDeTeste())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Nested
    class handleNuzrollException {

        @Test
        @DisplayName("Deve retornar 404 com ProblemDetail quando o recurso não existir")
        void deveRetornar404QuandoRecursoNaoEncontrado() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/teste/nao-encontrado"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                    .andExpect(jsonPath("$.detail").value("Área não encontrada"));
        }

        @Test
        @DisplayName("Deve retornar 422 com ProblemDetail quando houver violação de regra de negócio")
        void deveRetornar422QuandoRegraNegocio() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/teste/regra"))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.title").value("Regra de negócio violada"))
                    .andExpect(jsonPath("$.detail").value("Mensagem da regra"));
        }

        @Test
        @DisplayName("Deve retornar 400 com o campo inválido quando o filtro não valer para o jogo")
        void deveRetornar400QuandoParametroInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/teste/parametro"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Parâmetros inválidos"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("versao"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("Versão inválida para este jogo. Use scarlet ou violet"));
        }
    }

    @Nested
    class handleBindException {

        @Test
        @DisplayName("Deve retornar 400 com os campos inválidos quando a validação falhar")
        void deveRetornar400ComCamposInvalidos() throws Exception {

            //Act & Assert
            mockMvc.perform(post("/teste/validacao")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"nome\": \"\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Parâmetros inválidos"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].campo").value("nome"))
                    .andExpect(jsonPath("$['campos-invalidos'][0].mensagem").value("O nome é obrigatório"));
        }
    }

    @Nested
    class handleMethodArgumentTypeMismatchException {

        @Test
        @DisplayName("Deve retornar 400 indicando o parâmetro com tipo inválido")
        void deveRetornar400QuandoTipoInvalido() throws Exception {

            //Act & Assert
            mockMvc.perform(get("/teste/numero").param("valor", "abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value("Valor inválido para o parâmetro 'valor'"));
        }
    }

    @Nested
    class handleHttpMessageNotReadableException {

        @Test
        @DisplayName("Deve retornar 400 quando o corpo estiver malformado")
        void deveRetornar400QuandoCorpoMalformado() throws Exception {

            //Act & Assert
            mockMvc.perform(post("/teste/validacao")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{nome"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Requisição inválida"));
        }
    }

    record RequestDeTeste(@NotBlank(message = "O nome é obrigatório") String nome) {
    }

    @RestController
    static class ControllerDeTeste {

        @GetMapping("/teste/nao-encontrado")
        void naoEncontrado() {
            throw new RecursoNaoEncontradoException("Área não encontrada");
        }

        @GetMapping("/teste/regra")
        void regra() {
            throw new RegraNegocioException("Mensagem da regra");
        }

        @GetMapping("/teste/parametro")
        void parametro() {
            throw new ParametroInvalidoException("versao", "Versão inválida para este jogo. Use scarlet ou violet");
        }

        @GetMapping("/teste/numero")
        void numero(@RequestParam int valor) {
        }

        @PostMapping("/teste/validacao")
        void validacao(@RequestBody @Valid RequestDeTeste request) {
        }
    }
}
