/* Software de Comunicaciones - Prácticas de la asignatura
 * DTE, ETSIST, UPM
 * Curso 2026/2027
 * Práctica 3
 * Archivo: ServidorCalculadora.java
 */

package servidor;

import jakarta.xml.ws.Endpoint;

public class ServidorCalculadora {

	public static void main(String[] args) {

		final String urlServicio = "http://localhost:8080/ServicioOperacionesCalculadora";

		try {
			Endpoint.publish(urlServicio, new ServicioOperacionesCalculadora());
			System.out.println("El Servicio " + ServicioOperacionesCalculadora.class.getName() +
					" se ha publicado en " + urlServicio);
			System.out.println("El documento WSDL se ha publicado en: " + urlServicio + "?wsdl");
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
}