package com.gzu.ctts.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.gzu.ctts.common.jwt.JwtUtil;
import com.gzu.ctts.dto.LoginUserDTO;
import com.gzu.ctts.entity.User;
import com.gzu.ctts.mapper.UserMapper;
import com.gzu.ctts.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    private final String ROLE = "临时角色";

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }

    @Override
    public void addUser(User user) {
        userMapper.insert(user);
        System.out.println(user.getId());
    }

    @Override
    public void updateUser(User user) {
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getByIdWithRoles(Long id) {
        return userMapper.selectByIdWithRoles(id);
    }

    @Override
    public List<User> getPagesWithRoles(IPage<User> page) {
        List<User> list = userMapper.selectPagesWithRoles(page);
        List<Long> ids = list.stream().map(User::getId).toList();
        List<User> users = userMapper.selectUserWithRoles(ids);

        // 根据userid合并list 和users
        for (User user : list) {
            for (User u : users) {
                if (user.getId().equals(u.getId())) {
                    user.setRoles(u.getRoles());
                }
            }
        }

        return list;
    }

    @Override
    public String login(LoginUserDTO loginUserDTO) {

        //1. 验证密码是否正确
        // 根据用户名查询用户的信息
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, loginUserDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            return "用户名或密码错误";
        }

        //2. 密码匹配
        boolean matches = passwordEncoder.matches(loginUserDTO.getPassword(), user.getPassword());

        if (!matches){
            return "用户名或密码错误";
        }

        //3. 生成token
        // 判断用户角色
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return jwtUtil.generateToken(user.getId(), user.getUsername(), ROLE);
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoles().get(0).getRoleCode());
    }
}
