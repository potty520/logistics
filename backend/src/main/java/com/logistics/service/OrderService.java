package com.logistics.service;

import com.logistics.common.BusinessException;
import com.logistics.common.PageResult;
import com.logistics.dto.OrderRequest;
import com.logistics.dto.StatusRequest;
import com.logistics.entity.Order;
import com.logistics.entity.TrackingEvent;
import com.logistics.repository.OrderRepository;
import com.logistics.repository.TrackingEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final TrackingEventRepository trackingEventRepository;

    public PageResult<Order> page(Integer pageNum, Integer pageSize, String keyword, String status) {
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                list.add(cb.or(
                        cb.like(root.get("orderNo"), "%" + keyword + "%"),
                        cb.like(root.get("senderName"), "%" + keyword + "%"),
                        cb.like(root.get("receiverName"), "%" + keyword + "%"),
                        cb.like(root.get("goodsName"), "%" + keyword + "%")
                ));
            }
            if (StringUtils.hasText(status)) {
                list.add(cb.equal(root.get("status"), status));
            }
            return cb.and(list.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Order> page = orderRepository.findAll(spec, pr);
        return PageResult.of(page.getTotalElements(), pageNum, pageSize, page.getContent());
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "订单不存在"));
    }

    public List<TrackingEvent> getTracking(Long orderId) {
        return trackingEventRepository.findByOrderIdOrderByEventTimeDesc(orderId);
    }

    @Transactional
    public Order create(OrderRequest req) {
        if (orderRepository.existsByOrderNo(req.getOrderNo())) {
            throw new BusinessException("订单号已存在");
        }
        Order o = new Order();
        copy(req, o);
        o.setStatus("PENDING");
        Order saved = orderRepository.save(o);
        TrackingEvent ev = new TrackingEvent();
        ev.setOrderId(saved.getId());
        ev.setLocation("订单创建");
        ev.setDescription("订单已创建,等待仓库处理");
        ev.setOperator("system");
        ev.setEventTime(LocalDateTime.now());
        trackingEventRepository.save(ev);
        return saved;
    }

    @Transactional
    public Order update(Long id, OrderRequest req) {
        Order o = getById(id);
        copy(req, o);
        return orderRepository.save(o);
    }

    @Transactional
    public void delete(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new BusinessException(404, "订单不存在");
        }
        orderRepository.deleteById(id);
    }

    @Transactional
    public Order updateStatus(Long id, StatusRequest req) {
        Order o = getById(id);
        if (StringUtils.hasText(req.getStatus())) {
            o.setStatus(req.getStatus());
        }
        if (req.getVehicleId() != null) o.setVehicleId(req.getVehicleId());
        if (req.getDriverId() != null) o.setDriverId(req.getDriverId());
        Order saved = orderRepository.save(o);
        TrackingEvent ev = new TrackingEvent();
        ev.setOrderId(saved.getId());
        ev.setLocation(req.getLocation());
        ev.setDescription(req.getDescription() != null ? req.getDescription() : ("状态更新为 " + req.getStatus()));
        ev.setOperator(req.getOperator() != null ? req.getOperator() : "system");
        ev.setEventTime(LocalDateTime.now());
        trackingEventRepository.save(ev);
        return saved;
    }

    private void copy(OrderRequest r, Order o) {
        o.setOrderNo(r.getOrderNo());
        o.setSenderName(r.getSenderName());
        o.setSenderPhone(r.getSenderPhone());
        o.setSenderAddress(r.getSenderAddress());
        o.setReceiverName(r.getReceiverName());
        o.setReceiverPhone(r.getReceiverPhone());
        o.setReceiverAddress(r.getReceiverAddress());
        o.setGoodsName(r.getGoodsName());
        o.setGoodsWeight(r.getGoodsWeight());
        o.setGoodsVolume(r.getGoodsVolume());
        o.setQuantity(r.getQuantity() != null ? r.getQuantity() : 1);
        o.setFreight(r.getFreight());
        o.setWarehouseId(r.getWarehouseId());
        o.setVehicleId(r.getVehicleId());
        o.setDriverId(r.getDriverId());
        o.setRemark(r.getRemark());
    }
}
