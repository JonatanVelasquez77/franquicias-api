package com.evalart.franquicias.service;

import com.evalart.franquicias.api.dto.BranchResponse;
import com.evalart.franquicias.api.dto.FranchiseResponse;
import com.evalart.franquicias.api.dto.MaxStockProductResponse;
import com.evalart.franquicias.api.dto.ProductResponse;
import com.evalart.franquicias.domain.Branch;
import com.evalart.franquicias.domain.Franchise;
import com.evalart.franquicias.domain.Product;
import com.evalart.franquicias.repository.BranchRepository;
import com.evalart.franquicias.repository.FranchiseRepository;
import com.evalart.franquicias.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FranchiseService {

    private final FranchiseRepository franchises;
    private final BranchRepository branches;
    private final ProductRepository products;

    public FranchiseService(FranchiseRepository franchises, BranchRepository branches, ProductRepository products) {
        this.franchises = franchises;
        this.branches = branches;
        this.products = products;
    }

    @Transactional
    public FranchiseResponse createFranchise(String name) {
        Franchise franchise = franchises.saveAndFlush(new Franchise(name));
        return new FranchiseResponse(franchise.getId(), franchise.getName());
    }

    @Transactional
    public FranchiseResponse renameFranchise(Long franchiseId, String name) {
        Franchise franchise = franchises.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franquicia no encontrada: " + franchiseId));
        franchise.rename(name);
        return new FranchiseResponse(franchise.getId(), franchise.getName());
    }

    @Transactional
    public BranchResponse addBranch(Long franchiseId, String name) {
        Franchise franchise = franchises.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franquicia no encontrada: " + franchiseId));
        Branch branch = branches.saveAndFlush(franchise.addBranch(name));
        return new BranchResponse(branch.getId(), franchiseId, branch.getName());
    }

    @Transactional
    public BranchResponse renameBranch(Long branchId, String name) {
        Branch branch = branches.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada: " + branchId));
        branch.rename(name);
        return new BranchResponse(branch.getId(), branch.getFranchise().getId(), branch.getName());
    }

    @Transactional
    public ProductResponse addProduct(Long branchId, String name, int stock) {
        Branch branch = branches.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada: " + branchId));
        Product product = products.saveAndFlush(branch.addProduct(name, stock));
        return toProductResponse(product);
    }

    @Transactional
    public void deleteProduct(Long branchId, Long productId) {
        Product product = findProductInBranch(branchId, productId);
        product.getBranch().removeProduct(product);
        branches.flush();
    }

    @Transactional
    public ProductResponse updateStock(Long branchId, Long productId, int stock) {
        Product product = findProductInBranch(branchId, productId);
        product.changeStock(stock);
        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse renameProduct(Long branchId, Long productId, String name) {
        Product product = findProductInBranch(branchId, productId);
        product.rename(name);
        return toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public List<MaxStockProductResponse> highestStockByBranch(Long franchiseId) {
        if (!franchises.existsById(franchiseId)) {
            throw new ResourceNotFoundException("Franquicia no encontrada: " + franchiseId);
        }
        return products.findHighestStockByFranchiseId(franchiseId).stream()
                .map(product -> new MaxStockProductResponse(
                        product.getBranch().getId(),
                        product.getBranch().getName(),
                        product.getId(),
                        product.getName(),
                        product.getStock()))
                .toList();
    }

    private Product findProductInBranch(Long branchId, Long productId) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productId));
        if (!product.getBranch().getId().equals(branchId)) {
            throw new ResourceNotFoundException("Producto " + productId + " no encontrado en sucursal " + branchId);
        }
        return product;
    }

    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(product.getId(), product.getBranch().getId(), product.getName(), product.getStock());
    }
}
