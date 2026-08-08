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

        try{
            var domain = converter.ConvertUsuarioRequestToDomain(request);
            var response = converter.ConvertUsuarioDomainToResponse(usuarioService.createuser(domain));
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }

    }

    @PostMapping("/addbalance")
    public ResponseEntity<String> AddBalance(@RequestBody BalanceRequest request){

        try{
            usuarioService.AddBalance(request.getId(), request.getValor());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Sucesso!");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }

    }


}
