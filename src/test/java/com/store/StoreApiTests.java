package com.store;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// every test starts from the rows in db/schema.sql, and @Transactional rolls its changes back
@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedPostgresConfig.class)
@Transactional
class StoreApiTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void categoryHasProductCountAndStockValue() throws Exception {
        postJson("/api/products", product("ThinkPad", 1000, 3, 1, 1)).andExpect(status().isCreated());

        mvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCount").value(2))
                .andExpect(jsonPath("$.stockValue").value(32000 * 6 + 1000 * 3));
    }

    @Test
    void duplicateNamesAreRejected() throws Exception {
        postJson("/api/categories", "{\"name\":\"LAPTOPS\"}").andExpect(status().isConflict());
        postJson("/api/suppliers", "{\"name\":\"nile tech\",\"city\":\"Cairo\"}").andExpect(status().isConflict());
        postJson("/api/products", product("usb-c HUB", 10, 1, 1, 1)).andExpect(status().isConflict());
        putJson("/api/products/1", product("USB-C hub", 32000, 6, 1, 1)).andExpect(status().isConflict());
    }

    @Test
    void keepingTheSameNameOnUpdateIsAllowed() throws Exception {
        putJson("/api/categories/1", "{\"name\":\"Laptops\"}").andExpect(status().isOk());
        putJson("/api/suppliers/1", "{\"name\":\"Delta Computers\",\"city\":\"Tanta\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Tanta"));
    }

    @Test
    void sellTakesFromTheStockUntilItIsEmpty() throws Exception {
        postJson("/api/products/1/sell", "{\"quantity\":7}").andExpect(status().isConflict());
        postJson("/api/products/1/sell", "{\"quantity\":6}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(0));
        postJson("/api/products/1/sell", "{\"quantity\":1}").andExpect(status().isConflict());
    }

    @Test
    void restockAddsToTheStock() throws Exception {
        postJson("/api/products/1/restock", "{\"quantity\":1000}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(1006));
    }

    @Test
    void restockNeverOverflows() throws Exception {
        putJson("/api/products/1", product("Lenovo IdeaPad 5", 32000, Integer.MAX_VALUE, 1, 1)).andExpect(status().isOk());
        postJson("/api/products/1/restock", "{\"quantity\":1}").andExpect(status().isConflict());
    }

    @Test
    void priceCannotChangeByMoreThanHalf() throws Exception {
        putJson("/api/products/2", product("USB-C hub", 1276, 40, 2, 2)).andExpect(status().isConflict());
        putJson("/api/products/2", product("USB-C hub", 424, 40, 2, 2)).andExpect(status().isConflict());
        putJson("/api/products/2", product("USB-C hub", 1275, 40, 2, 2)).andExpect(status().isOk());
        // half of 1275 is 637.5, so 638 is already too much
        putJson("/api/products/2", product("USB-C hub", 637, 40, 2, 2)).andExpect(status().isConflict());
        putJson("/api/products/2", product("USB-C hub", 638, 40, 2, 2)).andExpect(status().isOk());
    }

    @Test
    void rowsWithProductsCannotBeDeleted() throws Exception {
        mvc.perform(delete("/api/categories/1")).andExpect(status().isConflict());
        mvc.perform(delete("/api/suppliers/1")).andExpect(status().isConflict());

        mvc.perform(delete("/api/products/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/1")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/categories/1")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/suppliers/1")).andExpect(status().isNoContent());
    }

    @Test
    void invalidFieldsAreReported() throws Exception {
        postJson("/api/products", "{\"name\":\" \",\"price\":0,\"stock\":-1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.price").exists())
                .andExpect(jsonPath("$.fields.stock").exists())
                .andExpect(jsonPath("$.fields.categoryId").exists())
                .andExpect(jsonPath("$.fields.supplierId").exists());
    }

    @Test
    void missingCategoryOrSupplierIsNotFound() throws Exception {
        postJson("/api/products", product("Keyboard", 500, 5, 999, 1)).andExpect(status().isNotFound());
        postJson("/api/products", product("Keyboard", 500, 5, 1, 999)).andExpect(status().isNotFound());
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions putJson(String url, String body) throws Exception {
        return mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String product(String name, int price, int stock, long categoryId, long supplierId) {
        return """
                {"name":"%s","price":%d,"stock":%d,"categoryId":%d,"supplierId":%d}
                """.formatted(name, price, stock, categoryId, supplierId);
    }
}
