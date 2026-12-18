package com.changchun.device_api;
// 导入 JDBC 模板
import jakarta.validation.Valid;
import org.springframework.jdbc.core.JdbcTemplate;
// 导入 GET 注解
import org.springframework.web.bind.annotation.*;
// 导入列表
import java.util.List;


@RequestMapping("/devices")
// 允许 Vite 开发服务器跨域
@CrossOrigin(origins = "http://localhost:5173")
@RestController
public class DeviceController {
    // 持有 JdbcTemplate
    private final JdbcTemplate jdbcTemplate;

    // 构造注入，Spring 自动传进来
    public DeviceController(JdbcTemplate jdbcTemplate) {
        // 赋值
        this.jdbcTemplate = jdbcTemplate;
    }

    // 方法不写路径，完整路径由类上的 /devices 决定
    @GetMapping
    public Result<PageResult<Device>> list(@RequestParam(defaultValue = "1") int page,@RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;

        Long total = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM device",
                Long.class
        );
        // 查询按行映射成Device
        List<Device> rows = jdbcTemplate.query(
                // SQL.按id排序
                "SELECT id,device_no,name,status FROM device ORDER BY id LIMIT ?,?",
                (rs,rowNum) -> new Device(
                        rs.getLong("id"),
                        rs.getString("device_no"),
                        rs.getString("name"),
                        rs.getString("status")
                ),
                offset,
                size
        );
        return Result.ok(new PageResult<>(total == null ? 0 : total, rows));
    }
    @GetMapping("/{id}")
    public Result<Device> getOne(@PathVariable Long id) {
        List<Device> rows = jdbcTemplate.query(
                "SELECT id ,device_no, name,status FROM device WHERE id = ?",
                (rs,rowNum) -> new Device(
                        rs.getLong("id"),
                        rs.getString("device_no"),
                        rs.getString("name"),
                        rs.getString("status")
                )
                ,id
        );
        if(rows.isEmpty()) {
            return Result.fail("设备不存在");
        }
        return Result.ok(rows.get(0));
    }
    @PostMapping
    public Result<Void> create(@Valid @RequestBody DeviceRequest req) {
        int rows = jdbcTemplate.update(
                "INSERT INTO device (device_no,name,status) VALUES (?,?,?)",
                req.deviceNo(),req.name(),req.status()
        );
        if(rows == 0) {
            return Result.fail("新增失败");
        }
        return Result.ok(null);
    }
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,@Valid @RequestBody DeviceRequest req) {
        int rows = jdbcTemplate.update(
                "UPDATE device SET device_no = ?,name = ?,status = ? WHERE id = ?",
                req.deviceNo(),req.name(),req.status(),
                id
        );
        if(rows == 0) {
            return Result.fail("设备不存在");
        }
        return Result.ok(null);
    }
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        int rows = jdbcTemplate.update("DELETE FROM device WHERE id = ?",id);
        if(rows == 0) {
            return Result.fail("设备不存在");
        }
        return Result.ok(null);
    }
}
