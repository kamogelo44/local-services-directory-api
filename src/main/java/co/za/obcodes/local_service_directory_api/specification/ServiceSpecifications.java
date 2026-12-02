/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.za.obcodes.local_service_directory_api.specification;

import co.za.obcodes.local_service_directory_api.model.Service;
import org.springframework.data.jpa.domain.Specification;
/**
 *
 * @author Obakeng Phale
 */
/**
 * Reusable JPA Specifications for filtering Services.
 * Each method returns null when the parameter is absent, so they can be
 * chained with Specification.where(...).and(...) and ignored safely.
 */
public final class ServiceSpecifications {

    private ServiceSpecifications() {
    }

    public static Specification<Service> hasCategory(Long categoryId) {
        if (categoryId == null) {
            return (root, query, cb) -> null;
        }
        return (root, query, cb) ->
                cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Service> nameContains(String search) {
        if (search == null || search.isBlank()) {
            return (root, query, cb) -> null;
        }
        String pattern = "%" + search.trim().toLowerCase() + "%";
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("name")), pattern);
    }
}

