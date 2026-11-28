package sv.ues.edu.ids.poo.cursos;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import sv.edu.ues.ids.poo.cursos.CursosApplication;
import sv.edu.ues.ids.poo.cursos.entidades.Curso;
import sv.edu.ues.ids.poo.cursos.entidades.Estudiante;
import sv.edu.ues.ids.poo.cursos.entidades.Instructor;
import sv.edu.ues.ids.poo.cursos.entidades.Inscripcion;
import sv.edu.ues.ids.poo.cursos.entidades.identificadores.IdInscripcion;
import sv.edu.ues.ids.poo.cursos.repositorios.ICursoRepositorio;
import sv.edu.ues.ids.poo.cursos.repositorios.IEstudianteRepositorio;
import sv.edu.ues.ids.poo.cursos.repositorios.IInstructorRepositorio;
import sv.edu.ues.ids.poo.cursos.repositorios.IInscripcionRepositorio;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = CursosApplication.class)
@Transactional
class CursosApplicationTests {

	@Autowired
	private ICursoRepositorio cursoRepositorio;

	@Autowired
	private IEstudianteRepositorio estudianteRepositorio;

	@Autowired
	private IInstructorRepositorio instructorRepositorio;

	@Autowired
	private IInscripcionRepositorio inscripcionRepositorio;

	private Instructor instructor;
	private Curso curso;
	private Estudiante estudiante;
	private static int testCounter = 0;

	@BeforeEach
	void setUp() {
		testCounter++;
		cursoRepositorio.deleteAll();
		estudianteRepositorio.deleteAll();
		instructorRepositorio.deleteAll();
		inscripcionRepositorio.deleteAll();

		// Create unique data for each test
		instructor = new Instructor();
		instructor.setDui("1234567" + testCounter + "-9");
		instructor.setNombre("Juan Instructor");
		instructor.setCorreo("instructor" + testCounter + "@test.com");
		instructor.setCodigo("INS00" + testCounter);
		instructor.setFechaContratacion(new Date());
		instructor = instructorRepositorio.save(instructor);

		curso = new Curso();
		curso.setNombre("Curso Test " + testCounter);
		curso.setDescripcion("Descripción del curso");
		curso.setInstructor(instructor);

		estudiante = new Estudiante();
		estudiante.setDui("8765432" + testCounter + "-0");
		estudiante.setNombre("Carlos Estudiante");
		estudiante.setCorreo("estudiante" + testCounter + "@test.com");
		estudiante.setCarnet("EST00" + testCounter);
		estudiante.setFechaRegistro(new Date());
	}

	// ============== PRUEBAS CURSOS ==============

	@Test
	void testContextLoads() {
		assertNotNull(cursoRepositorio);
		assertNotNull(estudianteRepositorio);
		assertNotNull(instructorRepositorio);
		assertNotNull(inscripcionRepositorio);
	}

	@Test
	void testCrearCurso() {
		Curso nuevoCurso = new Curso();
		nuevoCurso.setNombre("Curso de Testing");
		nuevoCurso.setDescripcion("Aprende a hacer pruebas");
		nuevoCurso.setInstructor(instructor);

		Curso cursoGuardado = cursoRepositorio.save(nuevoCurso);

		assertNotNull(cursoGuardado);
		assertNotNull(cursoGuardado.getCodigo());
		assertEquals("Curso de Testing", cursoGuardado.getNombre());
		assertEquals("Aprende a hacer pruebas", cursoGuardado.getDescripcion());
	}

	@Test
	void testObtenerTodosCursos() {
		cursoRepositorio.save(curso);

		var cursos = cursoRepositorio.findAll();

		assertNotNull(cursos);
		assertTrue(cursos.size() >= 1);
	}

	@Test
	void testObtenerCursoPorCodigo() {
		Curso cursoGuardado = cursoRepositorio.save(curso);

		Optional<Curso> cursoEncontrado = cursoRepositorio.findByCodigo(cursoGuardado.getCodigo());

		assertTrue(cursoEncontrado.isPresent());
		assertEquals(cursoGuardado.getCodigo(), cursoEncontrado.get().getCodigo());
		assertTrue(cursoEncontrado.get().getNombre().startsWith("Curso Test"));
	}

	@Test
	void testActualizarCurso() {
		Curso cursoGuardado = cursoRepositorio.save(curso);

		cursoGuardado.setNombre("Curso Actualizado");
		cursoGuardado.setDescripcion("Nueva descripción");
		Curso cursoModificado = cursoRepositorio.save(cursoGuardado);

		assertEquals("Curso Actualizado", cursoModificado.getNombre());
		assertEquals("Nueva descripción", cursoModificado.getDescripcion());
	}

