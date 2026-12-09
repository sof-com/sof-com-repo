/* Software de Comunicaciones - Prácticas de la asignatura
 * DTE, ETSIST, UPM
 * Curso 2026/2027
 * Práctica 4
 * Archivo: IdentificadorCalculadora.java
 */

package modelo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "identificadorCalculadora")
@Schema(name = "IdentificadorCalculadora", description = "Identificador de un recurso calculadora generado")
public class IdentificadorCalculadora {

	private int identificador;

	public IdentificadorCalculadora() {
	}

	public IdentificadorCalculadora(int identificador) {
		this.identificador = identificador;
	}

	@XmlElement
	@Schema(description = "Identificador {id} de la calculadora", example = "1")
	public int getIdentificador() {
		return identificador;
	}

	public void setIdentificador(int identificador) {
		this.identificador = identificador;
	}
}
