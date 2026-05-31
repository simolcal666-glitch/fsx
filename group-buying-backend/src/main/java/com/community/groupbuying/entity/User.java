package com.community.groupbuying.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String realName;
    private Integer gender; // 0: 未知, 1: 男, 2: 女
    private String avatar;
    private Integer status; // 0: 禁用, 1: 启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
