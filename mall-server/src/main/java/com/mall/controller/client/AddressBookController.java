package com.mall.controller.client;

import com.mall.context.BaseContext;
import com.mall.entity.AddressBook;
import com.mall.result.Result;
import com.mall.service.AddressBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端 - 会员收货地址簿管理接口
 */
@RestController
@RequestMapping("/client/addressBook")
@Tag(name = "客户端-收货地址管理")
@RequiredArgsConstructor
public class AddressBookController {

    private final AddressBookService addressBookService;

    @GetMapping("/list")
    @Operation(summary = "查询当前会员所有收货地址")
    public Result<List<AddressBook>> list() {
        AddressBook condition = AddressBook.builder().userId(BaseContext.getCurrentId()).build();
        return Result.success(addressBookService.list(condition));
    }

    @PostMapping
    @Operation(summary = "新增收货地址")
    public Result<Void> save(@RequestBody AddressBook addressBook) {
        addressBookService.save(addressBook);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询收货地址详情")
    public Result<AddressBook> getById(@PathVariable Long id) {
        return Result.success(addressBookService.getById(id));
    }

    @PutMapping
    @Operation(summary = "修改收货地址")
    public Result<Void> update(@RequestBody AddressBook addressBook) {
        addressBookService.update(addressBook);
        return Result.success();
    }

    @PutMapping("/default")
    @Operation(summary = "设置默认收货地址")
    public Result<Void> setDefault(@RequestBody AddressBook addressBook) {
        addressBookService.setDefault(addressBook);
        return Result.success();
    }

    @DeleteMapping
    @Operation(summary = "删除收货地址")
    public Result<Void> deleteById(@RequestParam Long id) {
        addressBookService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/default")
    @Operation(summary = "查询当前会员默认收货地址")
    public Result<AddressBook> getDefault() {
        AddressBook defaultAddress = addressBookService.getDefault(BaseContext.getCurrentId());
        if (defaultAddress == null) {
            return Result.error("暂未设置默认收货地址");
        }
        return Result.success(defaultAddress);
    }
}
