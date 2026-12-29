package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.dto.OrderStatusDTO;
import com.example.mall.service.OrderService;
import com.example.mall.vo.OrderVO;
import com.example.mall.vo.PageVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 后台订单管理：分页查询、详情、状态流转（发货/完成/取消等）。
 */
@RestController
@RequestMapping("/api/admin/order")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/page")
    public Result<PageVO<OrderVO>> page(@ModelAttribute OrderQueryDTO query) {
        return Result.success(orderService.adminPage(query));
    }

    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(@PathVariable Long orderId) {
        return Result.success(orderService.detail(orderId));
    }

    @PutMapping("/{orderId}/status")
    public Result<Void> updateStatus(@PathVariable Long orderId,
                                     @Valid @RequestBody OrderStatusDTO dto) {
        orderService.updateStatus(orderId, dto.getStatus());
        return Result.success();
    }
}
