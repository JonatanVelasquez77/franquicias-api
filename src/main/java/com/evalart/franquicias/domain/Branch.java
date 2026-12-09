package com.evalart.franquicias.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "franchise_id", nullable = false)
    private Franchise franchise;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Product> products = new ArrayList<>();

    protected Branch() {
    }

    Branch(Franchise franchise, String name) {
        this.franchise = Objects.requireNonNull(franchise);
        rename(name);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Franchise getFranchise() {
        return franchise;
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public void rename(String name) {
        this.name = Names.normalized(name);
    }

    public Product addProduct(String name, int stock) {
        Product product = new Product(this, name, stock);
        products.add(product);
        return product;
    }

    public void removeProduct(Product product) {
        if (!Objects.equals(product.getBranch().getId(), id)
                || !products.removeIf(existing -> Objects.equals(existing.getId(), product.getId()))) {
            throw new IllegalArgumentException("El producto no pertenece a esta sucursal");
        }
        product.detachFromBranch();
    }
}
