package com.zingo.integrations.zingoecommerce.product.infrastructure.primary;

import java.util.UUID;

import com.zingo.integrations.zingoecommerce.product.domain.aggregate.Category;
import com.zingo.integrations.zingoecommerce.product.domain.aggregate.CategoryBuilder;
import com.zingo.integrations.zingoecommerce.product.domain.vo.CategoryName;
import com.zingo.integrations.zingoecommerce.product.domain.vo.PublicId;
import com.zingo.integrations.zingoecommerce.shared.error.domain.Assert;
import org.jilt.Builder;

@Builder
public record RestCategory(UUID publicId,
                           String name) {

    public RestCategory {
        Assert.notNull("name", name);
    }

    public static Category toDomain(RestCategory restCategory) {
        CategoryBuilder categoryBuilder = CategoryBuilder.category();

        if(restCategory.name != null) {
            categoryBuilder.name(new CategoryName(restCategory.name));
        }

        if(restCategory.publicId != null) {
            categoryBuilder.publicId(new PublicId(restCategory.publicId));
        }

        return categoryBuilder.build();
    }

    public static RestCategory fromDomain(Category category) {
        RestCategoryBuilder restCategoryBuilder = RestCategoryBuilder.restCategory();

        if(category.getName() != null) {
            restCategoryBuilder.name(category.getName().value());
        }

        return restCategoryBuilder
                .publicId(category.getPublicId().value())
                .build();
    }
}
