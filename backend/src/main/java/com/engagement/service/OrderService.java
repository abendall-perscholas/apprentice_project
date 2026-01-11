package com.engagement.service;

import com.engagement.dto.request.CreateOrderRequest;
import com.engagement.dto.request.OrderItemRequest;
import com.engagement.dto.response.OrderResponse;
import com.engagement.exception.*;
import com.engagement.model.entity.Order;
import com.engagement.model.entity.OrderItem;
import com.engagement.model.entity.Reward;
import com.engagement.model.entity.User;
import com.engagement.model.enums.OrderStatus;
import com.engagement.repository.OrderRepository;
import com.engagement.repository.RewardRepository;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for Order operations.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.3: Service Layer
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This service demonstrates several important patterns:
 * 
 * 1. Validation-First Pattern (CRITICAL - See createOrder method)
 *    - ALWAYS validate ALL inputs BEFORE modifying ANY state
 *    - Prevents partial updates on validation failure
 *    - Two-phase approach: Validate → Then Mutate
 * 
 * 2. Transaction Coordination (Lesson 309.3)
 *    - Order creation spans multiple entities (Order, OrderItems, Rewards, Points)
 *    - @Transactional ensures all-or-nothing behavior
 *    - If any step fails, entire transaction rolls back
 * 
 * 3. Service-to-Service Coordination (Lesson 309.3)
 *    - OrderService delegates to PointsService for ledger management
 *    - Each service owns its domain logic
 *    - OrderService is the "coordinator" for order workflow
 * 
 * 4. State Machine Pattern (Lesson 309.3)
 *    - Orders have lifecycle: PENDING → APPROVED → SHIPPED → DELIVERED
 *    - Or: PENDING → CANCELLED (with refund)
 *    - State transitions are validated in service methods
 * 
 * @see OrderResponse
 * @see CreateOrderRequest
 * @see PointsService for points deduction/refund logic
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RewardRepository rewardRepository;
    private final PointsService pointsService;
    
    /**
     * Create a new order.
     * 
     * ═══════════════════════════════════════════════════════════════════════════
     * INSTRUCTOR NOTE: This method demonstrates the VALIDATION-FIRST pattern.
     * 
     * Anti-pattern (DON'T DO THIS):
     *   for each item:
     *     reduce stock     ← State modified!
     *     add to total
     *   if (not enough points):
     *     throw exception  ← Stock already reduced! Transaction rolls back,
     *                        but logic is confusing and error-prone.
     * 
     * Correct pattern (WHAT WE DO):
     *   Phase 1 - Validate everything first (no state changes)
     *   Phase 2 - Only then modify state (all validations passed)
     * ═══════════════════════════════════════════════════════════════════════════
     * 
     * @param userId User placing the order
     * @param request Order details with items
     * @return Created order
     * @throws InsufficientPointsException if user can't afford order
     * @throws RewardUnavailableException if a reward is not available
     * @throws InsufficientStockException if not enough stock
     */
    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        log.info("Creating order for user {} with {} items", userId, request.items().size());
        
        User user = findUserOrThrow(userId);
        
        // ========== PHASE 1: VALIDATION (no state changes) ==========
        // Best Practice: Always validate ALL inputs before modifying any state.
        // This ensures we fail fast and don't leave partial changes.
        
        int totalPoints = 0;
        List<Reward> rewards = new ArrayList<>();
        
        for (OrderItemRequest itemRequest : request.items()) {
            Reward reward = rewardRepository.findById(itemRequest.rewardId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reward", itemRequest.rewardId()));
            
            // Validate availability
            if (!reward.isAvailable()) {
                throw new RewardUnavailableException(reward.getName());
            }
            if (reward.getQuantity() < itemRequest.quantity()) {
                throw new InsufficientStockException(reward.getName(), reward.getQuantity());
            }
            
            rewards.add(reward);
            totalPoints += reward.getPointCost() * itemRequest.quantity();
        }
        
        // Validate user can afford order BEFORE any modifications
        if (user.getPointsBalance() < totalPoints) {
            throw new InsufficientPointsException(user.getPointsBalance(), totalPoints);
        }
        
        // ========== PHASE 2: MUTATION (all validations passed) ==========
        // Now safe to modify state since all validations passed.
        
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setItems(new ArrayList<>());
        order.setTotalPoints(totalPoints);
        
        // Create order items and reduce stock
        for (int i = 0; i < request.items().size(); i++) {
            OrderItemRequest itemRequest = request.items().get(i);
            Reward reward = rewards.get(i);
            
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .reward(reward)
                    .quantity(itemRequest.quantity())
                    .pointsEach(reward.getPointCost())
                    .build();
            
            order.getItems().add(item);
            reward.setQuantity(reward.getQuantity() - itemRequest.quantity());
        }
        
        // Save order first to get ID
        Order saved = orderRepository.save(order);
        
        // Deduct points (creates ledger entry)
        pointsService.deductPointsForOrder(userId, totalPoints, saved.getId());
        
        log.info("Created order {} for {} points", saved.getId(), totalPoints);
        return OrderResponse.from(saved);
    }
    
    /**
     * Get orders for a specific user.
     */
    public List<OrderResponse> getOrdersByUser(Long userId) {
        log.debug("Fetching orders for user {}", userId);
        
        // Verify user exists
        findUserOrThrow(userId);
        
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }
    
    /**
     * Get all orders (admin view).
     * 
     * @param status Optional filter by status
     */
    public List<OrderResponse> getAllOrders(String status) {
        log.debug("Fetching all orders, status filter: {}", status);
        
        List<Order> orders;
        if (status != null && !status.isBlank()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                orders = orderRepository.findByStatusOrderByCreatedAtDesc(orderStatus);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid order status: " + status);
            }
        } else {
            orders = orderRepository.findAll();
        }
        
        return orders.stream()
                .map(OrderResponse::from)
                .toList();
    }
    
    /**
     * Get single order by ID.
     * 
     * @param orderId Order to retrieve
     * @param requestingUserId User making the request (for authorization)
     * @throws ResourceNotFoundException if order doesn't exist
     */
    public OrderResponse getOrderById(Long orderId, Long requestingUserId) {
        log.debug("Fetching order {} for user {}", orderId, requestingUserId);
        
        Order order = findOrderOrThrow(orderId);
        
        // Authorization is handled at controller level with @PreAuthorize
        // This method just validates order exists
        
        return OrderResponse.from(order);
    }
    
    /**
     * Approve a pending order.
     * 
     * Admin only.
     * 
     * @throws InvalidOrderStateException if order is not pending
     */
    @Transactional
    public OrderResponse approveOrder(Long orderId, Long adminId) {
        log.info("Approving order {} by admin {}", orderId, adminId);
        
        Order order = findOrderOrThrow(orderId);
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidOrderStateException(
                    "Cannot approve order in state: " + order.getStatus()
            );
        }
        
        order.setStatus(OrderStatus.APPROVED);
        
        log.info("Approved order {}", orderId);
        return OrderResponse.from(order);
    }
    
    /**
     * Mark order as shipped.
     * 
     * Admin only.
     */
    @Transactional
    public OrderResponse shipOrder(Long orderId) {
        log.info("Shipping order {}", orderId);
        
        Order order = findOrderOrThrow(orderId);
        
        if (order.getStatus() != OrderStatus.APPROVED) {
            throw new InvalidOrderStateException(
                    "Cannot ship order in state: " + order.getStatus()
            );
        }
        
        order.setStatus(OrderStatus.SHIPPED);
        
        log.info("Shipped order {}", orderId);
        return OrderResponse.from(order);
    }
    
    /**
     * Mark order as delivered.
     * 
     * Admin only.
     */
    @Transactional
    public OrderResponse deliverOrder(Long orderId) {
        log.info("Delivering order {}", orderId);
        
        Order order = findOrderOrThrow(orderId);
        
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw new InvalidOrderStateException(
                    "Cannot deliver order in state: " + order.getStatus()
            );
        }
        
        order.setStatus(OrderStatus.DELIVERED);
        
        log.info("Delivered order {}", orderId);
        return OrderResponse.from(order);
    }
    
    /**
     * Cancel a pending or approved order.
     * 
     * Admin only. Refunds points and restores stock.
     * 
     * @param orderId Order to cancel
     * @param adminId Admin performing cancellation
     * @param reason Explanation for cancellation
     * @throws InvalidOrderStateException if order cannot be cancelled
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long adminId, String reason) {
        log.info("Cancelling order {} by admin {} - reason: {}", orderId, adminId, reason);
        
        Order order = findOrderOrThrow(orderId);
        
        // Can only cancel PENDING or APPROVED orders
        if (order.getStatus() != OrderStatus.PENDING && 
            order.getStatus() != OrderStatus.APPROVED) {
            throw new InvalidOrderStateException(
                    "Cannot cancel order in state: " + order.getStatus()
            );
        }
        
        // Refund points
        pointsService.refundPoints(
                order.getUser().getId(),
                order.getTotalPoints(),
                orderId,
                adminId
        );
        
        // Restore stock
        for (OrderItem item : order.getItems()) {
            Reward reward = item.getReward();
            reward.setQuantity(reward.getQuantity() + item.getQuantity());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        
        log.info("Cancelled order {} and refunded {} points", orderId, order.getTotalPoints());
        return OrderResponse.from(order);
    }
    
    /**
     * Get total points redeemed by a user.
     */
    public Long getTotalPointsRedeemedByUser(Long userId) {
        Long total = orderRepository.getTotalPointsRedeemedByUser(userId);
        return total != null ? total : 0L;
    }
    
    // ========== Helper Methods ==========
    
    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
    
    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }
}
