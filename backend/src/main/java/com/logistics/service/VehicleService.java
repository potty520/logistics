package com.logistics.service;

import com.logistics.common.BusinessException;
import com.logistics.common.PageResult;
import com.logistics.dto.VehicleRequest;
import com.logistics.entity.Vehicle;
import com.logistics.repository.VehicleRepository;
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
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public PageResult<Vehicle> page(Integer pageNum, Integer pageSize, String keyword, String status) {
        Specification<Vehicle> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                list.add(cb.or(
                        cb.like(root.get("plateNo"), "%" + keyword + "%"),
                        cb.like(root.get("type"), "%" + keyword + "%")
                ));
            }
            if (StringUtils.hasText(status)) {
                list.add(cb.equal(root.get("status"), status));
            }
            return cb.and(list.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Vehicle> page = vehicleRepository.findAll(spec, pr);
        return PageResult.of(page.getTotalElements(), pageNum, pageSize, page.getContent());
    }

    public List<Vehicle> listAll() {
        return vehicleRepository.findAll();
    }

    public Vehicle getById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "车辆不存在"));
    }

    public Vehicle create(VehicleRequest r) {
        if (vehicleRepository.existsByPlateNo(r.getPlateNo())) {
            throw new BusinessException("车牌号已存在");
        }
        Vehicle v = new Vehicle();
        copy(r, v);
        if (!StringUtils.hasText(v.getStatus())) v.setStatus("IDLE");
        return vehicleRepository.save(v);
    }

    public Vehicle update(Long id, VehicleRequest r) {
        Vehicle v = getById(id);
        copy(r, v);
        return vehicleRepository.save(v);
    }

    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new BusinessException(404, "车辆不存在");
        }
        vehicleRepository.deleteById(id);
    }

    private void copy(VehicleRequest r, Vehicle v) {
        v.setPlateNo(r.getPlateNo());
        v.setType(r.getType());
        v.setLoadCapacity(r.getLoadCapacity());
        v.setVolume(r.getVolume());
        v.setDriverId(r.getDriverId());
        if (StringUtils.hasText(r.getStatus())) v.setStatus(r.getStatus());
    }
}
