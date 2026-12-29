package com.example.mall.controller;

import com.example.mall.common.Result;
import com.example.mall.dto.AddressDTO;
import com.example.mall.entity.Address;
import com.example.mall.service.AddressService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 收货地址（需要登录）。
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/list")
    public Result<List<Address>> list() {
        return Result.success(addressService.list());
    }

    @PostMapping
    public Result<Long> add(@Valid @RequestBody AddressDTO dto) {
        return Result.success(addressService.add(dto));
    }

    @PutMapping("/{addressId}")
    public Result<Void> update(@PathVariable Long addressId, @Valid @RequestBody AddressDTO dto) {
        addressService.update(addressId, dto);
        return Result.success();
    }

    @DeleteMapping("/{addressId}")
    public Result<Void> delete(@PathVariable Long addressId) {
        addressService.delete(addressId);
        return Result.success();
    }
}
