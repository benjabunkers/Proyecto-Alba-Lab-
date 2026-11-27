package cl.corpaliv.alba;

import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ContactoControllerTest {

    @Autowired
    private ContactoController controller;

    @Autowired
    private ContactoRepository repository;

    @BeforeEach
    void limpiar() {
        repository.deleteAll();
    }

    @Test
    void creaYListaContacto() {
        Contacto saved = controller.crear(new Contacto("test-1", "Ana Pérez", "ana@example.cl", "+56912345678"));
        assertEquals("test-1", saved.getId());
        assertEquals("ana@example.cl", controller.listar().get(0).getCorreo());
        assertEquals(saved, controller.obtener("test-1"));
    }

    @Test
    void detectaCorreoInvalidoConBeanValidation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(new Contacto(null, "Ana Pérez", "incorrecto", "+56912345678"));
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("correo")));
        }
    }
}