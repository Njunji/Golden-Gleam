package com.zingo.integrations.zingoecommerce.product.domain.aggregate;

import com.zingo.integrations.zingoecommerce.product.domain.vo.ProductSize;
import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import org.jilt.Builder;

import java.util.List;

@Builder
public record FilterQuery(PublicId categoryId, List<ProductSize> sizes) {
}