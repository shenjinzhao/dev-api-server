// 包名一致
package com.changchun.device_api;

// record 自动生成构造、getter、toString
public record Device(Long id, String deviceNo, String name, String status) {
}