package com.mercora.ecommerce.config;

import com.mercora.ecommerce.addresses.entity.Address;
import com.mercora.ecommerce.addresses.repository.AddressRepository;
import com.mercora.ecommerce.categories.entity.Category;
import com.mercora.ecommerce.categories.repository.CategoryRepository;
import com.mercora.ecommerce.checkout.service.ShippingService;
import com.mercora.ecommerce.orders.entity.Order;
import com.mercora.ecommerce.orders.entity.OrderItem;
import com.mercora.ecommerce.orders.entity.OrderStatus;
import com.mercora.ecommerce.orders.repository.OrderRepository;
import com.mercora.ecommerce.payments.entity.Payment;
import com.mercora.ecommerce.payments.entity.PaymentMethod;
import com.mercora.ecommerce.payments.entity.PaymentStatus;
import com.mercora.ecommerce.payments.repository.PaymentRepository;
import com.mercora.ecommerce.products.entity.Product;
import com.mercora.ecommerce.products.entity.ProductImage;
import com.mercora.ecommerce.products.repository.ProductRepository;
import com.mercora.ecommerce.users.entity.Role;
import com.mercora.ecommerce.users.entity.User;
import com.mercora.ecommerce.users.repository.RoleRepository;
import com.mercora.ecommerce.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Popula o banco com dados fictícios da loja Mercora (estilo vintage moderno).
 *
 * <p>Idempotente: se o e-mail marcador do admin já existir, a execução é
 * ignorada — dados criados manualmente nunca são sobrescritos.</p>
 *
 * <p>Os pedidos históricos são persistidos diretamente via repositories,
 * sem passar pelo fluxo de checkout, portanto não alteram estoque nem
 * carrinhos. O estoque dos produtos reflete apenas os valores finais
 * desejados para demonstração.</p>
 *
 * <p>Ative/desative via propriedade {@code mercora.seed.enabled}
 * (padrão: true).</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "mercora.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final String SEED_ADMIN_EMAIL = "admin@mercora.com";
    private static final String DEMO_PASSWORD = "mercora123";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AddressRepository addressRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(SEED_ADMIN_EMAIL)) {
            log.info("Seed de demonstração já executada ({} encontrado). Nada a fazer.", SEED_ADMIN_EMAIL);
            return;
        }

        log.info("Iniciando seed de demonstração Mercora...");

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER").orElseThrow();
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow();

        User admin = createUser("Admin", "Mercora", SEED_ADMIN_EMAIL, Set.of(adminRole));

        List<User> customers = new ArrayList<>();
        String[][] customerData = {
                {"Ana", "Souza", "ana.souza@mercora.com"},
                {"Bruno", "Lima", "bruno.lima@mercora.com"},
                {"Carla", "Mendes", "carla.mendes@mercora.com"},
                {"Diego", "Ferreira", "diego.ferreira@mercora.com"},
                {"Elisa", "Rocha", "elisa.rocha@mercora.com"},
                {"Felipe", "Alves", "felipe.alves@mercora.com"},
                {"Gabriela", "Pinto", "gabriela.pinto@mercora.com"},
                {"Henrique", "Cardoso", "henrique.cardoso@mercora.com"},
        };
        for (String[] data : customerData) {
            customers.add(createUser(data[0], data[1], data[2], Set.of(customerRole)));
        }

        Map<String, List<Address>> addressesByUser = seedAddresses(customers);

        Map<String, Category> categories = seedCategories();
        List<Product> products = seedProducts(categories);

        seedOrders(customers, addressesByUser, products);

        log.info("Seed de demonstração concluída: {} usuários, {} categorias, {} produtos, {} pedidos.",
                1 + customers.size(), categories.size(), products.size(), orderRepository.count());
    }

    private User createUser(String firstName, String lastName, String email, Set<Role> roles) {
        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(DEMO_PASSWORD))
                .roles(roles)
                .active(true)
                .build();
        return userRepository.save(user);
    }

    private Map<String, List<Address>> seedAddresses(List<User> customers) {
        String[][][] addressData = {
                // por cliente: rua, número, bairro, cidade, UF, CEP
                {{"Rua Augusta", "1200", "Consolação", "São Paulo", "SP", "01304-001"},
                 {"Av. Paulista", "900", "Bela Vista", "São Paulo", "SP", "01310-100"}},
                {{"Rua Oscar Freire", "450", "Jardins", "São Paulo", "SP", "01426-001"}},
                {{"Rua da Consolação", "2300", "Centro", "Rio de Janeiro", "RJ", "20020-010"},
                 {"Av. Atlântica", "500", "Copacabana", "Rio de Janeiro", "RJ", "22010-000"}},
                {{"Av. Afonso Pena", "1500", "Centro", "Belo Horizonte", "MG", "30130-010"}},
                {{"Rua XV de Novembro", "800", "Centro", "Curitiba", "PR", "80020-310"},
                 {"Rua XV de Novembro", "1200", "Centro", "Curitiba", "PR", "80020-310"}},
                {{"Av. Boa Viagem", "3000", "Boa Viagem", "Recife", "PE", "51011-000"}},
                {{"Rua dos Andradas", "100", "Centro Histórico", "Salvador", "BA", "40020-000"}},
                {{"Rua Sete de Setembro", "500", "Centro", "Porto Alegre", "RS", "90010-140"},
                 {"Rua Voluntários da Pátria", "1500", "Santana", "Porto Alegre", "RS", "90610-000"}},
        };

        Map<String, List<Address>> result = new java.util.HashMap<>();
        for (int i = 0; i < customers.size(); i++) {
            User user = customers.get(i);
            List<Address> addresses = new ArrayList<>();
            for (String[] data : addressData[i]) {
                addresses.add(addressRepository.save(Address.builder()
                        .user(user)
                        .street(data[0])
                        .number(data[1])
                        .neighborhood(data[2])
                        .city(data[3])
                        .state(data[4])
                        .zipCode(data[5])
                        .country("Brasil")
                        .build()));
            }
            result.put(user.getEmail(), addresses);
        }
        return result;
    }

    private Map<String, Category> seedCategories() {
        String[][] data = {
                {"Decoração", "Peças e objetos para compor e renovar ambientes"},
                {"Acessórios", "Bolsas, cintos, óculos e itens de uso pessoal"},
                {"Papelaria", "Cadernos, canetas, planners e miudezas de escritório"},
                {"Mesa & Cozinha", "Utensílios, louças e itens para o dia a dia na mesa"},
        };
        Map<String, Category> map = new java.util.LinkedHashMap<>();
        for (String[] d : data) {
            Category category = categoryRepository.save(Category.builder()
                    .name(d[0])
                    .description(d[1])
                    .build());
            map.put(d[0], category);
        }
        return map;
    }

    private List<Product> seedProducts(Map<String, Category> categories) {
        // nome, categoria, preço, estoque, ativo
        String[][] data = {
                // Decoração
                {"Vaso Cerâmica Artesanal Terracota", "Decoração", "189.90", "24", "true"},
                {"Espelho Redondo Dourado Vintage", "Decoração", "259.90", "12", "true"},
                {"Kit Quadros Retrô 3 Peças", "Decoração", "149.90", "8", "true"},
                {"Candelabro Metal Envelhecido", "Decoração", "219.90", "15", "true"},
                {"Tapete Boho Algodão Cru", "Decoração", "329.90", "6", "true"},
                {"Lanterna Metal Vintage de Mesa", "Decoração", "99.90", "0", "true"},
                // Acessórios
                {"Bolsa de Couro Legitimo Caramelo", "Acessórios", "249.90", "18", "true"},
                {"Cinto de Couro Fivela Vintage", "Acessórios", "129.90", "30", "true"},
                {"Óculos de Sol Acetato Marrom", "Acessórios", "159.90", "22", "true"},
                {"Lenço de Seda Estampa Floral", "Acessórios", "79.90", "0", "false"},
                {"Chapéu de Palha Fino", "Acessórios", "139.90", "11", "true"},
                {"Carteira de Couro Slim", "Acessórios", "119.90", "25", "true"},
                // Papelaria
                {"Caderno Pautado A5 Capa Couro", "Papelaria", "54.90", "40", "true"},
                {"Caneta Tinteiro Vintage", "Papelaria", "39.90", "55", "true"},
                {"Planner 2026 Capa Couro", "Papelaria", "89.90", "20", "true"},
                {"Kit Post-its Retrô 3 Cores", "Papelaria", "24.90", "60", "true"},
                {"Lapiseira Metal Art Déco", "Papelaria", "34.90", "0", "true"},
                {"Agenda 2024 Edição Limitada", "Papelaria", "69.90", "5", "false"},
                // Mesa & Cozinha
                {"Jogo de Xícaras Porcelana 6 Peças", "Mesa & Cozinha", "189.90", "14", "true"},
                {"Prato Raso Cerâmica Rústica", "Mesa & Cozinha", "69.90", "35", "true"},
                {"Bandeja de Madeira Reclaimed", "Mesa & Cozinha", "149.90", "9", "true"},
                {"Açucareiro de Cobre Vintage", "Mesa & Cozinha", "89.90", "7", "true"},
                {"Copo de Vidro Canela 6 Peças", "Mesa & Cozinha", "59.90", "28", "true"},
                {"Panela de Ferro Fundido 24cm", "Mesa & Cozinha", "279.90", "16", "true"},
        };

        List<Product> products = new ArrayList<>();
        for (String[] d : data) {
            Product product = Product.builder()
                    .category(categories.get(d[1]))
                    .name(d[0])
                    .description("Peça selecionada da coleção vintage da Mercora. " + d[0] + ".")
                    .price(new BigDecimal(d[2]))
                    .stock(Integer.parseInt(d[3]))
                    .active(Boolean.parseBoolean(d[4]))
                    .build();

            product.getImages().add(ProductImage.builder()
                    .product(product)
                    .url("https://via.placeholder.com/600x400/EDE6D6/713B3B?text="
                            + java.net.URLEncoder.encode(d[0], java.nio.charset.StandardCharsets.UTF_8))
                    .isMain(true)
                    .build());

            products.add(productRepository.save(product));
        }
        return products;
    }

    private void seedOrders(List<User> customers, Map<String, List<Address>> addressesByUser,
                            List<Product> products) {
        // status do pedido -> status do pagamento
        Object[][] specs = {
                // {clienteIdx, diasAtras, statusPedido, metodoPagamento, qtdItens}
                {0, 70, OrderStatus.DELIVERED, PaymentMethod.CREDIT_CARD, 2},
                {1, 62, OrderStatus.DELIVERED, PaymentMethod.PIX, 3},
                {2, 55, OrderStatus.DELIVERED, PaymentMethod.BOLETO, 1},
                {3, 48, OrderStatus.DELIVERED, PaymentMethod.PIX, 2},
                {4, 40, OrderStatus.SHIPPED, PaymentMethod.CREDIT_CARD, 2},
                {5, 33, OrderStatus.SHIPPED, PaymentMethod.PIX, 1},
                {6, 26, OrderStatus.PROCESSING, PaymentMethod.CREDIT_CARD, 2},
                {7, 20, OrderStatus.PROCESSING, PaymentMethod.BOLETO, 1},
                {0, 15, OrderStatus.PAID, PaymentMethod.PIX, 2},
                {2, 10, OrderStatus.PAID, PaymentMethod.CREDIT_CARD, 3},
                {3, 5, OrderStatus.PENDING, PaymentMethod.PIX, 1},
                {5, 3, OrderStatus.PAYMENT_FAILED, PaymentMethod.CREDIT_CARD, 2},
                {1, 2, OrderStatus.CANCELLED, PaymentMethod.BOLETO, 1},
                {4, 1, OrderStatus.REFUNDED, PaymentMethod.PIX, 2},
                {6, 0, OrderStatus.DELIVERED, PaymentMethod.CREDIT_CARD, 3},
        };

        int seq = 0;

        for (Object[] spec : specs) {
            int customerIdx = (Integer) spec[0];
            int daysAgo = (Integer) spec[1];
            OrderStatus orderStatus = (OrderStatus) spec[2];
            PaymentMethod method = (PaymentMethod) spec[3];
            int itemCount = (Integer) spec[4];

            User customer = customers.get(customerIdx);
            List<Address> addresses = addressesByUser.get(customer.getEmail());
            Address address = addresses.get(seq % addresses.size());

            List<Product> activeProducts = products.stream().filter(Product::getActive).toList();
            List<OrderItem> items = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;

            for (int i = 0; i < itemCount; i++) {
                Product product = activeProducts.get((seq * 3 + i * 5) % activeProducts.size());
                int quantity = 1 + ((seq + i) % 2);
                BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));

                items.add(OrderItem.builder()
                        .product(product)
                        .productName(product.getName())
                        .unitPrice(product.getPrice())
                        .quantity(quantity)
                        .subtotal(itemSubtotal)
                        .build());
                subtotal = subtotal.add(itemSubtotal);
            }

            Shipping shipping = resolveShipping(subtotal, address);
            BigDecimal total = subtotal.add(shipping.cost);

            LocalDateTime createdAt = LocalDateTime.now().minusDays(daysAgo).minusHours(seq * 3L);

            Order order = Order.builder()
                    .user(customer)
                    .address(address)
                    .status(orderStatus)
                    .shippingMethod(shipping.method)
                    .shippingName(shipping.name)
                    .subtotal(subtotal.setScale(2, RoundingMode.HALF_UP))
                    .shippingCost(shipping.cost)
                    .total(total.setScale(2, RoundingMode.HALF_UP))
                    .items(items)
                    .createdAt(createdAt)
                    .updatedAt(createdAt.plusHours(6))
                    .build();

            items.forEach(item -> item.setOrder(order));
            Order savedOrder = orderRepository.save(order);

            paymentRepository.save(Payment.builder()
                    .order(savedOrder)
                    .method(method)
                    .status(mapPaymentStatus(orderStatus))
                    .amount(savedOrder.getTotal())
                    .transactionId("SEED-TXN-" + String.format("%03d", seq))
                    .createdAt(createdAt.plusMinutes(10))
                    .build());

            seq++;
        }
    }

    private PaymentStatus mapPaymentStatus(OrderStatus status) {
        return switch (status) {
            case PENDING -> PaymentStatus.PENDING;
            case PAYMENT_FAILED -> PaymentStatus.DECLINED;
            case CANCELLED, REFUNDED -> PaymentStatus.REFUNDED;
            default -> PaymentStatus.APPROVED;
        };
    }

    private Shipping resolveShipping(BigDecimal subtotal, Address address) {
        // Replica a regra do ShippingService: frete grátis acima de R$ 300
        // e acréscimo regional fora das capitais atendidas.
        boolean freeShipping = subtotal.compareTo(new BigDecimal("300.00")) >= 0;
        boolean distant = address.getState() != null
                && !List.of("SP", "RJ", "MG", "PR", "SC", "RS").contains(address.getState().toUpperCase());
        BigDecimal surcharge = distant ? new BigDecimal("8.00") : BigDecimal.ZERO;

        return switch ((int) (subtotal.longValue() % 3)) {
            case 0 -> new Shipping(ShippingService.METHOD_STANDARD, "Entrega Padrão (PAC)",
                    (freeShipping ? BigDecimal.ZERO : new BigDecimal("15.00")).add(surcharge));
            case 1 -> new Shipping(ShippingService.METHOD_EXPRESS, "Entrega Expressa (SEDEX)",
                    (freeShipping ? new BigDecimal("19.00") : new BigDecimal("32.00")).add(surcharge));
            default -> new Shipping(ShippingService.METHOD_PICKUP, "Retirada na Loja", BigDecimal.ZERO);
        };
    }

    private record Shipping(String method, String name, BigDecimal cost) {
    }
}
