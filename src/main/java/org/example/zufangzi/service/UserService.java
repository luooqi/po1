package org.example.zufangzi.service;



import org.example.zufangzi.model.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Optional;

public interface UserService extends UserDetailsService {
    // 用户注册
    User register(User user);

    // 根据用户名查询用户
    Optional<User> findByUsername(String username);

    // 根据手机号查询用户
    Optional<User> findByPhone(String phone);

    // 更新用户信息
    User updateUser(User user);

    // 生成扫码登录令牌
    String generateQrCodeToken(Long userId);

    // 验证扫码登录
    User verifyQrCodeLogin(String token);

    // 上传头像
    String uploadAvatar(Long userId, String avatarPath);

    // 用户认证
    User authenticate(String username, String password);

    // 根据ID查询用户
    User findById(Long id);
    
    // 根据微信OpenID查询用户
    User findByWeChatOpenId(String openId);
    
    // 保存用户
    User save(User user);
    
    // 检查密码是否正确
    boolean checkPassword(User user, String password);

    java.util.List<User> findAll();
    void deleteUser(Long id);
    void setRole(Long id, String role);
    void setEnabled(Long id, boolean enabled);
}
