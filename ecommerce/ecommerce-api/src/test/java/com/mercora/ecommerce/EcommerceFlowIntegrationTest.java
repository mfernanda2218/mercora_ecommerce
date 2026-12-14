package com.mercora.ecommerce;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mercora.ecommerce.categories.entity.Category;
import com.mercora.ecommerce.categories.repository.CategoryRepository;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.repository.ProductRepository;
import com.mercora.ecommerce.users.entity.Role;
import com.mercora.ecommerce.users.entity.User;
import com.mercora.ecommerce.users.repository.RoleRepository;
import com.mercora.ecommerce.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class EcommerceFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Product product;

    @BeforeEach
    void setUp() {
        Category category = categoryRepository.save(Category.builder()
                .name("Cat-" + UUID.randomUUID())
                .description("Categoria de teste")
                .build());

        product = productRepository.save(Product.builder()
                .category(category)
                .name("Produto Teste " + UUID.randomUUID())
                .description("Descrição de teste")
                .price(new BigDecimal("100.00"))
                .stock(10)
                .active(true)
                .build());
    }

    private String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@test.com";
    }

    private void registerUser(String email, String password) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("firstName", "Maria");
                            put("lastName", "Silva");
                            put("email", email);
                            put("password", password);
                        }})))
                .andExpect(status().isOk());
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("email", email);
                            put("password", password);
                        }})))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }

    private UUID createAddress(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("street", "Av. Paulista");
                            put("number", "1000");
                            put("neighborhood", "Bela Vista");
                            put("city", "São Paulo");
                            put("state", "SP");
                            put("zipCode", "01310-100");
                        }})))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(body.get("id").asText());
    }

    private void addToCart(String token, int quantity) throws Exception {
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("productId", product.getId().toString());
                            put("quantity", quantity);
                        }})))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCompletePurchaseFlowFromRegisterToPaidOrder() throws Exception {
        String email = uniqueEmail();
        String password = "senha123";
        registerUser(email, password);
        String token = loginAndGetToken(email, password);

        UUID addressId = createAddress(token);
        addToCart(token, 2);

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("addressId", addressId.toString());
                            put("shippingMethod", "STANDARD");
                            put("paymentMethod", "PIX");
                        }})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.payment.status").value("APPROVED"))
                .andExpect(jsonPath("$.items[0].productName").exists())
                .andReturn();

        JsonNode order = objectMapper.readTree(orderResult.getResponse().getContentAsString());
        assertThat(order.get("total").decimalValue()).isGreaterThan(java.math.BigDecimal.ZERO);

        // Estoque deve ter sido reduzido em 2 unidades
        Product refreshed = productRepository.findById(product.getId()).orElseThrow();
        assertThat(refreshed.getStock()).isEqualTo(8);

        // Pedido deve aparecer na listagem do usuário
        mockMvc.perform(get("/api/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PAID"))
                .andExpect(jsonPath("$[0].id").value(order.get("id").asText()));
    }

    @Test
    void shouldRejectOrderWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldForbidAdminEndpointForCustomer() throws Exception {
        String email = uniqueEmail();
        String password = "senha123";
        registerUser(email, password);
        String token = loginAndGetToken(email, password);

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminToAccessDashboard() throws Exception {
        String email = uniqueEmail();
        String password = "senha123";
        registerUser(email, password);

        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();
        User user = userRepository.findByEmail(email).orElseThrow();
        Set<Role> roles = new HashSet<>(user.getRoles());
        roles.add(adminRole);
        user.setRoles(roles);
        userRepository.save(user);

        String token = loginAndGetToken(email, password);

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldFailLoginWithWrongPassword() throws Exception {
        String email = uniqueEmail();
        registerUser(email, "senha123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
                            put("email", email);
                            put("password", "errada");
                        }})))
                .andExpect(status().isUnauthorized());
    }
}
