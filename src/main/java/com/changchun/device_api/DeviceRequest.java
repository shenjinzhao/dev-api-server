package com.changchun.device_api;

// 导入非空校验
import jakarta.validation.constraints.NotBlank;
// 导入长度校验
import jakarta.validation.constraints.Size;

public record DeviceRequest(
        @NotBlank(message = "编号不能为空")
        @Size(max = 32,message = "编号最长32位")
        String deviceNo,

        @NotBlank(message = "名称不能为空")
        @Size(max = 50,message = "名称最长50位")
        String name,

        @NotBlank(message = "状态不能为空")
        @Size(max = 10,message = "状态最长10位")
        String status
) {

}
