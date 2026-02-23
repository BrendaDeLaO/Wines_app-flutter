package pe.edu.vallegrande.wines.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.wines.model.Product;
import pe.edu.vallegrande.wines.service.ProductService;
import pe.edu.vallegrande.wines.repository.ProductRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/products")
@Tag(name = "Product API", description = "API for Product management")
public class ProductRest {

    private final ProductService productService;
    private final ProductRepository productRepository;

    public ProductRest(ProductService productService, ProductRepository productRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
    }

    @GetMapping
    @Operation(summary = "Get All Products", description = "Retrieve all products")
    public List<Product> getAllProducts() {
        return productService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Product by ID", description = "Retrieve a product by its ID")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        Optional<Product> product = productService.getById(id);
        return product.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    private Boolean convertStateStringToBoolean(String state) {
        if (state == null) return false;
        return state.equalsIgnoreCase("Activo")
                || state.equalsIgnoreCase("true")
                || state.equals("1");
    }

    @GetMapping("/state/{state}")
    @Operation(summary = "Get Products by State", description = "Retrieve products filtered by active/inactive state")
    public List<Product> getProductsByState(@PathVariable String state) {
        Boolean booleanState = convertStateStringToBoolean(state);
        return productService.getByState(booleanState);
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get Product by Code", description = "Retrieve a product by its unique code (P###)")
    public ResponseEntity<Product> getProductByCode(@PathVariable String code) {
        Optional<Product> product = productRepository.findByCode(code);
        return product.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create Product", description = "Create a new product")
    public Product createProduct(@Valid @RequestBody Product product) {
        product.setRegisterDate(LocalDate.now());
        product.setState(true);

        if (product.getCode() == null || product.getCode().trim().isEmpty()) {
            Optional<Product> lastProduct = productRepository.findTopByCodeStartingWithOrderByCodeDesc("P");
            int nextNumber = 1;
            if (lastProduct.isPresent()) {
                String lastCode = lastProduct.get().getCode();
                try {
                    int lastNum = Integer.parseInt(lastCode.substring(1));
                    nextNumber = lastNum + 1;
                } catch (NumberFormatException e) {
                    // Seguir con 1
                }
            }
            String generatedCode = String.format("P%03d", nextNumber);
            product.setCode(generatedCode);
        }

        return productService.save(product);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Product", description = "Update an existing product by ID")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id, @Valid @RequestBody Product productDetails) {
        Optional<Product> optionalProduct = productService.getById(id);
        if (optionalProduct.isPresent()) {
            Product existingProduct = optionalProduct.get();
            existingProduct.setProductName(productDetails.getProductName());
            existingProduct.setProductCategory(productDetails.getProductCategory());
            existingProduct.setProductDescription(productDetails.getProductDescription());
            existingProduct.setPrice(productDetails.getPrice());
            existingProduct.setProductSize(productDetails.getProductSize());
            existingProduct.setAwards(productDetails.getAwards());
            existingProduct.setVintageYear(productDetails.getVintageYear());
            existingProduct.setStock(productDetails.getStock());
            return ResponseEntity.ok(productService.save(existingProduct));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/delete/{id}")
    @Operation(summary = "Delete Product (Logical)", description = "Mark a product as inactive instead of deleting it")
    public ResponseEntity<Product> deleteLogicalProduct(@PathVariable Integer id) {
        Product prod = productService.deleteLogical(id);
        return ResponseEntity.ok(prod);
    }

    @PatchMapping("/restore/{id}")
    @Operation(summary = "Restore Product", description = "Restore a logically deleted product")
    public ResponseEntity<Product> restoreLogicalProduct(@PathVariable Integer id) {
        Product prod = productService.restoreLogical(id);
        return ResponseEntity.ok(prod);
    }

    @GetMapping("/search")
    @Operation(summary = "Search Products", 
               description = "Search products by name and/or category. " +
                           "You can search by name, category, or both. " +
                           "The search is case-insensitive and will return partial matches. " +
                           "Example: /api/products/search?name=merlot&category=tinto")
    public List<Product> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {
        
        if (name != null && category != null) {
            return productService.searchByNameOrCategory(name, category);
        } else if (name != null) {
            return productService.searchByName(name);
        } else if (category != null) {
            return productService.searchByCategory(category);
        }
        return productService.getAll();
    }

    @GetMapping("/search/name/{name}")
    @Operation(summary = "Search Products by Name", 
               description = "Search for products that contain the given name in their product name. " +
                           "The search is case-insensitive and will return partial matches. " +
                           "Example: /api/products/search/name/merlot will match 'Merlot' and 'Merlot Reserve'")
    public List<Product> searchProductsByName(@PathVariable String name) {
        return productService.searchByName(name);
    }

    @GetMapping("/search/category/{category}")
    @Operation(summary = "Search Products by Category", 
               description = "Search for products that match the given category. " +
                           "The search is case-insensitive and will return partial matches. " +
                           "Example: /api/products/search/category/tinto will match 'Tinto' and 'Vino Tinto'")
    public List<Product> searchProductsByCategory(@PathVariable String category) {
        return productService.searchByCategory(category);
    }
}