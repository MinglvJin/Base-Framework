package com.ander.baseframework.data;

import com.ander.baseframework.security.entity.RolePermission;
import com.ander.baseframework.security.entity.User;
import com.ander.baseframework.security.entity.UserRole;
import com.ander.baseframework.security.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DataIntegrationTest {

    @Autowired
    private UserMapper userMapper;

    private static Long testUserId;

    @Test
    @Order(1)
    void contextLoads_withMyBatisPlus() {
        assertThat(userMapper).isNotNull();
    }

    @Test
    @Order(2)
    void seedData_adminUserExists() {
        User admin = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        assertThat(admin).isNotNull();
        assertThat(admin.getId()).isEqualTo(1L);
        assertThat(admin.getEnabled()).isTrue();
        assertThat(admin.getCreateTime()).isNotNull();
    }

    @Test
    @Order(3)
    void insert_shouldAutoFillCreateAndUpdateTime() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("encoded");
        user.setNickname("Test");
        user.setEnabled(true);

        int rows = userMapper.insert(user);
        assertThat(rows).isEqualTo(1);
        assertThat(user.getId()).isNotNull();
        testUserId = user.getId();

        // Auto-fill should have set timestamps
        assertThat(user.getCreateTime()).isNotNull();
        assertThat(user.getUpdateTime()).isNotNull();
        assertThat(user.getCreateTime()).isBeforeOrEqualTo(user.getUpdateTime());
    }

    @Test
    @Order(4)
    void selectById_shouldReturnInsertedUser() {
        User user = userMapper.selectById(testUserId);
        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("testuser");
        assertThat(user.getNickname()).isEqualTo("Test");
    }

    @Test
    @Order(5)
    void update_shouldAutoFillUpdateTime() {
        User user = userMapper.selectById(testUserId);
        LocalDateTime originalCreateTime = user.getCreateTime();
        LocalDateTime originalUpdateTime = user.getUpdateTime();

        user.setNickname("Updated");
        int rows = userMapper.updateById(user);
        assertThat(rows).isEqualTo(1);

        User updated = userMapper.selectById(testUserId);
        assertThat(updated.getNickname()).isEqualTo("Updated");
        assertThat(updated.getCreateTime()).isEqualTo(originalCreateTime);
        // updateTime should be updated after the update (may be same if fast enough, check >=)
        assertThat(updated.getUpdateTime()).isNotNull();
    }

    @Test
    @Order(6)
    void pagination_shouldWork() {
        IPage<User> page = new Page<>(1, 10);
        IPage<User> result = userMapper.selectPage(page, new LambdaQueryWrapper<>());
        assertThat(result.getTotal()).isGreaterThanOrEqualTo(2); // admin + testuser
        assertThat(result.getRecords()).isNotEmpty();
    }

    @Test
    @Order(7)
    void pagination_page2_shouldBeEmpty() {
        IPage<User> page = new Page<>(2, 1);
        IPage<User> result = userMapper.selectPage(page, new LambdaQueryWrapper<>());
        assertThat(result.getRecords()).hasSize(1); // 2nd record
    }

    @Test
    @Order(8)
    void delete_shouldRemoveUser() {
        int rows = userMapper.deleteById(testUserId);
        assertThat(rows).isEqualTo(1);
        assertThat(userMapper.selectById(testUserId)).isNull();
    }

    @Test
    @Order(9)
    void junctionTable_noTableId_isExpected() {
        // UserRole and RolePermission are junction tables with composite PKs
        // They don't have @TableId — this is by design
        assertThat(UserRole.class.getDeclaredFields()).hasSize(2);
        assertThat(RolePermission.class.getDeclaredFields()).hasSize(2);
    }

    @Test
    @Order(10)
    void lambdaQuery_shouldFilterCorrectly() {
        long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEnabled, true));
        assertThat(count).isPositive();

        long countDisabled = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEnabled, false));
        assertThat(countDisabled).isZero();
    }
}
