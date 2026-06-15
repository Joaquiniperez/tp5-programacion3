package com.inventory.smart.exception;

/**
 * ExcepciÃ³n para solicitudes con parÃ¡metros invÃ¡lidos.
 *
 * @author Valentina Perez
 * @since 1.0
 */
public class InvalidRequestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Construye la excepciÃ³n con un mensaje apto para el cliente.
     *
     * @param message detalle de la solicitud invÃ¡lida
     */
    public InvalidRequestException(String message) {
        super(message);
    }
}
