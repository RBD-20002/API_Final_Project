package com.storage.api_management.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Map;

@Data
@Document(collection = "products")
@CompoundIndex(name = "user_category_idx", def = "{'idUser': 1, 'idCategory': 1}")
public class Product {

    @Id
    private String idProduct;
    private String proName;
    private Integer proAmount;
    private Double proPrice;
    private String proMarketName;
    private String proStatus;
    private String imageUrl = null;
    private String idCategory;
    private String idUser;
    private Map<String, Object> dynamicAttributes;
}