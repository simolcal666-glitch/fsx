package com.community.groupbuying.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupbuying.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
