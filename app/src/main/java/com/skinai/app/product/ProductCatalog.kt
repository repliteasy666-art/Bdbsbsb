package com.skinai.app.product

import com.skinai.app.domain.model.Product
import com.skinai.app.domain.model.ProductCategory
import com.skinai.app.routine.Ingredients as I

/**
 * Curated, brand-neutral seed catalog used for both:
 *   - Fallback recommendations when the user doesn't own a product for a slot.
 *   - Initial Room DB seed (see DatabaseSeeder).
 *
 * Names are generic on purpose so the app does not endorse specific brands.
 */
object ProductCatalog {

    val all: List<Product> = listOf(
        // Cleansers
        Product(
            name = "Gentle Hydrating Cleanser", brand = "Generic Lab",
            category = ProductCategory.CLEANSER,
            keyIngredients = listOf(I.GLYCERIN, I.CERAMIDES),
            sensitiveSafe = true, acneSafe = true, barrierSafe = true
        ),
        Product(
            name = "BHA Clarifying Cleanser", brand = "Generic Lab",
            category = ProductCategory.CLEANSER,
            keyIngredients = listOf(I.SALICYLIC_ACID, I.NIACINAMIDE),
            acneSafe = true
        ),
        Product(
            name = "Cica Soothing Cleanser", brand = "Generic Lab",
            category = ProductCategory.CLEANSER,
            keyIngredients = listOf(I.CENTELLA, I.PANTHENOL),
            sensitiveSafe = true, barrierSafe = true
        ),

        // Toners
        Product(
            name = "Hydration Boost Toner", brand = "Generic Lab",
            category = ProductCategory.TONER,
            keyIngredients = listOf(I.HYALURONIC_ACID, I.GLYCERIN, I.PANTHENOL),
            sensitiveSafe = true, barrierSafe = true, acneSafe = true
        ),
        Product(
            name = "Centella Calming Essence", brand = "Generic Lab",
            category = ProductCategory.TONER,
            keyIngredients = listOf(I.CENTELLA, I.MADECASSOSIDE, I.PANTHENOL),
            sensitiveSafe = true, barrierSafe = true
        ),

        // Serums
        Product(
            name = "Vitamin C 10% Brightening Serum", brand = "Generic Lab",
            category = ProductCategory.SERUM,
            keyIngredients = listOf(I.VITAMIN_C, I.HYALURONIC_ACID)
        ),
        Product(
            name = "Niacinamide 5% + Zinc Serum", brand = "Generic Lab",
            category = ProductCategory.SERUM,
            keyIngredients = listOf(I.NIACINAMIDE, I.ZINC),
            acneSafe = true, sensitiveSafe = true, barrierSafe = true
        ),
        Product(
            name = "Centella Repair Serum", brand = "Generic Lab",
            category = ProductCategory.SERUM,
            keyIngredients = listOf(I.CENTELLA, I.MADECASSOSIDE, I.PANTHENOL),
            sensitiveSafe = true, barrierSafe = true
        ),
        Product(
            name = "Alpha Arbutin Tone Serum", brand = "Generic Lab",
            category = ProductCategory.SERUM,
            keyIngredients = listOf(I.ALPHA_ARBUTIN, I.NIACINAMIDE),
            sensitiveSafe = true
        ),

        // Treatments
        Product(
            name = "Salicylic Acid 2% Spot Treatment", brand = "Generic Lab",
            category = ProductCategory.TREATMENT,
            keyIngredients = listOf(I.SALICYLIC_ACID),
            acneSafe = true
        ),
        Product(
            name = "Benzoyl Peroxide 2.5% Gel", brand = "Generic Lab",
            category = ProductCategory.TREATMENT,
            keyIngredients = listOf(I.BENZOYL_PEROXIDE),
            acneSafe = true
        ),
        Product(
            name = "Azelaic Acid 10%", brand = "Generic Lab",
            category = ProductCategory.TREATMENT,
            keyIngredients = listOf(I.AZELAIC_ACID, I.NIACINAMIDE),
            acneSafe = true, sensitiveSafe = true, barrierSafe = true
        ),
        Product(
            name = "Retinol 0.3% Renewal Serum", brand = "Generic Lab",
            category = ProductCategory.TREATMENT,
            keyIngredients = listOf(I.RETINOL, I.PANTHENOL)
        ),
        Product(
            name = "Tranexamic Acid 5%", brand = "Generic Lab",
            category = ProductCategory.TREATMENT,
            keyIngredients = listOf(I.TRANEXAMIC_ACID, I.NIACINAMIDE),
            sensitiveSafe = true
        ),

        // Moisturizers
        Product(
            name = "Lightweight Niacinamide Gel-Cream", brand = "Generic Lab",
            category = ProductCategory.MOISTURIZER,
            keyIngredients = listOf(I.NIACINAMIDE, I.GLYCERIN, I.HYALURONIC_ACID),
            acneSafe = true, sensitiveSafe = true
        ),
        Product(
            name = "Ceramide Barrier Repair Cream", brand = "Generic Lab",
            category = ProductCategory.MOISTURIZER,
            keyIngredients = listOf(I.CERAMIDES, I.PANTHENOL, I.SQUALANE),
            sensitiveSafe = true, barrierSafe = true
        ),
        Product(
            name = "Rich Lipid Repair Balm", brand = "Generic Lab",
            category = ProductCategory.MOISTURIZER,
            keyIngredients = listOf(I.SQUALANE, I.CERAMIDES, I.UREA),
            sensitiveSafe = true, barrierSafe = true
        ),

        // Sunscreens
        Product(
            name = "Daily Mineral SPF 50", brand = "Generic Lab",
            category = ProductCategory.SUNSCREEN,
            keyIngredients = listOf(I.SPF, I.NIACINAMIDE),
            sensitiveSafe = true, barrierSafe = true, acneSafe = true
        ),
        Product(
            name = "Lightweight Fluid SPF 50+", brand = "Generic Lab",
            category = ProductCategory.SUNSCREEN,
            keyIngredients = listOf(I.SPF),
            acneSafe = true
        ),

        // Eye / extras
        Product(
            name = "Caffeine + Peptide Eye Cream", brand = "Generic Lab",
            category = ProductCategory.EYE_CREAM,
            keyIngredients = listOf(I.NIACINAMIDE, I.PANTHENOL),
            sensitiveSafe = true
        )
    )
}
