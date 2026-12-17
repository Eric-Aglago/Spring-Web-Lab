package com.selassies.table.controller;

import com.selassies.table.dto.TableRequest;
import com.selassies.table.dto.TableResponse;
import com.selassies.table.openapi.CreatedResponse;
import com.selassies.table.openapi.DeletedResponse;
import com.selassies.table.openapi.InvalidRequestResponse;
import com.selassies.table.openapi.NotFoundResponse;
import com.selassies.table.openapi.SuccessResponse;
import com.selassies.table.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableService service;

    public TableController(TableService service) {
        this.service = service;
    }

    @GetMapping
    @SuccessResponse
    public List<TableResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @SuccessResponse
    @NotFoundResponse
    public TableResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @CreatedResponse
    @InvalidRequestResponse
    public ResponseEntity<TableResponse> create(@Valid @RequestBody TableRequest request) {
        TableResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @SuccessResponse
    @InvalidRequestResponse
    @NotFoundResponse
    public TableResponse update(@PathVariable Long id, @Valid @RequestBody TableRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @DeletedResponse
    @NotFoundResponse
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
