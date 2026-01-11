package com.engagement.controller;

import com.engagement.dto.request.CreateOrderRequest;
import com.engagement.dto.response.OrderResponse;
import com.engagement.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Order management controller.
 * 
 * Endpoints:
 * - GET  /api/orders             - List current user's orders (EMPLOYEE)
 * - GET  /api/orders/all         - List all orders (ADMIN)
 * - GET  /api/orders/{id}        - Get order details (owner or ADMIN)
 * - POST /api/orders             - Place new order (EMPLOYEE)
 * - POST /api/orders/{id}/approve - Approve order (ADMIN)
 * - POST /api/orders/{id}/ship    - Mark as shipped (ADMIN)
 * - POST /api/orders/{id}/deliver - Mark as delivered (ADMIN)
 * - POST /api/orders/{id}/cancel  - Cancel order (ADMIN)
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * Get current user's orders.
     * 
     * GET /api/orders
     * Role: EMPLOYEE or ADMIN (gets own orders)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public List<OrderResponse> getMyOrders(@AuthenticationPrincipal Long userId) {
        return orderService.getOrdersByUser(userId);
    }
    
    /**
     * Get all orders (admin view).
     * 
     * GET /api/orders/all
     * GET /api/orders/all?status=PENDING
     * Role: ADMIN only
     * 
     * @param status Optional filter by order status
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> getAllOrders(
            @RequestParam(required = false) String status) {
        return orderService.getAllOrders(status);
    }
    
    /**
     * Get single order details.
     * 
     * GET /api/orders/{id}
     * Role: Order owner OR ADMIN
     * 
     * ADMIN can view any order.
     * EMPLOYEE can only view their own orders.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurityService.isOrderOwner(#id, #userId)")
    public OrderResponse getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        return orderService.getOrderById(id, userId);
    }
    
    /**
     * Place a new order.
     * 
     * POST /api/orders
     * Role: EMPLOYEE only
     * 
     * Request body:
     * {
     *   "items": [
     *     { "rewardId": 1, "quantity": 2 },
     *     { "rewardId": 5, "quantity": 1 }
     *   ]
     * }
     */
    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.createOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Approve a pending order.
     * 
     * POST /api/orders/{id}/approve
     * Role: ADMIN only
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse approveOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long adminId) {
        return orderService.approveOrder(id, adminId);
    }
    
    /**
     * Mark order as shipped.
     * 
     * POST /api/orders/{id}/ship
     * Role: ADMIN only
     */
    @PostMapping("/{id}/ship")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse shipOrder(@PathVariable Long id) {
        return orderService.shipOrder(id);
    }
    
    /**
     * Mark order as delivered.
     * 
     * POST /api/orders/{id}/deliver
     * Role: ADMIN only
     */
    @PostMapping("/{id}/deliver")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse deliverOrder(@PathVariable Long id) {
        return orderService.deliverOrder(id);
    }
    
    /**
     * Cancel an order.
     * 
     * POST /api/orders/{id}/cancel?reason=Out of stock
     * Role: ADMIN only
     * 
     * Refunds points and restores stock.
     * Only PENDING or APPROVED orders can be cancelled.
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long adminId,
            @RequestParam String reason) {
        return orderService.cancelOrder(id, adminId, reason);
    }
}
