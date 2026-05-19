package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /**
     * 新增员工
     *
     * @param employeeDTO
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 根据id查询员工
     *
     * @param id
     * @return
     */
    Employee getById(Long id);

    /**
     * 修改密码
     *
     * @param passDTO
     */
    void resetPassword(PasswordEditDTO passDTO);

    /**
     * 分页查询
     *
     * @param page
     * @return
     */
    PageResult page(EmployeePageQueryDTO page);

    void startOrStop(Integer status, Long id);

    void update(EmployeeDTO employeeDTO);
}
