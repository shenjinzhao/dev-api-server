package com.changchun.device_api;

// 导入列表
import java.util.List;

public record PageResult<T>(long total,List<T> list) {
}
