package org.example.adapters.in.web;

import lombok.RequiredArgsConstructor;
import org.example.application.port.in.TransferenciaUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfer")
@RequiredArgsConstructor
public class TransferController {

    private final TransferenciaUseCase transferenciaUseCase;

    @PostMapping
    public ResponseEntity<String> transfer(@RequestBody TransferRequest request) {

        try{
            var transferId = transferenciaUseCase.transfer(request.getPayer(), request.getPayee(), request.getValue());
            return ResponseEntity.status(HttpStatus.OK).body(transferId.toString());

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }

    }
}
