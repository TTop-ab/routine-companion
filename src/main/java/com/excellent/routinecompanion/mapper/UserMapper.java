package com.excellent.routinecompanion.mapper;

import com.excellent.routinecompanion.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {
    // 登录查询
    User selectUserByLogin(@Param("userId") String userId, @Param("password") String password);
    // 新增用户（注册）
    int insertUser(User user);
    // 修改密码
    int updatePassword(@Param("userId") String userId, @Param("newPwd") String newPwd);
    // 条件查询用户
    List<User> selectUserList(@Param("userId") String userId, @Param("userName") String userName);
    // 修改用户信息
    int updateUser(User user);
    // 批量删除用户
    int deleteUserBatch(@Param("idList") List<String> idList);
    // 根据ID查询用户
    User selectUserById(String userId);
}