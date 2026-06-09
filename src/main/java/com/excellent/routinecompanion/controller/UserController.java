package com.excellent.routinecompanion.controller;

import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import com.excellent.routinecompanion.entity.User;
import com.excellent.routinecompanion.service.UserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Resource
    private UserService userService;

    // 登录
    @PostMapping("/doLogin")
    public Result<User> login(@RequestBody User user){
        System.out.println("登录请求 - userId: " + user.getUserId() + ", password: " + user.getPassword());
        User loginUser = userService.login(user.getUserId(), user.getPassword());
        if(loginUser == null){
            System.out.println("登录失败 - 用户名或密码错误");
            return new Result<>(ResultCode.Failed,"用户名或密码错误",null);
        }
        System.out.println("登录成功 - userId: " + loginUser.getUserId());
        return new Result<>(ResultCode.Success,"登录成功",loginUser);
    }

    // 登出
    @PostMapping("/doLogout")
    public Result<Void> logout(){
        return new Result<>(ResultCode.Success,"登出成功",null);
    }

    // 获取当前用户信息
    @GetMapping("/getCurrentUserInfo")
    public Result<User> getCurrentUserInfo(){
        // TODO: 从session或token中获取当前用户
        return new Result<>(ResultCode.Failed,"未实现",null);
    }

    // 注册
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user){
        int rows = userService.register(user);
        if(rows > 0){
            return new Result<>(ResultCode.Success,"注册成功",null);
        }
        return new Result<>(ResultCode.Failed,"注册失败",null);
    }

    // 修改密码
    @PostMapping("/updatePwd")
    public Result<Void> updatePwd(@RequestBody java.util.Map<String, String> params){
        String userId = params.get("userId");
        String oldPwd = params.get("oldPwd");
        String newPwd = params.get("newPwd");
        
        if (userId == null || oldPwd == null || newPwd == null) {
            return new Result<>(ResultCode.Failed, "参数不能为空", null);
        }
        
        int rows = userService.updatePwd(userId, oldPwd, newPwd);
        if(rows > 0){
            return new Result<>(ResultCode.Success,"密码修改成功",null);
        }
        return new Result<>(ResultCode.Failed,"旧密码错误",null);
    }

    // 用户列表（管理员）
    @GetMapping("/getAllUsers")
    public Result<PageResult<User>> listUser(@RequestParam(required = false) String userId,
                                             @RequestParam(required = false) String userName,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize){
        PageResult<User> page = userService.getUserList(userId, userName, pageNum, pageSize);
        return new Result<>(ResultCode.Success,"查询成功",page);
    }

    // 根据ID获取用户详情
    @GetMapping("/getUserById")
    public Result<User> getUserById(@RequestParam String userId){
        User user = userService.getUserById(userId);
        if(user != null){
            return new Result<>(ResultCode.Success,"查询成功",user);
        }
        return new Result<>(ResultCode.Failed,"用户不存在",null);
    }

    // 修改用户
    @PostMapping("/updateUserInfo")
    public Result<Void> updateUser(@RequestBody User user){
        int rows = userService.updateUserInfo(user);
        return rows>0 ? new Result<>(ResultCode.Success,"修改成功",null)
                : new Result<>(ResultCode.Failed,"修改失败",null);
    }

    // 批量删除
    @PostMapping("/deleteUserInfo")
    public Result<Void> deleteUser(@RequestBody List<String> userIds){
        int rows = userService.deleteUser(userIds);
        return rows>0 ? new Result<>(ResultCode.Success,"删除成功",null)
                : new Result<>(ResultCode.Failed,"删除失败",null);
    }
}