package co.za.obcodes.local_service_directory_api.controller;

import co.za.obcodes.local_service_directory_api.model.Category;
import co.za.obcodes.local_service_directory_api.repository.CategoryRepository;
import co.za.obcodes.local_service_directory_api.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Obakeng Phale
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Uses our H2 in-memory database
class ServiceControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        // Clean the test database before each test
        serviceRepository.deleteAll();
        categoryRepository.deleteAll();

        Category category = new Category();
        category.setName("Test Category");
        categoryRepository.save(category);
    }

    @Test
    void getServices_WithoutToken_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk());
    }

    @Test
    void postService_WithoutToken_ShouldReturn403() throws Exception {
        String jsonBody = """
                {
                  "name": "Test Clinic",
                  "description": "desc",
                  "contactNumber": "011-555-0000",
                  "address": "123 Main St",
                  "operatingHours": "Mon-Fri",
                  "category": { "id": 1 }
                }
                """;

        mockMvc.perform(post("/api/services")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isForbidden());
    }
    
    @Test
    void deleteService_WithoutToken_ShouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/services/1"))
                .andExpect(status().isForbidden());
    }
}
