package com.evalart.franquicias.api;

import com.evalart.franquicias.api.dto.BranchResponse;
import com.evalart.franquicias.api.dto.FranchiseResponse;
import com.evalart.franquicias.api.dto.MaxStockProductResponse;
import com.evalart.franquicias.api.dto.NameRequest;
import com.evalart.franquicias.service.FranchiseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/franchises")
public class FranchiseController {

    private final FranchiseService service;

    public FranchiseController(FranchiseService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FranchiseResponse create(@Valid @RequestBody NameRequest request) {
        return service.createFranchise(request.name());
    }

    @PatchMapping("/{franchiseId}/name")
    public FranchiseResponse rename(@PathVariable Long franchiseId, @Valid @RequestBody NameRequest request) {
        return service.renameFranchise(franchiseId, request.name());
    }

    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public BranchResponse addBranch(@PathVariable Long franchiseId, @Valid @RequestBody NameRequest request) {
        return service.addBranch(franchiseId, request.name());
    }

    @GetMapping("/{franchiseId}/products/max-stock-by-branch")
    public List<MaxStockProductResponse> highestStockByBranch(@PathVariable Long franchiseId) {
        return service.highestStockByBranch(franchiseId);
    }
}
