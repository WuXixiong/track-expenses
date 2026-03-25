package com.example.ledgerapp.notification

import com.example.ledgerapp.common.TransactionType

object AutoRecordTextClassifier {
    fun suggestCategory(type: String, text: String): String {
        val normalized = text.lowercase()

        return when (type) {
            TransactionType.EXPENSE -> expenseMappings.firstOrNull { mapping ->
                mapping.keywords.any { normalized.contains(it) }
            }?.categoryName ?: "其他"

            TransactionType.INCOME -> incomeMappings.firstOrNull { mapping ->
                mapping.keywords.any { normalized.contains(it) }
            }?.categoryName ?: "其他"

            else -> "其他"
        }
    }

    private val expenseMappings = listOf(
        CategoryKeywordMapping(
            categoryName = "餐饮",
            keywords = listOf(
                "餐", "外卖", "奶茶", "咖啡", "早餐", "午餐", "晚餐", "宵夜",
                "瑞幸", "星巴克", "麦当劳", "肯德基", "茶百道", "喜茶", "饿了么", "美团",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "交通",
            keywords = listOf(
                "打车", "出租", "滴滴", "高德", "地铁", "公交", "车费", "火车", "高铁",
                "机票", "加油", "停车", "etc", "出行",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "购物",
            keywords = listOf(
                "淘宝", "天猫", "京东", "拼多多", "抖音", "小红书", "商城", "超市",
                "便利店", "盒马", "山姆", "购物", "买菜",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "日用",
            keywords = listOf(
                "日用", "纸巾", "洗衣液", "洗发水", "电费", "水费", "燃气", "话费",
                "宽带", "文具", "家清", "生活缴费",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "娱乐",
            keywords = listOf(
                "电影", "游戏", "steam", "会员", "腾讯视频", "爱奇艺", "优酷", "ktv",
                "演出", "门票", "网易云", "qq音乐",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "医疗",
            keywords = listOf(
                "医院", "药店", "药房", "诊所", "挂号", "体检", "医保", "医疗",
            ),
        ),
        CategoryKeywordMapping(
            categoryName = "住房",
            keywords = listOf(
                "房租", "租金", "物业", "酒店", "民宿", "住房", "公寓",
            ),
        ),
    )

    private val incomeMappings = listOf(
        CategoryKeywordMapping(
            categoryName = "工资",
            keywords = listOf("工资", "薪资", "薪水", "发薪", "工资到账"),
        ),
        CategoryKeywordMapping(
            categoryName = "奖金",
            keywords = listOf("奖金", "绩效", "提成", "年终奖", "红包"),
        ),
        CategoryKeywordMapping(
            categoryName = "兼职",
            keywords = listOf("兼职", "稿费", "劳务", "外快", "接单"),
        ),
        CategoryKeywordMapping(
            categoryName = "理财",
            keywords = listOf("利息", "收益", "分红", "理财", "余额宝", "基金"),
        ),
    )

    private data class CategoryKeywordMapping(
        val categoryName: String,
        val keywords: List<String>,
    )
}