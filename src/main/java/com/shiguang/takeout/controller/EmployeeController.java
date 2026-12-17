package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.dto.BatchEnableDTO;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端账号创建接口
 *
 * 这就是管理端的「注册」入口：由已登录的管理员在后台新增一个员工账号。
 * 和用户端的自助注册不同 —— 管理端不允许自己注册自己，
 * 只能由已有管理员开通，这是权限上的基本要求。
 *
 * 这个接口需要令牌（不在 excludePathPatterns 里），
 * 所以它也顺带演示了「带令牌才能调用受保护接口」。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 新增员工账号
     *
     * 请求体示例：
     * {
     *   "username": "wangwu",
     *   "password": "123456",
     *   "name": "王五",
     *   "phone": "13800000002",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /**
     * 按编号（主键 id）查账号
     *
     * 请求示例：GET /admin/employee/1，带上 token 请求头。
     * 编号就是 employee 表的自增主键，也是登录返回的 id。
     * Service 里已经把 password 哈希抹掉，响应里不会泄露密码。
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        if (employee == null) {
            return Result.error("账号不存在");
        }
        return Result.success(employee);
    }

    /**
     * 条件列表：name 模糊匹配、status 等值，两个参数都可不传
     *
     * 四种组合：
     *   都不传        → 查全部
     *   只传 name     → 按姓名模糊匹配
     *   只传 status   → 按状态等值匹配
     *   都传          → 两个条件同时生效
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(name, status));
    }

    /**
     * 批量启用：一次把多条账号改成「启用」状态
     *
     * PATCH 语义：对一组资源做局部更新（只改 status），所以不用 POST。
     * 请求体示例：
     * {
     *   "ids": [18, 19]
     * }
     *
     * 场景：后台勾选多条被停用的账号，一键恢复它们的登录权限。
     * 返回 data 是实际更新的条数，方便前端提示「已启用 N 个账号」。
     */
    @PatchMapping("/employees/batch-enable")
    public Result<Integer> batchEnable(@RequestBody BatchEnableDTO dto) {
        int count = employeeService.batchEnable(dto.getIds());
        return Result.success("操作成功", count);
    }
}
