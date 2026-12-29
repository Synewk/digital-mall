package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.common.ResultCode;
import com.example.mall.dto.AddressDTO;
import com.example.mall.entity.Address;
import com.example.mall.mapper.AddressMapper;
import com.example.mall.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressService {

    private final AddressMapper addressMapper;

    public AddressService(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    public List<Address> list() {
        Long userId = UserContext.getUserId();
        return addressMapper.selectList(new QueryWrapper<Address>()
                .eq("user_id", userId)
                .orderByDesc("is_default")
                .orderByDesc("update_time"));
    }

    @Transactional(rollbackFor = Exception.class)
    public Long add(AddressDTO dto) {
        Long userId = UserContext.getUserId();
        Address address = new Address();
        address.setUserId(userId);
        fill(address, dto);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
        }
        addressMapper.insert(address);
        return address.getAddressId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long addressId, AddressDTO dto) {
        Long userId = UserContext.getUserId();
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        fill(address, dto);
        address.setUpdateTime(LocalDateTime.now());
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
        }
        addressMapper.updateById(address);
    }

    public void delete(Long addressId) {
        Long userId = UserContext.getUserId();
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        addressMapper.deleteById(addressId);
    }

    /** 下单时校验地址归属 */
    public Address getOwned(Long addressId) {
        Long userId = UserContext.getUserId();
        Address address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "收货地址不存在");
        }
        return address;
    }

    private void fill(Address address, AddressDTO dto) {
        address.setReceiver(dto.getReceiver());
        address.setPhone(dto.getPhone());
        address.setRegion(dto.getRegion());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault() == null ? 0 : dto.getIsDefault());
    }

    private void clearDefault(Long userId) {
        Address update = new Address();
        update.setIsDefault(0);
        addressMapper.update(update, new QueryWrapper<Address>()
                .eq("user_id", userId)
                .eq("is_default", 1));
    }
}
