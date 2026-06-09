package com.excellent.routinecompanion.service.impl;

import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.User;
import com.excellent.routinecompanion.mapper.UserMapper;
import com.excellent.routinecompanion.service.UserService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;
    
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public User login(String userId, String password) {
        return userMapper.selectUserByLogin(userId, password);
    }

    @Override
    public int register(User user) {
        return userMapper.insertUser(user);
    }

    @Override
    public int updatePwd(String userId, String oldPwd, String newPwd) {
        User user = userMapper.selectUserById(userId);
        if(user == null || !user.getPassword().equals(oldPwd)){
            return -1;
        }
        return userMapper.updatePassword(userId, newPwd);
    }

    @Override
    public PageResult<User> getUserList(String userId, String userName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Page<User> page = (Page<User>) userMapper.selectUserList(userId, userName);
        
        // 填充显示字段：格式化日期
        List<User> users = page.getResult();
        for (User user : users) {
            if (user.getEnrollDate() != null) {
                user.setStrEnrollDate(dateFormat.format(user.getEnrollDate()));
            }
        }
        
        PageResult<User> result = new PageResult<>();
        result.setTotal((int)page.getTotal());
        result.setPageNum(page.getPageNum());
        result.setPageSize(page.getPageSize());
        result.setPages(page.getPages());
        result.setList(users);
        return result;
    }

    @Override
    public int updateUserInfo(User user) {
        return userMapper.updateUser(user);
    }

    @Override
    public int deleteUser(List<String> idList) {
        return userMapper.deleteUserBatch(idList);
    }

    @Override
    public User getUserById(String userId) {
        return userMapper.selectUserById(userId);
    }
}