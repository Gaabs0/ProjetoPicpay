package org.example.adapters.in.web;

import lombok.RequiredArgsConstructor;
import org.example.application.service.UsuarioService;
import org.example.utils.Converter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final Converter converter;

    @PostMapping("/create")
    public ResponseEntity<UsuarioResponse> createuser(@RequestBody UsuarioRequest request) {

        var domain = converter.ConvertUsuarioRequestToDomain(request);
        var response = converter.ConvertUsuarioDomainToResponse(usuarioService.createuser(domain));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);

    }
}
