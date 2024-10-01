package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.service.cliente.ClienteCRUDService;
import com.ufcg.psoft.commerce.service.cliente.ClientePedidoService;
import com.ufcg.psoft.commerce.service.cliente.ClienteSaborService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping(
        value = "/cliente",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ClienteController {

    @Autowired
    ClienteCRUDService clienteCRUDService;

    @Autowired
    ClienteSaborService clienteSaborService;

    @Autowired
    ClientePedidoService clientePedidoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarCliente(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteCRUDService.recuperar(id));
    }

    @GetMapping("")
    public ResponseEntity<?> listarClientes() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteCRUDService.listar());
    }

    @PostMapping()
    public ResponseEntity<?> criarCliente(
            @RequestBody @Valid ClientePostPutRequestDTO clientePostPutRequestDto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clienteCRUDService.criar(clientePostPutRequestDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarCliente(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid ClientePostPutRequestDTO clientePostPutRequestDto) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteCRUDService.alterar(id, codigoAcesso, clientePostPutRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirCliente(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        clienteCRUDService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }
    
    @PatchMapping("/{id}/interesses/{saborId}")
    public ResponseEntity<?> demonstrarInteresseSabor(
            @PathVariable Long id,
            @PathVariable Long saborId,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteSaborService.demonstrarInteresseSabor(id, saborId, codigoAcesso));
    }

    @GetMapping("/{id}/interesses/")
    public ResponseEntity<?> visualizarInteressesSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteSaborService.visualizarInteressesSabor(id, codigoAcesso));
    }
    
    @GetMapping("/visualizar-cardapio/{idEstabelecimento}")
    public ResponseEntity<?> visualizarCardapio(
            @PathVariable Long idEstabelecimento,
            @RequestParam Optional<TipoSaborEnum> tipo) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteSaborService.visualizarCardapio(idEstabelecimento, tipo));
    }

    @PostMapping("/{id}/pedidos")
    public ResponseEntity<?> fazerPedido(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestParam Long estabelecimentoId,
            @RequestBody @Valid PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clientePedidoService.fazerPedido(id, codigoAcesso, estabelecimentoId, pedidoPostPutRequestDTO));
    }

    @PatchMapping("/{id}/pedidos/{pedidoId}")
    public ResponseEntity<?> confirmarPagamento(
            @PathVariable Long id,
            @PathVariable Long pedidoId,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clientePedidoService.confirmarPagamento(id, pedidoId, codigoAcesso, pagamentoPatchRequestDTO));
    }

    @DeleteMapping("/{id}/pedidos/{pedidoId}")
    public ResponseEntity<?> cancelarPedido(
            @PathVariable Long id,
            @PathVariable Long pedidoId,
            @RequestParam String codigoAcesso) {
        clientePedidoService.cancelarPedido(id, pedidoId, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @PatchMapping("/{id}/pedidos/receber/{pedidoId}")
    public ResponseEntity<?> confirmarRecebimento(
            @PathVariable Long id,
            @PathVariable Long pedidoId,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clientePedidoService.confirmarRecebimento(id, pedidoId, codigoAcesso));
    }

    @GetMapping("/{id}/pedidos/{pedidoId}")
    public ResponseEntity<?> visualizarPedido(
            @PathVariable Long id,
            @PathVariable Long pedidoId,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clientePedidoService.visualizarPedido(id, pedidoId, codigoAcesso));
    }

    @GetMapping("/{id}/pedidos")
    public ResponseEntity<?> visualizarHistoricoPedidos(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestParam Optional<PedidoStatusEnum> status) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clientePedidoService.visualizarHistoricoPedidos(id, codigoAcesso, status));
    }
}
