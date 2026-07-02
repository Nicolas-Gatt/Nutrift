package br.com.nutrifit.exception;

public class EntidadeNaoEncontradaException extends RegraNegocioException {
    public EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
