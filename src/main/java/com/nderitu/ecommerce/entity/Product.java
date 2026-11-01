package com.nderitu.ecommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
public class Product extends BaseEntity {

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    private BigDecimal price;

    private String description;

    @Column(name = "product_img_url")
    private String productImgUrl; //todo- store obj key instead of the full URL

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    private Long quantity;

//    Store the object key: for example, products/abc123.jpg. Your backend can construct
//    the URL when returning the product or generate a presigned URL when access needs to be controlled.


}
