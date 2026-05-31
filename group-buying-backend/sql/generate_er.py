#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""生成社区团购系统 - 核心业务表 ER 图 (PNG)"""

import graphviz
import os

g = graphviz.Digraph(
    'er',
    format='png',
    engine='dot',
    graph_attr={
        'rankdir': 'TB',
        'dpi': '150',
        'bgcolor': 'white',
        'pad': '0.5',
        'nodesep': '1.0',
        'ranksep': '1.5',
        'fontname': 'Microsoft YaHei',
        'label': '社区团购系统 - 核心表 ER 图',
        'labelloc': 't',
        'fontsize': '22',
        'fontcolor': '#2c3e50',
    },
    node_attr={
        'shape': 'plain',
        'fontname': 'Microsoft YaHei',
    },
    edge_attr={
        'fontname': 'Microsoft YaHei',
        'fontsize': '10',
        'color': '#7f8c8d',
        'fontcolor': '#7f8c8d',
    }
)

PK_COLOR = '#e74c3c'
FK_COLOR = '#3498db'


def make_table(name, comment, columns, color='#2c3e50'):
    rows = [
        f'<TR><TD COLSPAN="3" BGCOLOR="{color}"><FONT COLOR="white" POINT-SIZE="14"><B>{name}</B></FONT>'
        f'<BR/><FONT COLOR="#bdc3c7" POINT-SIZE="9">{comment}</FONT></TD></TR>'
    ]
    for col in columns:
        marks = []
        if col.get('pk'):
            marks.append(f'<FONT COLOR="{PK_COLOR}"><B>PK</B></FONT>')
        if col.get('fk'):
            marks.append(f'<FONT COLOR="{FK_COLOR}"><B>FK</B></FONT>')
        m = ' '.join(marks)
        mark_td = f'<TD><FONT POINT-SIZE="10">{m}</FONT></TD>' if m else '<TD></TD>'
        rows.append(
            f'<TR>{mark_td}'
            f'<TD ALIGN="LEFT"><FONT POINT-SIZE="11"><B>{col["name"]}</B></FONT></TD>'
            f'<TD ALIGN="LEFT"><FONT POINT-SIZE="10" COLOR="#95a5a6">{col["type"]}</FONT></TD></TR>'
        )
    return f'<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0" CELLPADDING="7">{"".join(rows)}</TABLE>>'


def rel(a, b, edge_label='', arrow='crow', arrowtail='none'):
    attrs = {
        'style': 'solid',
        'arrowhead': arrow,
        'arrowtail': arrowtail,
        'dir': 'forward' if arrow != 'none' else 'both' if arrowtail != 'none' else 'none',
        'color': '#95a5a6',
    }
    if edge_label:
        attrs['label'] = edge_label
        attrs['fontcolor'] = '#2c3e50'
    g.edge(a, b, **attrs)


# ======================== 表定义 ========================

add = lambda name, comment, cols, color: g.node(name, label=make_table(name, comment, cols, color))

# 用户
add('user', '用户表', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'username', 'type': 'VARCHAR(50)'},
    {'name': 'password', 'type': 'VARCHAR(255)'},
    {'name': 'nickname', 'type': 'VARCHAR(50)'},
    {'name': 'phone', 'type': 'VARCHAR(20)'},
    {'name': 'status', 'type': 'TINYINT'},
], '#1a5276')

# 角色
add('role', '角色表', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'name', 'type': 'VARCHAR(50)'},
    {'name': 'code', 'type': 'VARCHAR(50)'},
], '#1a5276')

# 用户角色关联
add('user_role', '用户角色关联', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'user_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'role_id', 'type': 'BIGINT', 'fk': True},
], '#1a5276')

# 商品分类
add('category', '商品分类', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'name', 'type': 'VARCHAR(50)'},
    {'name': 'sort_order', 'type': 'INT'},
], '#145a32')

