/* Software de Comunicaciones - Prácticas de la asignatura
 * DTE, ETSIST, UPM
 * Curso 2026/2027
 * Práctica 4
 * Archivo: DispatcherCalculadoraREST.java
 */

package servidor;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import modelo.IdentificadorCalculadora;

/**
 * Recurso raíz /calculadora.
 * <ul>
 * <li>Generación de recursos: POST /calculadora crea una calculadora nueva y
 * devuelve 201 (Created) con la cabecera Location.</li>
 * <li>Patrón dispatcher: el localizador de subrecursos /calculadora/{id}
 * encamina cada petición hacia el adaptador de esa calculadora.</li>
 * </ul>
 */
@Path("/calculadora")
public class DispatcherCalculadoraREST {

	// Estructura compartida por todas las peticiones (estática para que funcione
	// también si el entorno JAX-RS crea una instancia del recurso por petición).
	private static final Map<Integer, AdaptadorOperacionesCalculadoraREST> calculadoras = new ConcurrentHashMap<>();
	private static final AtomicInteger contador = new AtomicInteger();

	@Operation(summary = "Genera un nuevo recurso calculadora",
			description = "Genera una nueva calculadora con su propio último resultado y su propia memoria "
					+ "acumuladora. Devuelve la URI del recurso generado en la cabecera Location y una "
					+ "entidad codificada en XML/JSON con su identificador",
			responses = {
					@ApiResponse(responseCode = "201",
							description = "Calculadora generada correctamente",
							headers = @Header(name = "Location",
									description = "URI del recurso calculadora generado",
									schema = @Schema(type = "string", format = "uri")),
							content = @Content(schema = @Schema(implementation = IdentificadorCalculadora.class)))
			})
	@POST
	@Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON })
	public Response crearCalculadora(@Context UriInfo uriInfo) {
		final int id = contador.incrementAndGet();
		calculadoras.put(id, new AdaptadorOperacionesCalculadoraREST());
		final URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(id)).build();
		return Response.created(uri).entity(new IdentificadorCalculadora(id)).build();
	}

	/**
	 * Localizador de subrecursos (patrón dispatcher): @Path sin designador de
	 * verbo HTTP. JAX-RS resuelve el resto de la URI (/sumar, /memoria...) sobre
	 * el objeto devuelto.
	 */
	@Path("/{id}")
	public AdaptadorOperacionesCalculadoraREST localizarCalculadora(
			@Parameter(description = "Identificador de la calculadora", required = true)
			@PathParam("id") int id) {
		final AdaptadorOperacionesCalculadoraREST calculadora = calculadoras.get(id);
		if (calculadora == null) {
			throw new NotFoundException(Response.status(Response.Status.NOT_FOUND)
					.entity("No existe la calculadora " + id)
					.type(MediaType.TEXT_PLAIN)
					.build());
		}
		return calculadora;
	}
}
