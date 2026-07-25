package com.wzxy.medical_backend;

import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.mapper.SysUserMapper;
import com.wzxy.medical_backend.utils.PasswordEncoderUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest
class MedicalBackendApplicationTests {

    @Resource
    private SysUserMapper sysUserMapper; // 注入用户的数据库操作接口

    // 这是你原本的测试方法
    @Test
    void contextLoads() {
    }

    // 👇👇👇 新增的临时测试方法：用来更新 admin 的密码 👇👇👇
    @Test
    void updateAdminPassword() {
        // 1. 先根据用户名查出 admin 用户
        SysUser adminUser = sysUserMapper.selectById(2); // 如果 admin 的 user_id 是 1
        // 或者如果你不想写死ID，可以写个 Wrapper 按 username 查：
        // LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // wrapper.eq(SysUser::getUsername, "admin");
        // SysUser adminUser = sysUserMapper.selectOne(wrapper);

        if (adminUser != null) {
            // 2. 使用你的密码加密工具，把明文 "123456" 加密
            String rawPassword = "123456";
            String encodedPassword = PasswordEncoderUtil.encode(rawPassword);
            System.out.println("生成的新密码密文是：" + encodedPassword);

            // 3. 把加密后的密码设置到用户对象里
            adminUser.setPassword(encodedPassword);

            // 4. 调用 MyBatis-Plus 的 updateById 方法，把新密码更新到数据库
            int result = sysUserMapper.updateById(adminUser);
            if (result > 0) {
                System.out.println("✅ 密码更新成功！现在可以去前端用 admin / 123456 登录了！");
            } else {
                System.out.println("❌ 密码更新失败，请检查数据库连接或用户ID是否正确。");
            }
        } else {
            System.out.println("❌ 没找到 admin 用户，请检查数据库里是否有这个账号。");
        }
    }
}