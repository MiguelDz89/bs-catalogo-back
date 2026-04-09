package com.sorpresas.bellas.catalog.api.service;

import com.sorpresas.bellas.catalog.api.model.dto.request.ProductSearchInDto;
import com.sorpresas.bellas.catalog.api.model.dto.response.ProductSearchOutDto;
import org.springframework.data.domain.Pageable;

public interface ProductCatalogSearchService {
    ProductSearchOutDto searchV1(ProductSearchInDto in, Pageable pageable);
}
