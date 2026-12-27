package com.controller;

import com.entity.BusinessException;
import com.service.PasswordService;
import com.utils.AuthUtil;
import com.utils.R;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ProfileController {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordService passwordService;

    @PostMapping("/profile/changePassword")
    public R changePassword(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String oldPassword = stringValue(body.get("oldPassword"));
        String newPassword = stringValue(body.get("newPassword"));
        if (StringUtils.isBlank(oldPassword) || StringUtils.isBlank(newPassword)) {
            throw new BusinessException("原密码和新密码不能为空");
        }
        if (newPassword.length() < 6 || newPassword.length() > 32) {
            throw new BusinessException("新密码长度应为6至32位");
        }
        String table = AuthUtil.tableName(request);
        String accountColumn;
        String passwordColumn;
        if ("users".equals(table)) {
            accountColumn = "username";
            passwordColumn = "password";
        } else if ("fangdong".equals(table)) {
            accountColumn = "fangdongzhanghao";
            passwordColumn = "mima";
        } else if ("yonghu".equals(table)) {
            accountColumn = "gerenzhanghao";
            passwordColumn = "mima";
        } else {
            throw new BusinessException(403, "当前角色不支持修改密码");
        }
        String sql = "SELECT " + passwordColumn + " FROM " + table + " WHERE " + accountColumn + "=? LIMIT 1";
        java.util.List<String> rows = jdbcTemplate.queryForList(sql, String.class, AuthUtil.username(request));
        if (rows.isEmpty() || !passwordService.matches(oldPassword, rows.get(0))) {
            throw new BusinessException("原密码不正确");
        }
        jdbcTemplate.update("UPDATE " + table + " SET " + passwordColumn + "=? WHERE " + accountColumn + "=?",
                passwordService.encode(newPassword), AuthUtil.username(request));
        Map<String, Object> result = new HashMap<>();
        result.put("changed", true);
        return R.ok().put("data", result);
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
