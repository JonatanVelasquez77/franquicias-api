package com.evalart.franquicias;

import com.evalart.franquicias.domain.Branch;
import com.evalart.franquicias.domain.Franchise;
import com.evalart.franquicias.domain.Product;
import com.evalart.franquicias.repository.FranchiseRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PersistenceIntegrationTests {

    @Autowired
    private FranchiseRepository franchises;

    @Autowired
    private EntityManager entityManager;

    @Test
    void savesAndReloadsCompleteFranchiseHierarchy() {
        Franchise franchise = new Franchise("  Franquicia Uno  ");
        Branch branch = franchise.addBranch("  Sucursal Centro  ");
        Product product = branch.addProduct("  Café  ", 12);

        franchises.saveAndFlush(franchise);
        Long franchiseId = franchise.getId();
        Long branchId = branch.getId();
        Long productId = product.getId();
        entityManager.clear();

        Franchise reloaded = franchises.findById(franchiseId).orElseThrow();
        assertEquals("Franquicia Uno", reloaded.getName());
        assertEquals(1, reloaded.getBranches().size());
        Branch reloadedBranch = reloaded.getBranches().getFirst();
        assertEquals(branchId, reloadedBranch.getId());
        assertEquals("Sucursal Centro", reloadedBranch.getName());
        assertEquals(1, reloadedBranch.getProducts().size());
        Product reloadedProduct = reloadedBranch.getProducts().getFirst();
        assertEquals(productId, reloadedProduct.getId());
        assertEquals("Café", reloadedProduct.getName());
        assertEquals(12, reloadedProduct.getStock());
        assertNotNull(reloadedProduct.getBranch());
    }

    @Test
    void rejectsNegativeStockBeforeSaving() {
        Franchise franchise = new Franchise("Franquicia Uno");
        Branch branch = franchise.addBranch("Sucursal Centro");

        assertThrows(IllegalArgumentException.class, () -> branch.addProduct("Café", -1));
    }
}
