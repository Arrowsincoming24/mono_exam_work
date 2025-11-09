package com.bank.fdsimulator.controller;

import com.bank.fdsimulator.entity.FdProduct;
import com.bank.fdsimulator.entity.User;
import com.bank.fdsimulator.service.AuditService;
import com.bank.fdsimulator.service.FdProductService;
import com.bank.fdsimulator.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class ProductCreationController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductCreationController.class);
    
    @Autowired
    private FdProductService productService;
    
    @Autowired
    private AuditService auditService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping(value = "/product-create")
    public ResponseEntity<?> createProduct(@RequestBody Map<String, Object> productData, 
                                          Authentication authentication, 
                                          HttpServletRequest request) {
        logger.info("POST /api/admin/product-create called");
        try {
            // Create product object
            FdProduct product = new FdProduct();
            product.setProductCode((String) productData.get("productCode"));
            product.setProductName((String) productData.get("productName"));
            product.setDescription((String) productData.get("description"));
            product.setCurrency((String) productData.get("currency"));
            product.setMinAmount(new java.math.BigDecimal(productData.get("minAmount").toString()));
            product.setMaxAmount(new java.math.BigDecimal(productData.get("maxAmount").toString()));
            product.setMinTenureMonths(Integer.parseInt(productData.get("minTenureMonths").toString()));
            product.setMaxTenureMonths(Integer.parseInt(productData.get("maxTenureMonths").toString()));
            product.setInterestRate(new java.math.BigDecimal(productData.get("interestRate").toString()));
            product.setIsActive(Boolean.parseBoolean(productData.get("isActive").toString()));
            
            // Set status if provided
            if (productData.containsKey("status")) {
                String statusStr = (String) productData.get("status");
                product.setStatus(FdProduct.ProductStatus.valueOf(statusStr));
            }
            
            FdProduct createdProduct = productService.createProduct(product);
            
            // Log audit if authentication is available
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User currentUser = (User) authentication.getPrincipal();
                auditService.logUserAction(currentUser, "PRODUCT_CREATED", "FdProduct", 
                                           createdProduct.getId(), request);
            }
            
            logger.info("Product created successfully: ID={}", createdProduct.getId());
            return ResponseEntity.ok(createdProduct);
        } catch (Exception e) {
            logger.error("Error creating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping(value = "/product-update/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id,
                                          @RequestBody Map<String, Object> productData,
                                          Authentication authentication,
                                          HttpServletRequest request) {
        logger.info("PUT /api/admin/product-update/{} called", id);
        try {
            FdProduct product = productService.getProductById(id);
            
            if (productData.containsKey("productName")) {
                product.setProductName((String) productData.get("productName"));
            }
            if (productData.containsKey("description")) {
                product.setDescription((String) productData.get("description"));
            }
            if (productData.containsKey("minAmount")) {
                product.setMinAmount(new java.math.BigDecimal(productData.get("minAmount").toString()));
            }
            if (productData.containsKey("maxAmount")) {
                product.setMaxAmount(new java.math.BigDecimal(productData.get("maxAmount").toString()));
            }
            if (productData.containsKey("minTenureMonths")) {
                product.setMinTenureMonths(Integer.parseInt(productData.get("minTenureMonths").toString()));
            }
            if (productData.containsKey("maxTenureMonths")) {
                product.setMaxTenureMonths(Integer.parseInt(productData.get("maxTenureMonths").toString()));
            }
            if (productData.containsKey("interestRate")) {
                product.setInterestRate(new java.math.BigDecimal(productData.get("interestRate").toString()));
            }
            if (productData.containsKey("isActive")) {
                product.setIsActive(Boolean.parseBoolean(productData.get("isActive").toString()));
            }
            
            FdProduct updatedProduct = productService.updateProduct(id, product);
            
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User currentUser = (User) authentication.getPrincipal();
                auditService.logUserAction(currentUser, "PRODUCT_UPDATED", "FdProduct", id, request);
            }
            
            logger.info("Product updated successfully: ID={}", id);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            logger.error("Error updating product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping(value = "/product-delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id,
                                          Authentication authentication,
                                          HttpServletRequest request) {
        logger.info("DELETE /api/admin/product-delete/{} called", id);
        try {
            productService.deleteProduct(id);
            
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User currentUser = (User) authentication.getPrincipal();
                auditService.logUserAction(currentUser, "PRODUCT_DELETED", "FdProduct", id, request);
            }
            
            logger.info("Product deleted successfully: ID={}", id);
            return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
        } catch (Exception e) {
            logger.error("Error deleting product: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping(value = "/user-create")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> userData,
                                       Authentication authentication,
                                       HttpServletRequest request) {
        logger.info("POST /api/admin/user-create called");
        try {
            User user = new User();
            user.setUsername((String) userData.get("username"));
            user.setEmail((String) userData.get("email"));
            user.setPhoneNumber((String) userData.get("phoneNumber"));
            user.setPassword((String) userData.get("password"));
            
            if (userData.containsKey("role")) {
                String roleStr = (String) userData.get("role");
                user.setRole(com.bank.fdsimulator.entity.Role.valueOf(roleStr));
            } else {
                user.setRole(com.bank.fdsimulator.entity.Role.CUSTOMER);
            }
            
            User createdUser = userService.createUser(user, passwordEncoder);
            
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User currentUser = (User) authentication.getPrincipal();
                auditService.logUserAction(currentUser, "USER_CREATED", "User", 
                                           createdUser.getId(), request);
            }
            
            logger.info("User created successfully: ID={}", createdUser.getId());
            return ResponseEntity.ok(createdUser);
        } catch (Exception e) {
            logger.error("Error creating user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping(value = "/user-update/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                       @RequestBody Map<String, Object> userData,
                                       Authentication authentication,
                                       HttpServletRequest request) {
        logger.info("PUT /api/admin/user-update/{} called", id);
        try {
            User user = userService.findById(id);
            
            if (userData.containsKey("username")) {
                user.setUsername((String) userData.get("username"));
            }
            if (userData.containsKey("email")) {
                user.setEmail((String) userData.get("email"));
            }
            if (userData.containsKey("phoneNumber")) {
                user.setPhoneNumber((String) userData.get("phoneNumber"));
            }
            if (userData.containsKey("password") && userData.get("password") != null && !userData.get("password").toString().isEmpty()) {
                user.setPassword((String) userData.get("password"));
            }
            if (userData.containsKey("role")) {
                String roleStr = (String) userData.get("role");
                user.setRole(com.bank.fdsimulator.entity.Role.valueOf(roleStr));
            }
            
            User updatedUser = userService.updateUser(user);
            
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User currentUser = (User) authentication.getPrincipal();
                auditService.logUserAction(currentUser, "USER_UPDATED", "User", id, request);
            }
            
            logger.info("User updated successfully: ID={}", id);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            logger.error("Error updating user: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
