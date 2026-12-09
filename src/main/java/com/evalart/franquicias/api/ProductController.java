package com.evalart.franquicias.api;

import com.evalart.franquicias.api.dto.ProductCreateRequest;
import com.evalart.franquicias.api.dto.ProductResponse;
import com.evalart.franquicias.api.dto.NameRequest;
import com.evalart.franquicias.api.dto.StockUpdateRequest;
import com.evalart.franquicias.service.FranchiseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/branches/{branchId}/products")
public class ProductController {

    private final FranchiseService service;

    public ProductController(FranchiseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse addProduct(@PathVariable Long branchId, @Valid @RequestBody ProductCreateRequest request) {
        return service.addProduct(branchId, request.name(), request.stock());
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long branchId, @PathVariable Long productId) {
        service.deleteProduct(branchId, productId);
    }

    @PatchMapping("/{productId}/stock")
    public ProductResponse updateStock(@PathVariable Long branchId, @PathVariable Long productId,
                                       @Valid @RequestBody StockUpdateRequest request) {
        return service.updateStock(branchId, productId, request.stock());
    }

    @PatchMapping("/{productId}/name")
    public ProductResponse renameProduct(@PathVariable Long branchId, @PathVariable Long productId,
                                         @Valid @RequestBody NameRequest request) {
        return service.renameProduct(branchId, productId, request.name());
    }
}
