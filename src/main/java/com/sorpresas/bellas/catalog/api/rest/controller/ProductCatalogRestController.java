package com.sorpresas.bellas.catalog.api.rest.controller;

import com.sorpresas.bellas.catalog.api.model.dto.request.ProductSearchInDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductSearchOutDto;
import com.sorpresas.bellas.catalog.api.service.ProductCatalogSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/{version}/catalog")
class ProductCatalogRestController {


    private final ProductCatalogSearchService productCatalogSearchService;


    // POST is preferred because the filter object can be complex (attributes map, lists, etc.)
    @PostMapping("/search")
    public ResponseEntity<ProductSearchOutDto> search(
            @PathVariable String version,
            @RequestBody(required = false) ProductSearchInDto in,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "price,asc") String sort
    ) {
        validateVersion(version);


        ProductSearchInDto safeIn = (in == null) ? new ProductSearchInDto(null, null, null, null, null, null, null) : in;
        Pageable pageable = toPageable(page, size, sort);


        return ResponseEntity.ok(productCatalogSearchService.searchV1(safeIn, pageable));
    }


    private static void validateVersion(String version) {
// Simple version gate. Replace with your VersionApiEnum + PropertiesContext pattern if desired.
        if (!"v1".equalsIgnoreCase(version)) {
            throw new IllegalArgumentException("Unsupported API version: " + version);
        }
    }


    private static Pageable toPageable(int page, int size, String sort) {
// sort format: "field,asc" or "field,desc".
// You can extend to allow multiple sorts: "field1,asc;field2,desc"
        String[] parts = (sort == null) ? new String[0] : sort.split(",");
        if (parts.length >= 2) {
            Sort.Direction dir = Sort.Direction.fromString(parts[1]);
            return PageRequest.of(page, size, Sort.by(dir, parts[0]));
        }
        return PageRequest.of(page, size);
    }
}