# 商品
add('product', '商品表', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'category_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'name', 'type': 'VARCHAR(100)'},
    {'name': 'original_price', 'type': 'DECIMAL(10,2)'},
    {'name': 'group_price', 'type': 'DECIMAL(10,2)'},
    {'name': 'stock', 'type': 'INT'},
    {'name': 'sales', 'type': 'INT'},
    {'name': 'unit', 'type': 'VARCHAR(20)'},
    {'name': 'status', 'type': 'TINYINT'},
], '#145a32')

# 收货地址
add('address', '收货地址', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'user_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'receiver_name', 'type': 'VARCHAR(50)'},
    {'name': 'receiver_phone', 'type': 'VARCHAR(20)'},
    {'name': 'province', 'type': 'VARCHAR(50)'},
    {'name': 'city', 'type': 'VARCHAR(50)'},
    {'name': 'detail_address', 'type': 'VARCHAR(255)'},
    {'name': 'is_default', 'type': 'TINYINT'},
], '#7d6608')

# 团长
add('leader_info', '团长信息', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'user_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'real_name', 'type': 'VARCHAR(50)'},
    {'name': 'community_name', 'type': 'VARCHAR(100)'},
    {'name': 'commission_rate', 'type': 'DECIMAL(5,4)'},
    {'name': 'status', 'type': 'TINYINT'},
], '#6c3483')

# 活动
add('activity', '活动表', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'name', 'type': 'VARCHAR(100)'},
    {'name': 'type', 'type': 'TINYINT'},
    {'name': 'start_time', 'type': 'DATETIME'},
    {'name': 'end_time', 'type': 'DATETIME'},
    {'name': 'group_size', 'type': 'INT'},
    {'name': 'group_timeout_hours', 'type': 'INT'},
], '#6c3483')

# 拼团订单
add('group_order', '拼团订单', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'group_no', 'type': 'VARCHAR(50)'},
    {'name': 'activity_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'product_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'creator_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'leader_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'target_count', 'type': 'INT'},
    {'name': 'current_count', 'type': 'INT'},
    {'name': 'status', 'type': 'INT'},
    {'name': 'expire_time', 'type': 'DATETIME'},
], '#6c3483')

# 订单
add('order_info', '订单表', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'order_no', 'type': 'VARCHAR(30)'},
    {'name': 'user_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'leader_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'group_order_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'total_amount', 'type': 'DECIMAL(10,2)'},
    {'name': 'pay_amount', 'type': 'DECIMAL(10,2)'},
    {'name': 'status', 'type': 'TINYINT'},
    {'name': 'receiver_name', 'type': 'VARCHAR(50)'},
    {'name': 'receiver_address', 'type': 'VARCHAR(255)'},
    {'name': 'pay_time', 'type': 'DATETIME'},
], '#922b21')

# 订单明细
add('order_item', '订单明细', [
    {'name': 'id', 'type': 'BIGINT', 'pk': True},
    {'name': 'order_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'product_id', 'type': 'BIGINT', 'fk': True},
    {'name': 'product_name', 'type': 'VARCHAR(100)'},
    {'name': 'price', 'type': 'DECIMAL(10,2)'},
    {'name': 'quantity', 'type': 'INT'},
    {'name': 'total_price', 'type': 'DECIMAL(10,2)'},
], '#922b21')


# ======================== 关系 ========================

# 认证
rel('user', 'user_role')
rel('role', 'user_role')

# 商品
rel('category', 'product')

# 用户业务
rel('user', 'address')
rel('user', 'leader_info', '1:1', arrow='none')

# 拼团
rel('activity', 'group_order')
rel('product', 'group_order', '商品')
rel('user', 'group_order', '开团')
rel('leader_info', 'group_order', '团长')

# 订单
rel('order_info', 'order_item')
rel('user', 'order_info', '下单')
rel('leader_info', 'order_info', '团长')
rel('group_order', 'order_info', '对应')
rel('product', 'order_item', '商品')

# ======================== 输出 ========================
out = os.path.dirname(os.path.abspath(__file__))
path = g.render(filename='er_diagram', directory=out, cleanup=True)
print(f'ER 图已生成: {path}')
