package com.shopsphere.ai.service.image;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.shopsphere.ai.dto.external.DummyJsonProduct;
import com.shopsphere.ai.dto.external.DummyJsonProductResponse;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class DummyJsonProductImageService
        implements ProductImageService {

    private final RestClient restClient;


    /* =========================
       FIND IMAGE
    ========================= */

    @Override
    public String findImageUrl(
            String productName,
            String categoryName) {

        System.out.println(
                "IMAGE SERVICE CALLED -> product="
                + productName
                + ", category="
                + categoryName
        );


        if (productName == null
                || categoryName == null) {

            System.out.println(
                    "IMAGE SERVICE -> product/category is NULL"
            );

            return null;
        }


        String externalCategory =
                mapCategory(
                        productName,
                        categoryName
                );


        System.out.println(
                "IMAGE SERVICE -> mapped category="
                + externalCategory
        );


        if (externalCategory == null) {

            System.out.println(
                    "IMAGE SERVICE -> mapping returned NULL"
            );

            return null;
        }


        try {

            System.out.println(
                    "IMAGE SERVICE -> requesting DummyJSON category="
                    + externalCategory
            );


            DummyJsonProductResponse response =
                    restClient
                            .get()
                            .uri(
                                    "/products/category/{category}",
                                    externalCategory
                            )
                            .retrieve()
                            .body(
                                    DummyJsonProductResponse.class
                            );


            System.out.println(
                    "IMAGE SERVICE -> response="
                    + response
            );


            if (response == null) {

                System.out.println(
                        "IMAGE SERVICE -> response is NULL"
                );

                return null;
            }


            if (response.getProducts() == null) {

                System.out.println(
                        "IMAGE SERVICE -> products is NULL"
                );

                return null;
            }


            System.out.println(
                    "IMAGE SERVICE -> products count="
                    + response
                            .getProducts()
                            .size()
            );


            if (response
                    .getProducts()
                    .isEmpty()) {

                System.out.println(
                        "IMAGE SERVICE -> products is EMPTY"
                );

                return null;
            }


            String imageUrl =
                    selectBestImage(
                            productName,
                            response.getProducts()
                    );


            System.out.println(
                    "IMAGE SERVICE -> selected image="
                    + imageUrl
            );


            return imageUrl;


        } catch (Exception ex) {

            System.err.println(
                    "IMAGE SERVICE ERROR -> "
                    + ex.getClass().getName()
                    + ": "
                    + ex.getMessage()
            );


            ex.printStackTrace();


            return null;
        }
    }


    /* =========================
       CATEGORY MAPPING
    ========================= */

    private String mapCategory(
            String productName,
            String categoryName) {

        String product =
                productName
                        .toLowerCase()
                        .trim();

        String category =
                categoryName
                        .toLowerCase()
                        .trim();


        /* =========================
           SMARTPHONES
        ========================= */

        if (containsAny(
                category,
                "smartphone",
                "smartphones",
                "phone",
                "phones",
                "mobile",
                "mobiles")) {

            return "smartphones";
        }


        /* =========================
           LAPTOPS
        ========================= */

        if (containsAny(
                category,
                "laptop",
                "laptops",
                "notebook",
                "notebooks")) {

            return "laptops";
        }


        /* =========================
           TABLETS
        ========================= */

        if (containsAny(
                category,
                "tablet",
                "tablets")) {

            return "tablets";
        }


        /* =========================
           WATCHES
        ========================= */

        if (containsAny(
                category,
                "watch",
                "watches")) {

            if (containsAny(
                    product,
                    "women",
                    "woman",
                    "ladies",
                    "lady",
                    "female")) {

                return "womens-watches";
            }


            return "mens-watches";
        }


        /* =========================
           SHOES
        ========================= */

        if (containsAny(
                category,
                "shoe",
                "shoes",
                "footwear",
                "sneaker",
                "sneakers")) {

            if (containsAny(
                    product,
                    "women",
                    "woman",
                    "ladies",
                    "lady",
                    "female")) {

                return "womens-shoes";
            }


            return "mens-shoes";
        }


        /* =========================
           CLOTHING
        ========================= */

        if (containsAny(
                category,
                "clothing",
                "clothes",
                "fashion",
                "apparel",
                "shirt",
                "shirts")) {

            if (containsAny(
                    product,
                    "women",
                    "woman",
                    "ladies",
                    "lady",
                    "female",
                    "dress",
                    "top")) {

                return "womens-dresses";
            }


            return "mens-shirts";
        }


        /* =========================
           BAGS
        ========================= */

        if (containsAny(
                category,
                "bag",
                "bags",
                "handbag",
                "handbags",
                "purse",
                "purses")) {

            return "womens-bags";
        }


        /* =========================
           JEWELLERY
        ========================= */

        if (containsAny(
                category,
                "jewellery",
                "jewelry",
                "necklace",
                "bracelet",
                "earring",
                "earrings")) {

            return "womens-jewellery";
        }


        /* =========================
           BEAUTY
        ========================= */

        if (containsAny(
                category,
                "beauty",
                "makeup",
                "cosmetic",
                "cosmetics",
                "skincare")) {

            return "beauty";
        }


        /* =========================
           FRAGRANCES
        ========================= */

        if (containsAny(
                category,
                "fragrance",
                "fragrances",
                "perfume",
                "perfumes")) {

            return "fragrances";
        }


        /* =========================
           GROCERIES
        ========================= */

        if (containsAny(
                category,
                "grocery",
                "groceries",
                "food",
                "foods")) {

            return "groceries";
        }


        /* =========================
           FURNITURE
        ========================= */

        if (containsAny(
                category,
                "furniture",
                "chair",
                "chairs",
                "table",
                "tables",
                "sofa",
                "sofas")) {

            return "furniture";
        }


        /* =========================
           HOME DECOR
        ========================= */

        if (containsAny(
                category,
                "home decoration",
                "home decor",
                "decoration",
                "decor")) {

            return "home-decoration";
        }


        /* =========================
           KITCHEN
        ========================= */

        if (containsAny(
                category,
                "kitchen",
                "kitchenware",
                "cookware")) {

            return "kitchen-accessories";
        }


        /* =========================
           SUNGLASSES
        ========================= */

        if (containsAny(
                category,
                "sunglasses",
                "sunglass",
                "eyewear",
                "glasses")) {

            return "sunglasses";
        }


        /* =========================
           MOTORCYCLES
        ========================= */

        if (containsAny(
                category,
                "motorcycle",
                "motorcycles",
                "bike",
                "bikes")) {

            return "motorcycle";
        }


        /* =========================
           VEHICLES
        ========================= */

        if (containsAny(
                category,
                "vehicle",
                "vehicles",
                "car",
                "cars",
                "automobile")) {

            return "vehicle";
        }


        /* =========================
           SPORTS
        ========================= */

        if (containsAny(
                category,
                "sport",
                "sports",
                "fitness")) {

            return "sports-accessories";
        }


        return null;
    }


    /* =========================
       IMAGE MATCHING
    ========================= */

    private String selectBestImage(
            String productName,
            List<DummyJsonProduct> products) {

        Set<String> requestedWords =
                words(productName);


        System.out.println(
                "IMAGE SERVICE -> requested words="
                + requestedWords
        );


        DummyJsonProduct bestProduct =
                null;

        int bestScore = -1;


        for (DummyJsonProduct product
                : products) {


            if (product == null) {
                continue;
            }


            System.out.println(
                    "IMAGE SERVICE -> candidate="
                    + product.getTitle()
                    + ", thumbnail="
                    + product.getThumbnail()
            );


            if (!hasImage(product)) {

                System.out.println(
                        "IMAGE SERVICE -> candidate has no image"
                );

                continue;
            }


            Set<String> candidateWords =
                    words(
                            product.getTitle()
                    );


            int score = 0;


            for (String word
                    : requestedWords) {

                if (candidateWords
                        .contains(word)) {

                    score++;
                }
            }


            System.out.println(
                    "IMAGE SERVICE -> candidate score="
                    + score
            );


            if (score > bestScore) {

                bestScore = score;

                bestProduct = product;
            }
        }


        if (bestProduct != null) {

            String image =
                    extractImage(
                            bestProduct
                    );


            System.out.println(
                    "IMAGE SERVICE -> best product="
                    + bestProduct.getTitle()
            );


            System.out.println(
                    "IMAGE SERVICE -> best score="
                    + bestScore
            );


            System.out.println(
                    "IMAGE SERVICE -> best image="
                    + image
            );


            return image;
        }


        /* =========================
           FALLBACK
        ========================= */

        System.out.println(
                "IMAGE SERVICE -> no best match, trying fallback"
        );


        for (DummyJsonProduct product
                : products) {

            if (hasImage(product)) {

                String image =
                        extractImage(
                                product
                        );


                System.out.println(
                        "IMAGE SERVICE -> fallback image="
                        + image
                );


                return image;
            }
        }


        System.out.println(
                "IMAGE SERVICE -> no usable image found"
        );


        return null;
    }


    /* =========================
       CONTAINS ANY
    ========================= */

    private boolean containsAny(
            String text,
            String... values) {

        if (text == null) {
            return false;
        }


        for (String value : values) {

            if (text.contains(value)) {

                return true;
            }
        }


        return false;
    }


    /* =========================
       WORD NORMALIZATION
    ========================= */

    private Set<String> words(
            String text) {

        if (text == null
                || text.isBlank()) {

            return Set.of();
        }


        String normalized =
                text
                        .toLowerCase()
                        .replaceAll(
                                "[^a-z0-9 ]",
                                " "
                        );


        Set<String> result =
                new HashSet<>(
                        Arrays.asList(
                                normalized
                                        .split("\\s+")
                        )
                );


        result.removeIf(
                word ->
                        word.length() < 2
                        || word.equals("the")
                        || word.equals("for")
                        || word.equals("and")
                        || word.equals("with")
                        || word.equals("new")
        );


        return result;
    }


    /* =========================
       CHECK IMAGE
    ========================= */

    private boolean hasImage(
            DummyJsonProduct product) {

        if (product == null) {
            return false;
        }


        if (product.getThumbnail() != null
                && !product
                        .getThumbnail()
                        .isBlank()) {

            return true;
        }


        return product.getImages() != null
                && !product
                        .getImages()
                        .isEmpty()
                && product
                        .getImages()
                        .get(0) != null
                && !product
                        .getImages()
                        .get(0)
                        .isBlank();
    }


    /* =========================
       EXTRACT IMAGE
    ========================= */

    private String extractImage(
            DummyJsonProduct product) {

        if (product.getThumbnail() != null
                && !product
                        .getThumbnail()
                        .isBlank()) {

            return product.getThumbnail();
        }


        if (product.getImages() != null
                && !product
                        .getImages()
                        .isEmpty()) {

            return product
                    .getImages()
                    .get(0);
        }


        return null;
    }
}