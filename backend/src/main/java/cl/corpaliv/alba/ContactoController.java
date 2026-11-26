package cl.corpaliv.alba;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/contactos")
public class ContactoController {
    private final ConcurrentHashMap<String, Contacto> contactos = new ConcurrentHashMap<>();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contacto crear(@Valid @RequestBody Contacto contacto) {
        String id = contacto.id() == null || contacto.id().isBlank() ? java.util.UUID.randomUUID().toString() : contacto.id();
        Contacto guardado = new Contacto(id, contacto.nombre(), contacto.correo(), contacto.telefono());
        contactos.put(id, guardado);
        return guardado;
    }

    @GetMapping
    public List<Contacto> listar() { return contactos.values().stream().toList(); }

    @GetMapping("/{id}")
    public Contacto obtener(@PathVariable String id) {
        Contacto contacto = contactos.get(id);
        if (contacto == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Contacto no encontrado");
        return contacto;
    }
}
