package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.BusinessException;
import com.example.mall.common.ResultCode;
import com.example.mall.common.SpecUtil;
import com.example.mall.dto.OrderCreateDTO;
import com.example.mall.dto.OrderQueryDTO;
import com.example.mall.entity.Address;
import com.example.mall.entity.Goods;
import com.example.mall.entity.GoodsSku;
import com.example.mall.entity.Order;
import com.example.mall.entity.OrderItem;
import com.example.mall.mapper.GoodsMapper;
import com.example.mall.mapper.GoodsSkuMapper;
import com.example.mall.mapper.OrderItemMapper;
import com.example.mall.mapper.OrderMapper;
import com.example.mall.security.UserContext;
import com.example.mall.vo.OrderItemVO;
import com.example.mall.vo.OrderVO;
import com.example.mall.vo.PageVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final GoodsSkuMapper skuMapper;
    private final GoodsMapper goodsMapper;
    private final AddressService addressService;
    private final CartService cartService;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private static final List<String> ALLOWED_STATUS =
            Arrays.asList("PENDING", "PAID", "SHIPPED", "COMPLETED", "CANCELLED");

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                        GoodsSkuMapper skuMapper, GoodsMapper goodsMapper,
                        AddressService addressService, CartService cartService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.skuMapper = skuMapper;
        this.goodsMapper = goodsMapper;
        this.addressService = addressService;
        this.cartService = cartService;
    }

    /**
     * 下单：校验地址与库存 -> 计算金额 -> 写订单与明细 -> 条件扣减库存 -> 清购物车。
     * 任一步失败整体回滚，避免出现“扣了库存但没生成订单”。
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        Address address = addressService.getOwned(dto.getAddressId());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (OrderCreateDTO.Item item : dto.getItems()) {
            GoodsSku sku = skuMapper.selectById(item.getSkuId());
            if (sku == null || sku.getStatus() != 1) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "商品规格不存在或已下架");
            }
            if (item.getQuantity() > sku.getStock()) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(),
                        "商品库存不足，剩余 " + sku.getStock() + " 件");
            }
            Goods goods = goodsMapper.selectById(sku.getGoodsId());
            String goodsName = goods == null ? "商品已删除" : goods.getName();

            OrderItem orderItem = new OrderItem();
            orderItem.setSkuId(sku.getSkuId());
            orderItem.setGoodsName(goodsName);
            orderItem.setSpecText(SpecUtil.toText(sku.getSpecJson()));
            orderItem.setPrice(sku.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setCreateTime(LocalDateTime.now());
            items.add(orderItem);

            total = total.add(sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        order.setRemark(dto.getRemark());
        order.setCreateTime(LocalDateTime.now());
        try {
            order.setAddressSnapshot(objectMapper.writeValueAsString(address));
        } catch (Exception e) {
            throw new BusinessException("地址快照序列化失败");
        }
        orderMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getOrderId());
            orderItemMapper.insert(item);
            // 条件更新：stock >= quantity 才扣减，返回 0 说明并发下库存被抢光
            int rows = skuMapper.deductStock(item.getSkuId(), item.getQuantity());
            if (rows == 0) {
                throw new BusinessException(ResultCode.CONFLICT.getCode(),
                        "商品「" + item.getGoodsName() + "」库存不足，下单失败");
            }
        }

        // 购物车结算：清除已购买的购物车条目
        cartService.deleteByIds(dto.getCartIds());

        return detail(order.getOrderId());
    }

    public PageVO<OrderVO> pageMy(OrderQueryDTO query) {
        Long userId = UserContext.getUserId();
        QueryWrapper<Order> qw = new QueryWrapper<Order>()
                .eq("user_id", userId)
                .orderByDesc("create_time");
        if (StringUtils.hasText(query.getStatus())) {
            qw.eq("status", query.getStatus());
        }
        return page(query, qw);
    }

    public PageVO<OrderVO> adminPage(OrderQueryDTO query) {
        QueryWrapper<Order> qw = new QueryWrapper<Order>().orderByDesc("create_time");
        if (StringUtils.hasText(query.getStatus())) {
            qw.eq("status", query.getStatus());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            qw.like("order_no", query.getKeyword().trim());
        }
        return page(query, qw);
    }

    public OrderVO detail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        String role = UserContext.getRole();
        if (!"ADMIN".equals(role) && !order.getUserId().equals(UserContext.getUserId())) {
            // 不向非本人暴露订单是否存在
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return toVO(order);
    }

    /** 用户模拟支付：仅待付款订单可支付 */
    @Transactional(rollbackFor = Exception.class)
    public void payMy(Long orderId) {
        Order order = getOwnedOrder(orderId);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前订单状态不能支付");
        }
        order.setStatus("PAID");
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    /** 用户取消：仅待付款订单可取消，取消后回补库存 */
    @Transactional(rollbackFor = Exception.class)
    public void cancelMy(Long orderId) {
        Order order = getOwnedOrder(orderId);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "仅待付款订单可以取消");
        }
        order.setStatus("CANCELLED");
        orderMapper.updateById(order);
        List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
        for (OrderItem item : items) {
            skuMapper.addStock(item.getSkuId(), item.getQuantity());
        }
    }

    private Order getOwnedOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        if (!order.getUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long orderId, String status) {
        if (!ALLOWED_STATUS.contains(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "非法的订单状态");
        }
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        order.setStatus(status);
        if ("PAID".equals(status) && order.getPayTime() == null) {
            order.setPayTime(LocalDateTime.now());
        }
        orderMapper.updateById(order);
    }

    private PageVO<OrderVO> page(OrderQueryDTO query, QueryWrapper<Order> qw) {
        int pageNum = query.getPageNum() == null || query.getPageNum() < 1 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() < 1 ? 10 : query.getPageSize();
        Page<Order> page = orderMapper.selectPage(new Page<>(pageNum, pageSize), qw);
        List<OrderVO> voList = new ArrayList<>();
        for (Order order : page.getRecords()) {
            voList.add(toVO(order));
        }
        return new PageVO<>(page.getTotal(), pageNum, pageSize, voList);
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setOrderId(order.getOrderId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusText(statusText(order.getStatus()));
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setPayTime(order.getPayTime());
        vo.setAddressSnapshot(order.getAddressSnapshot());
        if (StringUtils.hasText(order.getAddressSnapshot())) {
            try {
                vo.setAddress(objectMapper.readValue(order.getAddressSnapshot(), Map.class));
            } catch (Exception ignored) {
                // 快照解析失败不影响订单主体展示
            }
        }
        List<OrderItem> items = orderItemMapper.selectByOrderId(order.getOrderId());
        List<OrderItemVO> itemVOS = new ArrayList<>();
        for (OrderItem item : items) {
            OrderItemVO iv = new OrderItemVO();
            iv.setItemId(item.getItemId());
            iv.setSkuId(item.getSkuId());
            iv.setGoodsName(item.getGoodsName());
            iv.setSpecText(item.getSpecText());
            iv.setPrice(item.getPrice());
            iv.setQuantity(item.getQuantity());
            itemVOS.add(iv);
        }
        vo.setItems(itemVOS);
        return vo;
    }

    private String statusText(String status) {
        switch (status) {
            case "PENDING": return "待付款";
            case "PAID": return "已付款";
            case "SHIPPED": return "已发货";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }

    private String generateOrderNo() {
        return "M" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
