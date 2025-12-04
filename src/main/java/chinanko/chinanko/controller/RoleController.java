package chinanko.chinanko.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import chinanko.chinanko.dto.RoleRequest;
import chinanko.chinanko.dto.RoleResponse;
import chinanko.chinanko.service.RoleService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", methods = { RequestMethod.GET, RequestMethod.POST, RequestMethod.DELETE,
        RequestMethod.PUT })
public class RoleController {

    private final RoleService service;

    @PostMapping
    public ResponseEntity<RoleResponse> create(@RequestBody RoleRequest request) {
        RoleResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/roles/" + created.getIdRol()))
                .body(created);
    }

    @GetMapping
    public ResponseEntity<List<RoleResponse>> findAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{idRole}")
    public RoleResponse findById(@PathVariable Integer idRole) {
        return service.findById(idRole);
    }
    //#region no de se debe poner en el controlador
    /*
        public ResponseEntity<?> findById(@PathVariable Integer idRole) {
            try {
                RoleResponse resp = service.findById(idRole);
                return ResponseEntity.ok(resp);
            } catch (EntityNotFoundException ex) {
                Map<String, Object> body = Map.of("status", HttpStatus.NOT_FOUND.value(), "error", ex.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
            }
        }
    */
    //#endregion

    @PutMapping("/{idRole}")
    public RoleResponse update(@PathVariable Integer idRole, @RequestBody RoleRequest req) {
        return service.update(idRole, req);
    }  
    /*
    public ResponseEntity<?> update(@PathVariable Integer idRole, @RequestBody RoleRequest req) {
                try {
                    RoleResponse updated = service.update(idRole, req);
                    return ResponseEntity.ok(updated);
                } catch (EntityNotFoundException ex) {
                    Map<String, Object> body = Map.of("status", HttpStatus.NOT_FOUND.value(), "error", ex.getMessage());
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
                }
            }
            */ 
}
