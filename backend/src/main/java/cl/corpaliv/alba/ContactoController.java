package cl.corpaliv.alba;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contactos")
public class ContactoController {

    private final ContactoRepository repository;

    public ContactoController(ContactoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contacto crear(@Valid @RequestBody Contacto contacto) {
        String id = (contacto.getId() == null || contacto.getId().isBlank())
                ? UUID.randomUUID().toString()
                : contacto.getId();
        Contacto guardado = new Contacto(id, contacto.getNombre(), contacto.getCorreo(), contacto.getTelefono());
        return repository.save(guardado);
    }

    @GetMapping
    public List<Contacto> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Contacto obtener(@PathVariable String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contacto no encontrado"));
    }
}