	@Test
	void testEliminarCurso() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		String codigo = cursoGuardado.getCodigo();

		cursoRepositorio.deleteByCodigo(codigo);

		Optional<Curso> cursoEliminado = cursoRepositorio.findByCodigo(codigo);
		assertFalse(cursoEliminado.isPresent());
	}

	// ============== PRUEBAS ESTUDIANTES ==============

	@Test
	void testCrearEstudiante() {
		Estudiante nuevoEstudiante = new Estudiante();
		nuevoEstudiante.setDui("1111111" + testCounter + "-1");
		nuevoEstudiante.setNombre("Pedro Nuevo");
		nuevoEstudiante.setCorreo("pedro" + testCounter + "@test.com");
		nuevoEstudiante.setCarnet("EST10" + testCounter);
		nuevoEstudiante.setFechaRegistro(new Date());

		Estudiante estudianteGuardado = estudianteRepositorio.save(nuevoEstudiante);

		assertNotNull(estudianteGuardado);
		assertNotNull(estudianteGuardado.getId());
		assertEquals("EST10" + testCounter, estudianteGuardado.getCarnet());
		assertEquals("Pedro Nuevo", estudianteGuardado.getNombre());
	}

	@Test
	void testObtenerTodosEstudiantes() {
		estudianteRepositorio.save(estudiante);

		var estudiantes = estudianteRepositorio.findAll();

		assertNotNull(estudiantes);
		assertTrue(estudiantes.size() >= 1);
	}

	@Test
	void testObtenerEstudiantePorCarnet() {
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);

		Optional<Estudiante> estudianteEncontrado = estudianteRepositorio.findByCarnet(estudianteGuardado.getCarnet());

		assertTrue(estudianteEncontrado.isPresent());
		assertEquals(estudianteGuardado.getCarnet(), estudianteEncontrado.get().getCarnet());
		assertEquals("Carlos Estudiante", estudianteEncontrado.get().getNombre());
	}

	@Test
	void testActualizarEstudiante() {
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);

		estudianteGuardado.setNombre("Carlos Actualizado");
		estudianteGuardado.setCorreo("carlos.nuevo" + testCounter + "@test.com");
		Estudiante estudianteModificado = estudianteRepositorio.save(estudianteGuardado);

		assertEquals("Carlos Actualizado", estudianteModificado.getNombre());
		assertTrue(estudianteModificado.getCorreo().startsWith("carlos.nuevo"));
	}

	@Test
	void testEliminarEstudiante() {
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);
		Long id = estudianteGuardado.getId();

		estudianteRepositorio.deleteById(id);

		Optional<Estudiante> estudianteEliminado = estudianteRepositorio.findById(id);
		assertFalse(estudianteEliminado.isPresent());
	}

	// ============== PRUEBAS INSTRUCTORES ==============

	@Test
	void testCrearInstructor() {
		Instructor nuevoInstructor = new Instructor();
		nuevoInstructor.setDui("2222222" + testCounter + "-2");
		nuevoInstructor.setNombre("Maria Instructora");
		nuevoInstructor.setCorreo("maria" + testCounter + "@test.com");
		nuevoInstructor.setCodigo("INS20" + testCounter);
		nuevoInstructor.setFechaContratacion(new Date());

		Instructor instructorGuardado = instructorRepositorio.save(nuevoInstructor);

		assertNotNull(instructorGuardado);
		assertNotNull(instructorGuardado.getId());
		assertEquals("INS20" + testCounter, instructorGuardado.getCodigo());
		assertEquals("Maria Instructora", instructorGuardado.getNombre());
	}

	@Test
	void testObtenerTodosInstructores() {
		var instructores = instructorRepositorio.findAll();

		assertNotNull(instructores);
		assertTrue(instructores.size() >= 1);
	}

	@Test
	void testObtenerInstructorPorCodigo() {
		Optional<Instructor> instructorEncontrado = instructorRepositorio.findByCodigo(instructor.getCodigo());

		assertTrue(instructorEncontrado.isPresent());
		assertEquals(instructor.getCodigo(), instructorEncontrado.get().getCodigo());
		assertEquals("Juan Instructor", instructorEncontrado.get().getNombre());
	}

	@Test
	void testActualizarInstructor() {
		instructor.setNombre("Juan Actualizado");
		instructor.setCorreo("juan.nuevo" + testCounter + "@test.com");
		Instructor instructorModificado = instructorRepositorio.save(instructor);

		assertEquals("Juan Actualizado", instructorModificado.getNombre());
		assertTrue(instructorModificado.getCorreo().startsWith("juan.nuevo"));
	}

	@Test
	void testEliminarInstructor() {
		Instructor instructorAEliminar = new Instructor();
		instructorAEliminar.setDui("3333333" + testCounter + "-3");
		instructorAEliminar.setNombre("Eliminar Instructor");
		instructorAEliminar.setCorreo("eliminar" + testCounter + "@test.com");
		instructorAEliminar.setCodigo("INS30" + testCounter);
		instructorAEliminar.setFechaContratacion(new Date());
		Instructor guardado = instructorRepositorio.save(instructorAEliminar);
		Long id = guardado.getId();

		instructorRepositorio.deleteById(id);

		Optional<Instructor> instructorEliminado = instructorRepositorio.findById(id);
		assertFalse(instructorEliminado.isPresent());
	}

	// ============== PRUEBAS INSCRIPCIONES ==============

	@Test
	void testCrearInscripcion() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);

		Inscripcion nuevaInscripcion = new Inscripcion();
		nuevaInscripcion.setId(new IdInscripcion(cursoGuardado.getCodigo(), estudianteGuardado.getId()));
		nuevaInscripcion.setCurso(cursoGuardado);
		nuevaInscripcion.setEstudiante(estudianteGuardado);
		nuevaInscripcion.setFechaHora(new java.sql.Date(new Date().getTime()));
		nuevaInscripcion.setPromedio(0.0);

		Inscripcion inscripcionGuardada = inscripcionRepositorio.save(nuevaInscripcion);

		assertNotNull(inscripcionGuardada);
		assertNotNull(inscripcionGuardada.getId());
		assertEquals(0.0, inscripcionGuardada.getPromedio());
	}

	@Test
	void testObtenerTodasInscripciones() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);
		Inscripcion inscripcion = new Inscripcion();
		inscripcion.setId(new IdInscripcion(cursoGuardado.getCodigo(), estudianteGuardado.getId()));
		inscripcion.setCurso(cursoGuardado);
		inscripcion.setEstudiante(estudianteGuardado);
		inscripcion.setFechaHora(new java.sql.Date(new Date().getTime()));
		inscripcionRepositorio.save(inscripcion);

		var inscripciones = inscripcionRepositorio.findAll();

		assertNotNull(inscripciones);
		assertTrue(inscripciones.size() >= 1);
	}

	@Test
	void testObtenerInscripcionPorId() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);
		Inscripcion inscripcion = new Inscripcion();
		inscripcion.setId(new IdInscripcion(cursoGuardado.getCodigo(), estudianteGuardado.getId()));
		inscripcion.setCurso(cursoGuardado);
		inscripcion.setEstudiante(estudianteGuardado);
		inscripcion.setFechaHora(new java.sql.Date(new Date().getTime()));
		Inscripcion inscripcionGuardada = inscripcionRepositorio.save(inscripcion);

		Optional<Inscripcion> inscripcionEncontrada = inscripcionRepositorio.findById(inscripcionGuardada.getId());

		assertTrue(inscripcionEncontrada.isPresent());
		assertNotNull(inscripcionEncontrada.get().getId());
	}

	@Test
	void testActualizarInscripcion() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);
		Inscripcion inscripcion = new Inscripcion();
		inscripcion.setId(new IdInscripcion(cursoGuardado.getCodigo(), estudianteGuardado.getId()));
		inscripcion.setCurso(cursoGuardado);
		inscripcion.setEstudiante(estudianteGuardado);
		inscripcion.setFechaHora(new java.sql.Date(new Date().getTime()));
		inscripcion.setPromedio(8.5);
		Inscripcion inscripcionGuardada = inscripcionRepositorio.save(inscripcion);

		inscripcionGuardada.setPromedio(9.5);
		Inscripcion inscripcionModificada = inscripcionRepositorio.save(inscripcionGuardada);

		assertEquals(9.5, inscripcionModificada.getPromedio());
	}

	@Test
	void testEliminarInscripcion() {
		Curso cursoGuardado = cursoRepositorio.save(curso);
		Estudiante estudianteGuardado = estudianteRepositorio.save(estudiante);
		Inscripcion inscripcion = new Inscripcion();
		IdInscripcion id = new IdInscripcion(cursoGuardado.getCodigo(), estudianteGuardado.getId());
		inscripcion.setId(id);
		inscripcion.setCurso(cursoGuardado);
		inscripcion.setEstudiante(estudianteGuardado);
		inscripcion.setFechaHora(new java.sql.Date(new Date().getTime()));
		inscripcionRepositorio.save(inscripcion);

		inscripcionRepositorio.deleteById(id);

		Optional<Inscripcion> inscripcionEliminada = inscripcionRepositorio.findById(id);
		assertFalse(inscripcionEliminada.isPresent());
	}
}
