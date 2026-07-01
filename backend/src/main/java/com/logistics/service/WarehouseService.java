package com.logistics.service;

import com.logistics.common.BusinessException;
import com.logistics.common.PageResult;
import com.logistics.dto.WarehouseRequest;
import com.logistics.entity.Warehouse;
import com.logistics.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public PageResult<Warehouse> page(Integer pageNum, Integer pageSize, String keyword) {
        Specification<Warehouse> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                list.add(cb.or(
                        cb.like(root.get("code"), "%" + keyword + "%"),
                        cb.like(root.get("name"), "%" + keyword + "%"),
                        cb.like(root.get("address"), "%" + keyword + "%"),
                        cb.like(root.get("manager"), "%" + keyword + "%")
                ));
            }
            return cb.and(list.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Warehouse> page = warehouseRepository.findAll(spec, pr);
        return PageResult.of(page.getTotalElements(), pageNum, pageSize, page.getContent());
    }

    public List<Warehouse> listAll() {
        return warehouseRepository.findAll();
    }

    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "仓库不存在"));
    }

    public Warehouse create(WarehouseRequest r) {
        if (warehouseRepository.existsByCode(r.getCode())) {
            throw new BusinessException("仓库编码已存在");
        }
        Warehouse w = new Warehouse();
        copy(r, w);
        if (!StringUtils.hasText(w.getStatus())) w.setStatus("ACTIVE");
        return warehouseRepository.save(w);
    }

    public Warehouse update(Long id, WarehouseRequest r) {
        Warehouse w = getById(id);
        copy(r, w);
        return warehouseRepository.save(w);
    }

    public void delete(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new BusinessException(404, "仓库不存在");
        }
        warehouseRepository.deleteById(id);
    }

    private void copy(WarehouseRequest r, Warehouse w) {
        w.setCode(r.getCode());
        w.setName(r.getName());
        w.setAddress(r.getAddress());
        w.setManager(r.getManager());
        w.setPhone(r.getPhone());
        w.setCapacity(r.getCapacity() != null ? r.getCapacity() : 0);
        w.setUsed(r.getUsed() != null ? r.getUsed() : 0);
        if (StringUtils.hasText(r.getStatus())) w.setStatus(r.getStatus());
    }
}
