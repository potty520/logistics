package com.logistics.service;

import com.logistics.common.BusinessException;
import com.logistics.common.PageResult;
import com.logistics.dto.DriverRequest;
import com.logistics.entity.Driver;
import com.logistics.repository.DriverRepository;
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
public class DriverService {

    private final DriverRepository driverRepository;

    public PageResult<Driver> page(Integer pageNum, Integer pageSize, String keyword, String status) {
        Specification<Driver> spec = (root, query, cb) -> {
            List<Predicate> list = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                list.add(cb.or(
                        cb.like(root.get("name"), "%" + keyword + "%"),
                        cb.like(root.get("phone"), "%" + keyword + "%"),
                        cb.like(root.get("licenseNo"), "%" + keyword + "%")
                ));
            }
            if (StringUtils.hasText(status)) {
                list.add(cb.equal(root.get("status"), status));
            }
            return cb.and(list.toArray(new Predicate[0]));
        };
        PageRequest pr = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Driver> page = driverRepository.findAll(spec, pr);
        return PageResult.of(page.getTotalElements(), pageNum, pageSize, page.getContent());
    }

    public List<Driver> listAll() {
        return driverRepository.findAll();
    }

    public Driver getById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "司机不存在"));
    }

    public Driver create(DriverRequest r) {
        Driver d = new Driver();
        copy(r, d);
        if (!StringUtils.hasText(d.getStatus())) d.setStatus("AVAILABLE");
        return driverRepository.save(d);
    }

    public Driver update(Long id, DriverRequest r) {
        Driver d = getById(id);
        copy(r, d);
        return driverRepository.save(d);
    }

    public void delete(Long id) {
        if (!driverRepository.existsById(id)) {
            throw new BusinessException(404, "司机不存在");
        }
        driverRepository.deleteById(id);
    }

    private void copy(DriverRequest r, Driver d) {
        d.setName(r.getName());
        d.setPhone(r.getPhone());
        d.setIdCard(r.getIdCard());
        d.setLicenseNo(r.getLicenseNo());
        d.setLicenseType(r.getLicenseType());
        if (StringUtils.hasText(r.getStatus())) d.setStatus(r.getStatus());
    }
}
