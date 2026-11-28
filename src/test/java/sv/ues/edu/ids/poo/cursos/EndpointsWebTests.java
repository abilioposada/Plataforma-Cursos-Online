package sv.ues.edu.ids.poo.cursos;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import sv.edu.ues.ids.poo.cursos.CursosApplication;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = CursosApplication.class,
		properties = "spring.datasource.url=jdbc:h2:mem:webtests")
@AutoConfigureMockMvc
@Transactional
class EndpointsWebTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private EntityManager entityManager;

	@Test
	void crearInstructor() throws Exception {
		JsonNode instructor = guardarInstructor();

		obtener("/instructores/INS-WEB")
				.andExpect(jsonPath("$.id").value(instructor.get("id").longValue()))
				.andExpect(jsonPath("$.correo").value("instructor@example.test"));
	}

	@Test
	void listarInstructores() throws Exception {
		guardarInstructor();

		obtener("/instructores")
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].codigo").value("INS-WEB"))
				.andExpect(jsonPath("$[0].nombre").value("Instructor Web"));
	}

	@Test
	void obtenerInstructorPorCodigo() throws Exception {
		JsonNode instructor = guardarInstructor();

		obtener("/instructores/INS-WEB")
				.andExpect(jsonPath("$.id").value(instructor.get("id").longValue()))
				.andExpect(jsonPath("$.codigo").value("INS-WEB"))
				.andExpect(jsonPath("$.nombre").value("Instructor Web"));
	}

	@Test
	void actualizarInstructorPorCodigo() throws Exception {
		JsonNode instructor = guardarInstructor();

		actualizar("/instructores/INS-WEB", """
				{
				  "id": -1,
				  "codigo": "INS-WEB",
				  "dui": "12345678-9",
				  "nombre": "Instructor Actualizado",
				  "correo": "actualizado@example.test",
				  "fechaContratacion": "2026-01-01"
				}
				""")
				.andExpect(jsonPath("$.id").value(instructor.get("id").longValue()))
				.andExpect(jsonPath("$.nombre").value("Instructor Actualizado"));

		obtener("/instructores/INS-WEB")
				.andExpect(jsonPath("$.nombre").value("Instructor Actualizado"))
				.andExpect(jsonPath("$.correo").value("actualizado@example.test"));
		obtener("/instructores").andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void eliminarInstructorPorCodigo() throws Exception {
		guardarInstructor();

		eliminar("/instructores/INS-WEB");

		obtener("/instructores").andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void crearEstudiante() throws Exception {
		JsonNode estudiante = guardarEstudiante();

		obtener("/estudiantes/EST-WEB")
				.andExpect(jsonPath("$.id").value(estudiante.get("id").longValue()))
				.andExpect(jsonPath("$.correo").value("estudiante@example.test"));
	}

	@Test
	void listarEstudiantes() throws Exception {
		guardarEstudiante();

		obtener("/estudiantes")
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].carnet").value("EST-WEB"))
				.andExpect(jsonPath("$[0].nombre").value("Estudiante Web"));
	}

	@Test
	void obtenerEstudiantePorCarnet() throws Exception {
		JsonNode estudiante = guardarEstudiante();

		obtener("/estudiantes/EST-WEB")
				.andExpect(jsonPath("$.id").value(estudiante.get("id").longValue()))
				.andExpect(jsonPath("$.carnet").value("EST-WEB"))
				.andExpect(jsonPath("$.nombre").value("Estudiante Web"));
	}

	@Test
	void actualizarEstudiantePorCarnet() throws Exception {
		JsonNode estudiante = guardarEstudiante();

		actualizar("/estudiantes/EST-WEB", """
				{
				  "id": -1,
				  "carnet": "EST-WEB",
				  "dui": "87654321-0",
				  "nombre": "Estudiante Actualizado",
				  "correo": "actualizado@example.test",
				  "fechaRegistro": "2026-01-01"
				}
				""")
				.andExpect(jsonPath("$.id").value(estudiante.get("id").longValue()))
				.andExpect(jsonPath("$.nombre").value("Estudiante Actualizado"));

		obtener("/estudiantes/EST-WEB")
				.andExpect(jsonPath("$.nombre").value("Estudiante Actualizado"))
				.andExpect(jsonPath("$.correo").value("actualizado@example.test"));
		obtener("/estudiantes").andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void eliminarEstudiantePorCarnet() throws Exception {
		guardarEstudiante();

		eliminar("/estudiantes/EST-WEB");

		obtener("/estudiantes").andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void crearCurso() throws Exception {
		JsonNode curso = guardarCurso();

		obtener("/cursos/" + curso.get("codigo").asString())
				.andExpect(jsonPath("$.nombre").value("Curso Web"))
				.andExpect(jsonPath("$.instructor.codigo").value("INS-WEB"));
	}

	@Test
	void listarCursos() throws Exception {
		JsonNode curso = guardarCurso();

		obtener("/cursos")
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].codigo").value(curso.get("codigo").asString()))
				.andExpect(jsonPath("$[0].nombre").value("Curso Web"));
	}

	@Test
	void obtenerCursoPorCodigo() throws Exception {
		JsonNode curso = guardarCurso();

		obtener("/cursos/" + curso.get("codigo").asString())
				.andExpect(jsonPath("$.codigo").value(curso.get("codigo").asString()))
				.andExpect(jsonPath("$.descripcion").value("Curso de integracion web"))
				.andExpect(jsonPath("$.instructor.id").value(curso.get("instructor").get("id").longValue()));
	}

	@Test
	void actualizarCursoPorCodigo() throws Exception {
		JsonNode curso = guardarCurso();
		String codigo = curso.get("codigo").asString();

		actualizar("/cursos/" + codigo, """
				{
				  "codigo": "ignorado",
				  "nombre": "Curso Actualizado",
				  "descripcion": "Descripcion actualizada",
				  "instructor": {"id": %d}
				}
				""".formatted(curso.get("instructor").get("id").longValue()))
				.andExpect(jsonPath("$.codigo").value(codigo))
				.andExpect(jsonPath("$.nombre").value("Curso Actualizado"));

		obtener("/cursos/" + codigo)
				.andExpect(jsonPath("$.nombre").value("Curso Actualizado"))
				.andExpect(jsonPath("$.descripcion").value("Descripcion actualizada"));
		obtener("/cursos").andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void eliminarCursoPorCodigo() throws Exception {
		JsonNode curso = guardarCurso();

		eliminar("/cursos/" + curso.get("codigo").asString());

		obtener("/cursos").andExpect(jsonPath("$", hasSize(0)));
		obtener("/instructores").andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void crearInscripcion() throws Exception {
		JsonNode inscripcion = guardarInscripcion();

		obtener(rutaInscripcion(inscripcion))
				.andExpect(jsonPath("$.id.codigoCurso").value(inscripcion.get("id").get("codigoCurso").asString()))
				.andExpect(jsonPath("$.id.idEstudiante").value(inscripcion.get("id").get("idEstudiante").longValue()))
				.andExpect(jsonPath("$.promedio").value(8.5));
	}

	@Test
	void listarInscripciones() throws Exception {
		JsonNode inscripcion = guardarInscripcion();

		obtener("/inscripciones")
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id.codigoCurso").value(inscripcion.get("id").get("codigoCurso").asString()))
				.andExpect(jsonPath("$[0].id.idEstudiante").value(inscripcion.get("id").get("idEstudiante").longValue()));
	}

	@Test
	void obtenerInscripcionPorIdCompuesto() throws Exception {
		JsonNode inscripcion = guardarInscripcion();

		obtener(rutaInscripcion(inscripcion))
				.andExpect(jsonPath("$.curso.nombre").value("Curso Web"))
				.andExpect(jsonPath("$.estudiante.carnet").value("EST-WEB"))
				.andExpect(jsonPath("$.fechaHora").value(inscripcion.get("fechaHora").asString()))
				.andExpect(jsonPath("$.promedio").value(8.5));
	}

	@Test
	void actualizarInscripcionPorIdCompuesto() throws Exception {
		JsonNode inscripcion = guardarInscripcion();
		String codigo = inscripcion.get("id").get("codigoCurso").asString();
		long idEstudiante = inscripcion.get("id").get("idEstudiante").longValue();
		String fechaJson = objectMapper.writeValueAsString(java.sql.Date.valueOf("2026-02-01"));

		actualizar(rutaInscripcion(inscripcion), """
				{
				  "id": {"codigoCurso": "ignorado", "idEstudiante": -1},
				  "curso": {"codigo": "%s"},
				  "estudiante": {"id": %d},
				  "fechaHora": %s,
				  "promedio": 9.5
				}
				""".formatted(codigo, idEstudiante, fechaJson))
				.andExpect(jsonPath("$.id.codigoCurso").value(codigo))
				.andExpect(jsonPath("$.id.idEstudiante").value(idEstudiante))
				.andExpect(jsonPath("$.promedio").value(9.5));

		obtener(rutaInscripcion(inscripcion))
				.andExpect(jsonPath("$.fechaHora").value(objectMapper.readTree(fechaJson).asString()))
				.andExpect(jsonPath("$.promedio").value(9.5));
		obtener("/inscripciones").andExpect(jsonPath("$", hasSize(1)));
	}

	@Test
	void eliminarInscripcionPorIdCompuesto() throws Exception {
		JsonNode inscripcion = guardarInscripcion();

		eliminar(rutaInscripcion(inscripcion));

		obtener("/inscripciones").andExpect(jsonPath("$", hasSize(0)));
		obtener("/cursos").andExpect(jsonPath("$", hasSize(1)));
		obtener("/estudiantes").andExpect(jsonPath("$", hasSize(1)));
	}

	@ParameterizedTest
	@ValueSource(strings = {"/instructores", "/estudiantes", "/cursos", "/inscripciones"})
	void rechazarJsonMalformado(String ruta) throws Exception {
		mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.estado").value(400))
				.andExpect(jsonPath("$.ruta").value(ruta))
				.andExpect(jsonPath("$.mensaje").value("El cuerpo de la petición está mal formado."));
	}

	@Test
	void rechazarIdEstudianteNoNumericoEnInscripcion() throws Exception {
		mockMvc.perform(get("/inscripciones/curso-web/no-numerico"))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.estado").value(400))
				.andExpect(jsonPath("$.ruta").value("/inscripciones/curso-web/no-numerico"));
	}

	private JsonNode guardarInstructor() throws Exception {
		return respuestaJson(enviar(post("/instructores"), """
				{
				  "codigo": "INS-WEB",
				  "dui": "12345678-9",
				  "nombre": "Instructor Web",
				  "correo": "instructor@example.test",
				  "fechaContratacion": "2026-01-01"
				}
				""")
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.codigo").value("INS-WEB"))
				.andExpect(jsonPath("$.nombre").value("Instructor Web")));
	}

	private JsonNode guardarEstudiante() throws Exception {
		return respuestaJson(enviar(post("/estudiantes"), """
				{
				  "carnet": "EST-WEB",
				  "dui": "87654321-0",
				  "nombre": "Estudiante Web",
				  "correo": "estudiante@example.test",
				  "fechaRegistro": "2026-01-01"
				}
				""")
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.carnet").value("EST-WEB"))
				.andExpect(jsonPath("$.nombre").value("Estudiante Web")));
	}

	private JsonNode guardarCurso() throws Exception {
		JsonNode instructor = guardarInstructor();
		return respuestaJson(enviar(post("/cursos"), """
				{
				  "nombre": "Curso Web",
				  "descripcion": "Curso de integracion web",
				  "instructor": {"id": %d}
				}
				""".formatted(instructor.get("id").longValue()))
				.andExpect(jsonPath("$.codigo").isNotEmpty())
				.andExpect(jsonPath("$.nombre").value("Curso Web"))
				.andExpect(jsonPath("$.instructor.id").value(instructor.get("id").longValue())));
	}

	private JsonNode guardarInscripcion() throws Exception {
		JsonNode curso = guardarCurso();
		JsonNode estudiante = guardarEstudiante();
		String codigo = curso.get("codigo").asString();
		long idEstudiante = estudiante.get("id").longValue();
		// Serializa SQL DATE con la zona local para evitar truncar al dia anterior.
		String fechaJson = objectMapper.writeValueAsString(java.sql.Date.valueOf("2026-01-15"));
		return respuestaJson(enviar(post("/inscripciones"), """
				{
				  "id": {"codigoCurso": "%s", "idEstudiante": %d},
				  "curso": {"codigo": "%s"},
				  "estudiante": {"id": %d},
				  "fechaHora": %s,
				  "promedio": 8.5
				}
				""".formatted(codigo, idEstudiante, codigo, idEstudiante, fechaJson))
				.andExpect(jsonPath("$.id.codigoCurso").value(codigo))
				.andExpect(jsonPath("$.id.idEstudiante").value(idEstudiante))
				.andExpect(jsonPath("$.promedio").value(8.5)));
	}

	private String rutaInscripcion(JsonNode inscripcion) {
		JsonNode id = inscripcion.get("id");
		return "/inscripciones/" + id.get("codigoCurso").asString() + "/" + id.get("idEstudiante").longValue();
	}

	private ResultActions obtener(String ruta) throws Exception {
		// Fuerza la lectura desde la base de datos, no desde la cache de entidades.
		entityManager.flush();
		entityManager.clear();
		return mockMvc.perform(get(ruta))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
	}

	private ResultActions actualizar(String ruta, String json) throws Exception {
		return enviar(put(ruta), json);
	}

	private ResultActions enviar(MockHttpServletRequestBuilder peticion, String json) throws Exception {
		return mockMvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
	}

	private void eliminar(String ruta) throws Exception {
		mockMvc.perform(delete(ruta))
				.andExpect(status().isOk())
				.andExpect(content().string(""));
	}

	private JsonNode respuestaJson(ResultActions respuesta) throws Exception {
		return objectMapper.readTree(respuesta.andReturn().getResponse().getContentAsString());
	}
}
