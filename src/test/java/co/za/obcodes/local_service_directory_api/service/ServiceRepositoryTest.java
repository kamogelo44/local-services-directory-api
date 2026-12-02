/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.za.obcodes.local_service_directory_api.service;

import co.za.obcodes.local_service_directory_api.model.Category;
import co.za.obcodes.local_service_directory_api.model.Service;
import co.za.obcodes.local_service_directory_api.repository.CategoryRepository;
import co.za.obcodes.local_service_directory_api.repository.ServiceRepository;
import co.za.obcodes.local_service_directory_api.specification.ServiceSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Obakeng Phale
 */

@DataJpaTest
@ActiveProfiles("test")
class ServiceRepositoryTest {

    @Autowired private ServiceRepository serviceRepository;
    @Autowired private CategoryRepository categoryRepository;

    private Category clinics;
    private Category taxis;

    @BeforeEach
    void setUp() {
        serviceRepository.deleteAll();
        categoryRepository.deleteAll();

        clinics = new Category();
        clinics.setName("Clinics");
        clinics = categoryRepository.save(clinics);

        taxis = new Category();
        taxis.setName("Taxis");
        taxis = categoryRepository.save(taxis);

        // clinics category: two names contain "clinic", one does not
        serviceRepository.save(newService("CityMed Clinic", clinics));
        serviceRepository.save(newService("Bara Clinic", clinics));
        serviceRepository.save(newService("Soweto Dental Practice", clinics));

        // taxis category: one row, name contains "taxi" but not "clinic"
        serviceRepository.save(newService("Soweto Taxi Rank", taxis));
    }

    // ---------- Existing derived-query behavior (kept, still work) ----------

    @Test
    void findByCategoryId_returnsOnlyMatchingServices() {
        Page<Service> result = serviceRepository.findByCategoryId(
                clinics.getId(), PageRequest.of(0, 10));

        assertEquals(3, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(s -> s.getCategory().getId().equals(clinics.getId())));
    }

    @Test
    void findByNameContainingIgnoreCase_isCaseInsensitive() {
        Page<Service> result = serviceRepository.findByNameContainingIgnoreCase(
                "clinic", PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void findByNameContainingIgnoreCase_returnsEmptyWhenNoMatch() {
        Page<Service> result = serviceRepository.findByNameContainingIgnoreCase(
                "nonexistent", PageRequest.of(0, 10));

        assertEquals(0, result.getTotalElements());
    }

    @Test
    void auditFields_arePopulatedOnSave() {
        Service saved = serviceRepository.findAll().get(0);
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
    }

    // ---------- NEW: Specification-based filtering (the bug fix) ----------

    @Test
    void categoryAndSearchCombined_returnsOnlyMatchingServices() {
        // The bug lock-in: under the OLD if/else-if code, search was ignored
        // when categoryId was present, so this returned 3. Under the new
        // Specification code it must return 2.
        Specification<Service> spec = Specification
                .where(ServiceSpecifications.hasCategory(clinics.getId()))
                .and(ServiceSpecifications.nameContains("clinic"));

        Page<Service> result = serviceRepository.findAll(spec, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(s -> s.getCategory().getId().equals(clinics.getId())));
        assertTrue(result.getContent().stream()
                .allMatch(s -> s.getName().toLowerCase().contains("clinic")));
    }

    @Test
    void categoryAndNonMatchingSearch_returnsEmpty() {
        // "taxi" exists, but only in the taxis category -> 0 when scoped to clinics
        Specification<Service> spec = Specification
                .where(ServiceSpecifications.hasCategory(clinics.getId()))
                .and(ServiceSpecifications.nameContains("taxi"));

        Page<Service> result = serviceRepository.findAll(spec, PageRequest.of(0, 10));

        assertEquals(0, result.getTotalElements());
    }

    @Test
    void searchOnly_stillWorks() {
        Specification<Service> spec = Specification
                .where(ServiceSpecifications.hasCategory(null))
                .and(ServiceSpecifications.nameContains("clinic"));

        Page<Service> result = serviceRepository.findAll(spec, PageRequest.of(0, 10));

        assertEquals(2, result.getTotalElements());
    }

    @Test
    void categoryOnly_stillWorks() {
        Specification<Service> spec = Specification
                .where(ServiceSpecifications.hasCategory(clinics.getId()))
                .and(ServiceSpecifications.nameContains(null));

        Page<Service> result = serviceRepository.findAll(spec, PageRequest.of(0, 10));

        assertEquals(3, result.getTotalElements());
    }

    @Test
    void noFilters_returnsEverything() {
        Specification<Service> spec = Specification
                .where(ServiceSpecifications.hasCategory(null))
                .and(ServiceSpecifications.nameContains(null));

        Page<Service> result = serviceRepository.findAll(spec, PageRequest.of(0, 10));

        assertEquals(4, result.getTotalElements());
    }

    // ---------- helper ----------

    private Service newService(String name, Category category) {
        Service s = new Service();
        s.setName(name);
        s.setDescription("desc");
        s.setContactNumber("011-555-0000");
        s.setAddress("123 Main St");
        s.setOperatingHours("Mon-Fri 9-5");
        s.setCategory(category);
        return s;
    }
}
