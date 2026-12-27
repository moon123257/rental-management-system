const menu = {
    list() {
        return [
  {
    "backMenu": [
      {
        "child": [
          {
            "buttons": [
              "新增",
              "查看",
              "修改",
              "删除"
            ],
            "menu": "租客用户",
            "menuJump": "列表",
            "tableName": "yonghu"
          }
        ],
        "menu": "租客用户管理"
      },
      {
        "child": [
          {
            "buttons": [
              "新增",
              "查看",
              "修改",
              "删除"
            ],
            "menu": "房东",
            "menuJump": "列表",
            "tableName": "fangdong"
          }
        ],
        "menu": "房东管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "审核",
              "删除"
            ],
            "menu": "信息审批",
            "menuJump": "列表",
            "tableName": "xinxishenpi"
          }
        ],
        "menu": "信息审批管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "审核",
              "删除"
            ],
            "menu": "房屋租赁房源",
            "menuJump": "列表",
            "tableName": "fangyuanxinxi"
          }
        ],
        "menu": "房屋租赁房源管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "删除"
            ],
            "menu": "租房订单",
            "menuJump": "列表",
            "tableName": "dingdanxinxi"
          }
        ],
        "menu": "租房订单管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "修改"
            ],
            "menu": "轮播图管理",
            "tableName": "config"
          }
        ],
        "menu": "系统管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看"
            ],
            "menu": "租赁流程管理",
            "menuJump": "列表",
            "tableName": "business"
          }
        ],
        "menu": "租赁流程管理"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {
            "buttons": [
              "查看",
              "申请入住"
            ],
            "menu": "房屋租赁房源列表",
            "menuJump": "列表",
            "tableName": "fangyuanxinxi"
          }
        ],
        "menu": "房屋租赁房源模块"
      }
    ],
    "hasBackLogin": "是",
    "hasBackRegister": "否",
    "hasFrontLogin": "否",
    "hasFrontRegister": "否",
    "roleName": "管理员",
    "tableName": "users"
  },
  {
    "backMenu": [
      {
        "child": [
          {
            "buttons": [
              "查看",
              "修改",
              "删除",
              "支付"
            ],
            "menu": "租房订单",
            "menuJump": "列表",
            "tableName": "dingdanxinxi"
          }
        ],
        "menu": "租房订单管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "删除"
            ],
            "menu": "我的收藏管理",
            "tableName": "storeup"
          }
        ],
        "menu": "我的收藏管理"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {
            "buttons": [
              "查看",
              "申请入住"
            ],
            "menu": "房屋租赁房源列表",
            "menuJump": "列表",
            "tableName": "fangyuanxinxi"
          }
        ],
        "menu": "房屋租赁房源模块"
      }
    ],
    "hasBackLogin": "是",
    "hasBackRegister": "否",
    "hasFrontLogin": "是",
    "hasFrontRegister": "是",
    "roleName": "用户",
    "tableName": "yonghu"
  },
  {
    "backMenu": [
      {
        "child": [
          {
            "buttons": [
              "新增",
              "查看",
              "修改",
              "删除",
              "发布校园房源"
            ],
            "menu": "信息审批",
            "menuJump": "列表",
            "tableName": "xinxishenpi"
          }
        ],
        "menu": "信息审批管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "修改",
              "删除"
            ],
            "menu": "房屋租赁房源",
            "menuJump": "列表",
            "tableName": "fangyuanxinxi"
          }
        ],
        "menu": "房屋租赁房源管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看",
              "审核"
            ],
            "menu": "租房订单",
            "menuJump": "列表",
            "tableName": "dingdanxinxi"
          }
        ],
        "menu": "租房订单管理"
      },
      {
        "child": [
          {
            "buttons": [
              "查看"
            ],
            "menu": "租赁流程管理",
            "menuJump": "列表",
            "tableName": "business"
          }
        ],
        "menu": "租赁流程管理"
      }
    ],
    "frontMenu": [
      {
        "child": [
          {
            "buttons": [
              "查看",
              "申请入住"
            ],
            "menu": "房屋租赁房源列表",
            "menuJump": "列表",
            "tableName": "fangyuanxinxi"
          }
        ],
        "menu": "房屋租赁房源模块"
      }
    ],
    "hasBackLogin": "是",
    "hasBackRegister": "否",
    "hasFrontLogin": "是",
    "hasFrontRegister": "是",
    "roleName": "房东",
    "tableName": "fangdong"
  }
]
    }
}
export default menu;
