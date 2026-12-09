package com.evalart.franquicias;

import com.evalart.franquicias.domain.Branch;
import com.evalart.franquicias.domain.Franchise;
import com.evalart.franquicias.domain.Product;
import com.evalart.franquicias.repository.BranchRepository;
import com.evalart.franquicias.repository.FranchiseRepository;
import com.evalart.franquicias.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private FranchiseRepository franchises;

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProductRepository products;

    @AfterEach
    void cleanDatabase() {
        products.deleteAllInBatch();
        branches.deleteAllInBatch();
        franchises.deleteAllInBatch();
    }

    @Test
    void createsHierarchyUpdatesStockAndDeletesProduct() throws Exception {
        mvc.perform(post("/api/franchises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Marca Uno  \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Marca Uno"));
        Long franchiseId = franchises.findAll().getFirst().getId();

        mvc.perform(post("/api/franchises/{id}/branches", franchiseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Centro\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.franchiseId").value(franchiseId.intValue()))
                .andExpect(jsonPath("$.name").value("Centro"));
        Long branchId = branches.findAll().getFirst().getId();

        mvc.perform(post("/api/branches/{id}/products", branchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Café\",\"stock\":8}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.branchId").value(branchId.intValue()))
                .andExpect(jsonPath("$.stock").value(8));
        Long productId = products.findAll().getFirst().getId();

        mvc.perform(patch("/api/branches/{branchId}/products/{productId}/stock", branchId, productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\":12}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(12));
        assertEquals(12, products.findById(productId).orElseThrow().getStock());

        mvc.perform(delete("/api/branches/{branchId}/products/{productId}", branchId, productId))
                .andExpect(status().isNoContent());
        assertFalse(products.existsById(productId));
    }

    @Test
    void returnsEveryHighestStockProductWithItsBranchAndOmitsEmptyBranches() throws Exception {
        Franchise franchise = new Franchise("Marca Uno");
        Branch center = franchise.addBranch("Centro");
        Product first = center.addProduct("Café", 20);
        Product tied = center.addProduct("Té", 20);
        center.addProduct("Agua", 5);
        Branch north = franchise.addBranch("Norte");
        Product northTop = north.addProduct("Pan", 7);
        franchise.addBranch("Vacía");
        franchises.saveAndFlush(franchise);

        Franchise another = new Franchise("Otra marca");
        another.addBranch("Sur").addProduct("Otro", 100);
        franchises.saveAndFlush(another);

        mvc.perform(get("/api/franchises/{id}/products/max-stock-by-branch", franchise.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].branchId").value(center.getId().intValue()))
                .andExpect(jsonPath("$[0].branchName").value("Centro"))
                .andExpect(jsonPath("$[0].productId").value(first.getId().intValue()))
                .andExpect(jsonPath("$[0].stock").value(20))
                .andExpect(jsonPath("$[1].productId").value(tied.getId().intValue()))
                .andExpect(jsonPath("$[2].branchId").value(north.getId().intValue()))
                .andExpect(jsonPath("$[2].productId").value(northTop.getId().intValue()));
    }

    @Test
    void validatesRequestsAndRejectsResourcesOutsideTheirBranch() throws Exception {
        mvc.perform(post("/api/franchises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fields.name").exists());

        mvc.perform(post("/api/franchises/999/branches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Centro\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        Franchise franchise = new Franchise("Marca Uno");
        Branch center = franchise.addBranch("Centro");
        Product product = center.addProduct("Café", 3);
        Branch north = franchise.addBranch("Norte");
        franchises.saveAndFlush(franchise);

        mvc.perform(post("/api/branches/{id}/products", center.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Té\",\"stock\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.stock").exists());

        mvc.perform(delete("/api/branches/{branchId}/products/{productId}", north.getId(), product.getId()))
                .andExpect(status().isNotFound());
        assertTrue(products.existsById(product.getId()));

        mvc.perform(get("/api/franchises/999/products/max-stock-by-branch"))
                .andExpect(status().isNotFound());
    }

    @Test
    void renamesFranchiseBranchAndProductAndPersistsTheirNames() throws Exception {
        Franchise franchise = new Franchise("Marca Uno");
        Branch branch = franchise.addBranch("Centro");
        Product product = branch.addProduct("Café", 12);
        franchises.saveAndFlush(franchise);

        mvc.perform(patch("/api/franchises/{id}/name", franchise.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Marca Nueva  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Marca Nueva"));

        mvc.perform(patch("/api/branches/{id}/name", branch.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Centro Renovado  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.franchiseId").value(franchise.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Centro Renovado"));

        mvc.perform(patch("/api/branches/{branchId}/products/{productId}/name", branch.getId(), product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  Café Especial  \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Café Especial"))
                .andExpect(jsonPath("$.stock").value(12));

        assertEquals("Marca Nueva", franchises.findById(franchise.getId()).orElseThrow().getName());
        assertEquals("Centro Renovado", branches.findById(branch.getId()).orElseThrow().getName());
        assertEquals("Café Especial", products.findById(product.getId()).orElseThrow().getName());
        mvc.perform(get("/api/franchises/{id}/products/max-stock-by-branch", franchise.getId()))
                .andExpect(jsonPath("$[0].branchName").value("Centro Renovado"))
                .andExpect(jsonPath("$[0].productName").value("Café Especial"));
    }

    @Test
    void validatesRenamesAndChecksProductBranchOwnership() throws Exception {
        Franchise franchise = new Franchise("Marca Uno");
        Branch center = franchise.addBranch("Centro");
        Product product = center.addProduct("Café", 12);
        Branch north = franchise.addBranch("Norte");
        franchises.saveAndFlush(franchise);

        mvc.perform(patch("/api/franchises/{id}/name", franchise.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fields.name").exists());

        mvc.perform(patch("/api/branches/{id}/name", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Otra\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(patch("/api/branches/{branchId}/products/{productId}/name", north.getId(), product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Otro\"}"))
                .andExpect(status().isNotFound());
        assertEquals("Café", products.findById(product.getId()).orElseThrow().getName());
    }
}
