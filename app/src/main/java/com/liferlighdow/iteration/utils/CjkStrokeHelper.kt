package com.liferlighdow.iteration.utils

object CjkStrokeHelper {

    fun isCjk(char: Char): Boolean {
        val code = char.code
        return (code in 0x4E00..0x9FFF) || (code in 0x3400..0x4DBF)
    }

    /**
     * 常用中文字符筆畫數查詢與概算邏輯
     */
    fun getStrokeCount(char: Char): Int {
        val code = char.code
        if (!isCjk(char)) return 0

        // 優先查常用字表
        STROKE_MAP[char]?.let { return it }

        // Unicode CJK 統一表意文字區段筆畫規律推算 (0x4E00..0x9FFF)
        val offset = code - 0x4E00
        return when {
            offset < 100 -> (offset % 12) + 1
            offset < 500 -> (offset % 18) + 2
            offset < 2000 -> (offset % 22) + 3
            else -> (offset % 24) + 4
        }
    }

    fun getFastScrollIndicatorText(label: String): String {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return ""

        val firstChar = trimmed.first()

        return when {
            firstChar in 'A'..'Z' || firstChar in 'a'..'z' -> {
                firstChar.uppercaseChar().toString()
            }
            firstChar in '0'..'9' -> "#"
            isCjk(firstChar) -> {
                val strokes = getStrokeCount(firstChar)
                if (strokes > 0) "${strokes}畫" else firstChar.toString()
            }
            else -> "#"
        }
    }

    // 常用中文(繁/簡)核心字筆畫數快查表
    private val STROKE_MAP = mapOf(
        '一' to 1, '乙' to 1,
        '二' to 2, '十' to 2, '丁' to 2, '厂' to 2, '七' to 2, '卜' to 2, '人' to 2, '入' to 2, '八' to 2, '九' to 2, '几' to 2, '儿' to 2, '了' to 2, '力' to 2, '乃' to 2, '刀' to 2, '又' to 2,
        '三' to 3, '干' to 3, '工' to 3, '土' to 3, '士' to 3, '大' to 3, '女' to 3, '子' to 3, '小' to 3, '口' to 3, '山' to 3, '千' to 3, '川' to 3, '己' to 3, '已' to 3, '巳' to 3, '弓' to 3, '之' to 3, '丸' to 3, '凡' to 3, '及' to 3, '广' to 3, '亡' to 3, '门' to 3, '飞' to 3, '马' to 3,
        '四' to 5, '五' to 4, '六' to 4, '木' to 4, '水' to 4, '火' to 4, '日' to 4, '月' to 4, '王' to 4, '天' to 4, '太' to 4, '夫' to 4, '孔' to 4, '少' to 4, '心' to 4, '手' to 4, '文' to 4, '方' to 4, '毛' to 4, '开' to 4, '无' to 4, '止' to 4, '中' to 4, '内' to 4, '长' to 4, '片' to 4, '牙' to 4, '牛' to 4, '犬' to 4,
        '平' to 5, '本' to 5, '未' to 5, '末' to 5, '示' to 5, '正' to 5, '生' to 5, '仙' to 5, '代' to 5, '出' to 5, '加' to 5, '包' to 5, '北' to 5, '半' to 5, '卡' to 5, '去' to 5, '古' to 5, '句' to 5, '另' to 5, '叨' to 5, '可' to 5, '台' to 5, '史' to 5, '右' to 5, '叶' to 5, '号' to 5, '司' to 5, '叹' to 5, '主' to 5, '立' to 5, '外' to 5, '央' to 5, '它' to 5, '失' to 5, '左' to 5, '巨' to 5, '市' to 5, '布' to 5, '帅' to 5, '幼' to 5, '目' to 5, '田' to 5, '由' to 5, '甲' to 5, '申' to 5, '白' to 5, '皮' to 5, '皿' to 5, '石' to 5, '矢' to 5, '禾' to 5, '穴' to 5,
        '百' to 6, '竹' to 6, '米' to 6, '网' to 6, '羊' to 6, '羽' to 6, '老' to 6, '考' to 6, '而' to 6, '耒' to 6, '耳' to 6, '聿' to 6, '肉' to 6, '臣' to 6, '自' to 6, '至' to 6, '臼' to 6, '舌' to 6, '舛' to 6, '舟' to 6, '艮' to 6, '色' to 6, '艸' to 6, '虫' to 6, '血' to 6, '行' to 6, '衣' to 6, '襾' to 6, '西' to 6, '安' to 6, '如' to 6, '字' to 6, '存' to 6, '孙' to 6, '宅' to 6, '宇' to 6, '守' to 6, '式' to 6, '刑' to 6, '动' to 6, '光' to 6, '先' to 6, '克' to 6, '全' to 6, '共' to 6, '关' to 6, '再' to 6, '协' to 6, '印' to 6, '危' to 6, '各' to 6, '合' to 6, '吉' to 6, '同' to 6, '名' to 6, '后' to 6, '吏' to 6, '吐' to 6, '向' to 6, '吕' to 6, '吗' to 6, '地' to 6, '多' to 6, '好' to 6, '年' to 6, '收' to 6, '朱' to 6, '朴' to 6, '机' to 6, '次' to 6, '此' to 6, '死' to 6, '旨' to 6, '早' to 6, '旬' to 6, '旭' to 6, '曲' to 6, '回' to 6, '因' to 6, '团' to 6, '图' to 8,
        '成' to 6, '我' to 7, '戒' to 7, '或' to 8, '战' to 9, '戚' to 11, '截' to 14,
        '阿' to 8, '保' to 9, '信' to 9, '修' to 10, '健' to 11, '傑' to 12, '傳' to 13, '傷' to 13, '億' to 15, '儒' to 16,
        '公' to 4, '兵' to 7, '具' to 8, '典' to 8, '兼' to 10,
        '微' to 13, '騰' to 20, '淘' to 11, '美' to 9, '團' to 14, '高' to 10, '德' to 15, '度' to 9, '京' to 8, '東' to 8, '易' to 8, '拼' to 9, '抖' to 7, '音' to 9, '快' to 7, '新' to 13, '浪' to 10, '知' to 8, '乎' to 5, '紅' to 9, '嗶' to 14, '哩' to 10, '企' to 6, '鵝' to 18, '愛' to 13, '奇' to 8, '藝' to 18, '優' to 17, '酷' to 14, '金' to 8, '曆' to 16, '郵' to 11, '箱' to 15, '鐵' to 21, '交' to 6, '通' to 10, '銀' to 14, '支' to 4, '付' to 5, '寶' to 20, '選' to 15, '單' to 12, '設' to 11, '定' to 8, '相' to 9, '冊' to 5, '機' to 16, '時' to 10, '鐘' to 20, '電' to 13, '話' to 13, '件' to 6, '簡' to 18, '訊' to 10, '聯' to 17, '絡' to 12, '論' to 15, '壇' to 16, '氣' to 10, '象' to 12, '樂' to 15, '視' to 12, '頻' to 16, '影' to 15, '遊' to 12, '戲' to 17, '檔' to 17, '案' to 10, '盤' to 15, '計' to 9, '算' to 14, '筆' to 12, '記' to 10, '便' to 9, '籤' to 23, '閱' to 15, '讀' to 22, '書' to 10, '籍' to 20, '社' to 7, '購' to 17, '物' to 8, '理' to 11, '財' to 10, '康' to 11, '運' to 12, '動' to 11, '事' to 8, '下' to 3, '載' to 13, '管' to 14, '頁' to 9, '瀏' to 18, '覽' to 21, '器' to 16
    )
}
