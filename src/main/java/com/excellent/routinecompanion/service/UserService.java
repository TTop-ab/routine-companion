package com.excellent.routinecompanion.service;

import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.User;
import java.util.List;

public interface UserService {
    User login(String userId, String password);
    int register(User user);
    int updatePwd(String userId, String oldPwd, String newPwd);
    PageResult<User> getUserList(String userId, String userName, Integer pageNum, Integer pageSize);
    int updateUserInfo(User user);
    int deleteUser(List<String> idList);
    User getUserById(String userId);
}