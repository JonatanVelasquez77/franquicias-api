package com.evalart.franquicias.api;

import com.evalart.franquicias.api.dto.BranchResponse;
import com.evalart.franquicias.api.dto.NameRequest;
import com.evalart.franquicias.service.FranchiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/branches")
public class BranchController {

    private final FranchiseService service;

    public BranchController(FranchiseService service) {
        this.service = service;
    }

    @PatchMapping("/{branchId}/name")
    public BranchResponse rename(@PathVariable Long branchId, @Valid @RequestBody NameRequest request) {
        return service.renameBranch(branchId, request.name());
    }
}
