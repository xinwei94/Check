package com.zn.check.target.add.create.vm

import com.zn.check.target.R
import com.zn.check.target.add.create.bean.TargetResourceItem

object TargetResourceFactory {

    private const val DEFAULT_COLOR_RES_ID = 11

    private const val DEFAULT_ICON_RES_ID = 1001

    private val colorResList by lazy { createColorResList() }

    private val iconResList by lazy { createIconResList() }

    fun getColorResId(id: Int): Int {
        val item = colorResList.firstOrNull { it.id == id }
        if (item != null) {
            return item.resId
        }
        val defaultItem = colorResList.firstOrNull { it.id == DEFAULT_COLOR_RES_ID }
        if (defaultItem != null) {
            return defaultItem.resId
        }
        return com.zn.check.base.R.color.base_color_main
    }

    fun createColorResList(): List<TargetResourceItem.ColorResItem> = buildList {
        for (group in 1..10) {
            for (shade in 1..8) {
                val resourceName = "target_task_${group}_$shade"
                val resourceId = R.color::class.java.getField(resourceName).getInt(null)
                val id = group * 10 + shade
                add(TargetResourceItem.ColorResItem(id, resourceId))
            }
        }
    }

    fun getIconResId(id: Int): Int {
        val item = iconResList.firstOrNull { it.id == id }
        if (item != null) {
            return item.resId
        }
        val defaultItem = iconResList.firstOrNull { it.id == DEFAULT_ICON_RES_ID }
        if (defaultItem != null) {
            return defaultItem.resId
        }
        return com.zn.check.base.R.drawable.base_svg_icon_light_mode
    }
    fun createIconResList(): List<TargetResourceItem.IconResItem> {
        return listOf(
            // 天气
            TargetResourceItem.IconResItem(1001, com.zn.check.base.R.drawable.base_svg_icon_light_mode),
            TargetResourceItem.IconResItem(1002, com.zn.check.base.R.drawable.base_svg_icon_weather_snowy),
            TargetResourceItem.IconResItem(1003, com.zn.check.base.R.drawable.base_svg_icon_ac_unit),
            TargetResourceItem.IconResItem(1004, com.zn.check.base.R.drawable.base_svg_icon_dark_mode),
            TargetResourceItem.IconResItem(1005, com.zn.check.base.R.drawable.base_svg_icon_electric_bolt),

            // 运动
            TargetResourceItem.IconResItem(1101, com.zn.check.base.R.drawable.base_svg_icon_directions_walk),
            TargetResourceItem.IconResItem(1102, com.zn.check.base.R.drawable.base_svg_icon_directions_run),
            TargetResourceItem.IconResItem(1103, com.zn.check.base.R.drawable.base_svg_icon_accessibility_new),
            TargetResourceItem.IconResItem(1104, com.zn.check.base.R.drawable.base_svg_icon_downhill_skiing),
            TargetResourceItem.IconResItem(1105, com.zn.check.base.R.drawable.base_svg_icon_hiking),
            TargetResourceItem.IconResItem(1106, com.zn.check.base.R.drawable.base_svg_icon_kitesurfing),
            TargetResourceItem.IconResItem(1107, com.zn.check.base.R.drawable.base_svg_icon_nordic_walking),
            TargetResourceItem.IconResItem(1108, com.zn.check.base.R.drawable.base_svg_icon_hail),
            TargetResourceItem.IconResItem(1109, com.zn.check.base.R.drawable.base_svg_icon_snowboarding),
            TargetResourceItem.IconResItem(1110, com.zn.check.base.R.drawable.base_svg_icon_skateboarding),
            TargetResourceItem.IconResItem(1111, com.zn.check.base.R.drawable.base_svg_icon_sports_gymnastics),
            TargetResourceItem.IconResItem(1112, com.zn.check.base.R.drawable.base_svg_icon_sports_handball),
            TargetResourceItem.IconResItem(1113, com.zn.check.base.R.drawable.base_svg_icon_sports_martial_arts),
            TargetResourceItem.IconResItem(1114, com.zn.check.base.R.drawable.base_svg_icon_sprint),
            TargetResourceItem.IconResItem(1115, com.zn.check.base.R.drawable.base_svg_icon_self_improvement),
            TargetResourceItem.IconResItem(1116, com.zn.check.base.R.drawable.base_svg_icon_surfing),
            TargetResourceItem.IconResItem(1117, com.zn.check.base.R.drawable.base_svg_icon_kayaking),
            TargetResourceItem.IconResItem(1118, com.zn.check.base.R.drawable.base_svg_icon_pool),
            TargetResourceItem.IconResItem(1119, com.zn.check.base.R.drawable.base_svg_icon_sports_kabaddi),
            TargetResourceItem.IconResItem(1120, com.zn.check.base.R.drawable.base_svg_icon_person_play),
            TargetResourceItem.IconResItem(1121, com.zn.check.base.R.drawable.base_svg_icon_person_celebrate),
            TargetResourceItem.IconResItem(1122, com.zn.check.base.R.drawable.base_svg_icon_fitness_center),
            TargetResourceItem.IconResItem(1123, com.zn.check.base.R.drawable.base_svg_icon_exercise),
            TargetResourceItem.IconResItem(1124, com.zn.check.base.R.drawable.base_svg_icon_readiness_score),
            TargetResourceItem.IconResItem(1125, com.zn.check.base.R.drawable.base_svg_icon_sports_motorsports),
            TargetResourceItem.IconResItem(1126, com.zn.check.base.R.drawable.base_svg_icon_sports_score),
            TargetResourceItem.IconResItem(1127, com.zn.check.base.R.drawable.base_svg_icon_flag_2),

            // 球类
            TargetResourceItem.IconResItem(1201, com.zn.check.base.R.drawable.base_svg_icon_sports_soccer),
            TargetResourceItem.IconResItem(1202, com.zn.check.base.R.drawable.base_svg_icon_sports_basketball),
            TargetResourceItem.IconResItem(1203, com.zn.check.base.R.drawable.base_svg_icon_sports_volleyball),
            TargetResourceItem.IconResItem(1204, com.zn.check.base.R.drawable.base_svg_icon_badminton),
            TargetResourceItem.IconResItem(1205, com.zn.check.base.R.drawable.base_svg_icon_sports_tennis),

            // 交通工具
            TargetResourceItem.IconResItem(1301, com.zn.check.base.R.drawable.base_svg_icon_pedal_bike),
            TargetResourceItem.IconResItem(1302, com.zn.check.base.R.drawable.base_svg_icon_train),
            TargetResourceItem.IconResItem(1303, com.zn.check.base.R.drawable.base_svg_icon_two_wheeler),
            TargetResourceItem.IconResItem(1304, com.zn.check.base.R.drawable.base_svg_icon_local_taxi),
            TargetResourceItem.IconResItem(1305, com.zn.check.base.R.drawable.base_svg_icon_directions_car),
            TargetResourceItem.IconResItem(1306, com.zn.check.base.R.drawable.base_svg_icon_toys),
            TargetResourceItem.IconResItem(1307, com.zn.check.base.R.drawable.base_svg_icon_directions_bus),
            TargetResourceItem.IconResItem(1308, com.zn.check.base.R.drawable.base_svg_icon_local_shipping),
            TargetResourceItem.IconResItem(1309, com.zn.check.base.R.drawable.base_svg_icon_agriculture),
            TargetResourceItem.IconResItem(1310, com.zn.check.base.R.drawable.base_svg_icon_subway),
            TargetResourceItem.IconResItem(1311, com.zn.check.base.R.drawable.base_svg_icon_garage),
            TargetResourceItem.IconResItem(1312, com.zn.check.base.R.drawable.base_svg_icon_flight),
            TargetResourceItem.IconResItem(1313, com.zn.check.base.R.drawable.base_svg_icon_flight_takeoff),
            TargetResourceItem.IconResItem(1314, com.zn.check.base.R.drawable.base_svg_icon_directions_boat),
            TargetResourceItem.IconResItem(1315, com.zn.check.base.R.drawable.base_svg_icon_sailing),

            // 表情
            TargetResourceItem.IconResItem(1401, com.zn.check.base.R.drawable.base_svg_icon_sentiment_dissatisfied),
            TargetResourceItem.IconResItem(1402, com.zn.check.base.R.drawable.base_svg_icon_sentiment_extremely_dissatisfied),
            TargetResourceItem.IconResItem(1403, com.zn.check.base.R.drawable.base_svg_icon_sentiment_neutral),
            TargetResourceItem.IconResItem(1404, com.zn.check.base.R.drawable.base_svg_icon_sentiment_satisfied),
            TargetResourceItem.IconResItem(1405, com.zn.check.base.R.drawable.base_svg_icon_sentiment_very_dissatisfied),
            TargetResourceItem.IconResItem(1406, com.zn.check.base.R.drawable.base_svg_icon_sentiment_very_satisfied),
            TargetResourceItem.IconResItem(1407, com.zn.check.base.R.drawable.base_svg_icon_mood),
            TargetResourceItem.IconResItem(1408, com.zn.check.base.R.drawable.base_svg_icon_child_care),
            TargetResourceItem.IconResItem(1409, com.zn.check.base.R.drawable.base_svg_icon_smart_toy),

            // 生活
            TargetResourceItem.IconResItem(1501, com.zn.check.base.R.drawable.base_svg_icon_accessible),
            TargetResourceItem.IconResItem(1502, com.zn.check.base.R.drawable.base_svg_icon_bath_soak),
            TargetResourceItem.IconResItem(1503, com.zn.check.base.R.drawable.base_svg_icon_bathtub),
            TargetResourceItem.IconResItem(1504, com.zn.check.base.R.drawable.base_svg_icon_hotel),
            TargetResourceItem.IconResItem(1505, com.zn.check.base.R.drawable.base_svg_icon_interactive_space),
            TargetResourceItem.IconResItem(1506, com.zn.check.base.R.drawable.base_svg_icon_bed),
            TargetResourceItem.IconResItem(1507, com.zn.check.base.R.drawable.base_svg_icon_chair),
            TargetResourceItem.IconResItem(1508, com.zn.check.base.R.drawable.base_svg_icon_checkroom),
            TargetResourceItem.IconResItem(1509, com.zn.check.base.R.drawable.base_svg_icon_laundry),
            TargetResourceItem.IconResItem(1510, com.zn.check.base.R.drawable.base_svg_icon_nature_people),
            TargetResourceItem.IconResItem(1511, com.zn.check.base.R.drawable.base_svg_icon_deck),
            TargetResourceItem.IconResItem(1512, com.zn.check.base.R.drawable.base_svg_icon_dine_lamp),
            TargetResourceItem.IconResItem(1513, com.zn.check.base.R.drawable.base_svg_icon_dining),
            TargetResourceItem.IconResItem(1514, com.zn.check.base.R.drawable.base_svg_icon_flatware),
            TargetResourceItem.IconResItem(1515, com.zn.check.base.R.drawable.base_svg_icon_display_group),
            TargetResourceItem.IconResItem(1516, com.zn.check.base.R.drawable.base_svg_icon_coffee),
            TargetResourceItem.IconResItem(1517, com.zn.check.base.R.drawable.base_svg_icon_light),
            TargetResourceItem.IconResItem(1518, com.zn.check.base.R.drawable.base_svg_icon_shopping_cart),
            TargetResourceItem.IconResItem(1519, com.zn.check.base.R.drawable.base_svg_icon_shopping_bag),
            TargetResourceItem.IconResItem(1520, com.zn.check.base.R.drawable.base_svg_icon_water),
            TargetResourceItem.IconResItem(1521, com.zn.check.base.R.drawable.base_svg_icon_water_full),
            TargetResourceItem.IconResItem(1522, com.zn.check.base.R.drawable.base_svg_icon_cake),
            TargetResourceItem.IconResItem(1523, com.zn.check.base.R.drawable.base_svg_icon_featured_seasonal_and_gifts),
            TargetResourceItem.IconResItem(1524, com.zn.check.base.R.drawable.base_svg_icon_kanji_alcohol),
            TargetResourceItem.IconResItem(1525, com.zn.check.base.R.drawable.base_svg_icon_yakitori),

            // 工作学习
            TargetResourceItem.IconResItem(1601, com.zn.check.base.R.drawable.base_svg_icon_school),
            TargetResourceItem.IconResItem(1602, com.zn.check.base.R.drawable.base_svg_icon_import_contacts),
            TargetResourceItem.IconResItem(1603, com.zn.check.base.R.drawable.base_svg_icon_menu_book),
            TargetResourceItem.IconResItem(1604, com.zn.check.base.R.drawable.base_svg_icon_receipt_long),
            TargetResourceItem.IconResItem(1605, com.zn.check.base.R.drawable.base_svg_icon_description),
            TargetResourceItem.IconResItem(1606, com.zn.check.base.R.drawable.base_svg_icon_mail),
            TargetResourceItem.IconResItem(1607, com.zn.check.base.R.drawable.base_svg_icon_calendar_month),
            TargetResourceItem.IconResItem(1608, com.zn.check.base.R.drawable.base_svg_icon_event_available),
            TargetResourceItem.IconResItem(1609, com.zn.check.base.R.drawable.base_svg_icon_picture_as_pdf),
            TargetResourceItem.IconResItem(1610, com.zn.check.base.R.drawable.base_svg_icon_calculate),
            TargetResourceItem.IconResItem(1611, com.zn.check.base.R.drawable.base_svg_icon_person_edit),
            TargetResourceItem.IconResItem(1612, com.zn.check.base.R.drawable.base_svg_icon_person_search),
            TargetResourceItem.IconResItem(1613, com.zn.check.base.R.drawable.base_svg_icon_record_voice_over),
            TargetResourceItem.IconResItem(1614, com.zn.check.base.R.drawable.base_svg_icon_supervisor_account),
            TargetResourceItem.IconResItem(1615, com.zn.check.base.R.drawable.base_svg_icon_supervised_user_circle),
            TargetResourceItem.IconResItem(1616, com.zn.check.base.R.drawable.base_svg_icon_shield_person),
            TargetResourceItem.IconResItem(1617, com.zn.check.base.R.drawable.base_svg_icon_account_box),
            TargetResourceItem.IconResItem(1618, com.zn.check.base.R.drawable.base_svg_icon_psychology),
            TargetResourceItem.IconResItem(1619, com.zn.check.base.R.drawable.base_svg_icon_print),
            TargetResourceItem.IconResItem(1620, com.zn.check.base.R.drawable.base_svg_icon_piano),
            TargetResourceItem.IconResItem(1621, com.zn.check.base.R.drawable.base_svg_icon_chat),
            TargetResourceItem.IconResItem(1622, com.zn.check.base.R.drawable.base_svg_icon_id_card),
            TargetResourceItem.IconResItem(1623, com.zn.check.base.R.drawable.base_svg_icon_badge),
            TargetResourceItem.IconResItem(1624, com.zn.check.base.R.drawable.base_svg_icon_edit_note),
            TargetResourceItem.IconResItem(1625, com.zn.check.base.R.drawable.base_svg_icon_build),
            TargetResourceItem.IconResItem(1626, com.zn.check.base.R.drawable.base_svg_icon_save),

            // 地图、建筑
            TargetResourceItem.IconResItem(1701, com.zn.check.base.R.drawable.base_svg_icon_distance),
            TargetResourceItem.IconResItem(1702, com.zn.check.base.R.drawable.base_svg_icon_account_balance),
            TargetResourceItem.IconResItem(1703, com.zn.check.base.R.drawable.base_svg_icon_storefront),

            // 设备
            TargetResourceItem.IconResItem(1801, com.zn.check.base.R.drawable.base_svg_icon_desktop_windows),
            TargetResourceItem.IconResItem(1802, com.zn.check.base.R.drawable.base_svg_icon_devices),
            TargetResourceItem.IconResItem(1803, com.zn.check.base.R.drawable.base_svg_icon_laptop_mac),
            TargetResourceItem.IconResItem(1804, com.zn.check.base.R.drawable.base_svg_icon_computer),
            TargetResourceItem.IconResItem(1805, com.zn.check.base.R.drawable.base_svg_icon_keyboard),
            TargetResourceItem.IconResItem(1806, com.zn.check.base.R.drawable.base_svg_icon_mouse),
            TargetResourceItem.IconResItem(1807, com.zn.check.base.R.drawable.base_svg_icon_memory),
            TargetResourceItem.IconResItem(1808, com.zn.check.base.R.drawable.base_svg_icon_call),
            TargetResourceItem.IconResItem(1809, com.zn.check.base.R.drawable.base_svg_icon_headphones),
            TargetResourceItem.IconResItem(1810, com.zn.check.base.R.drawable.base_svg_icon_watch),
            TargetResourceItem.IconResItem(1811, com.zn.check.base.R.drawable.base_svg_icon_watch_screentime),
            TargetResourceItem.IconResItem(1812, com.zn.check.base.R.drawable.base_svg_icon_sports_esports),
            TargetResourceItem.IconResItem(1813, com.zn.check.base.R.drawable.base_svg_icon_stadia_controller),
            TargetResourceItem.IconResItem(1814, com.zn.check.base.R.drawable.base_svg_icon_videocam),
            TargetResourceItem.IconResItem(1815, com.zn.check.base.R.drawable.base_svg_icon_radio),
            TargetResourceItem.IconResItem(1816, com.zn.check.base.R.drawable.base_svg_icon_schedule),
            TargetResourceItem.IconResItem(1817, com.zn.check.base.R.drawable.base_svg_icon_alarm),
            TargetResourceItem.IconResItem(1818, com.zn.check.base.R.drawable.base_svg_icon_snooze),

            // 图标
            TargetResourceItem.IconResItem(1901, com.zn.check.base.R.drawable.base_svg_icon_bookmark),
            TargetResourceItem.IconResItem(1902, com.zn.check.base.R.drawable.base_svg_icon_bookmarks),
            TargetResourceItem.IconResItem(1903, com.zn.check.base.R.drawable.base_svg_icon_bookmark_heart),
            TargetResourceItem.IconResItem(1904, com.zn.check.base.R.drawable.base_svg_icon_sell),
            TargetResourceItem.IconResItem(1905, com.zn.check.base.R.drawable.base_svg_icon_edit_square),
            TargetResourceItem.IconResItem(1906, com.zn.check.base.R.drawable.base_svg_icon_pet_supplies),
            TargetResourceItem.IconResItem(1907, com.zn.check.base.R.drawable.base_svg_icon_phishing),
            TargetResourceItem.IconResItem(1908, com.zn.check.base.R.drawable.base_svg_icon_anchor),
            TargetResourceItem.IconResItem(1909, com.zn.check.base.R.drawable.base_svg_icon_language),
            TargetResourceItem.IconResItem(1910, com.zn.check.base.R.drawable.base_svg_icon_target),
            TargetResourceItem.IconResItem(1911, com.zn.check.base.R.drawable.base_svg_icon_target_check),
            TargetResourceItem.IconResItem(1912, com.zn.check.base.R.drawable.base_svg_icon_task_alt),
            TargetResourceItem.IconResItem(1913, com.zn.check.base.R.drawable.base_svg_icon_nest_heat_link_e),
            TargetResourceItem.IconResItem(1914, com.zn.check.base.R.drawable.base_svg_icon_trophy),
            TargetResourceItem.IconResItem(1915, com.zn.check.base.R.drawable.base_svg_icon_celebration),
            TargetResourceItem.IconResItem(1916, com.zn.check.base.R.drawable.base_svg_icon_music_note),
            TargetResourceItem.IconResItem(1917, com.zn.check.base.R.drawable.base_svg_icon_music_note_2),
            TargetResourceItem.IconResItem(1918, com.zn.check.base.R.drawable.base_svg_icon_camera),
            TargetResourceItem.IconResItem(1919, com.zn.check.base.R.drawable.base_svg_icon_nest_heat_link_gen_3),
            TargetResourceItem.IconResItem(1920, com.zn.check.base.R.drawable.base_svg_icon_all_inclusive),
            TargetResourceItem.IconResItem(1921, com.zn.check.base.R.drawable.base_svg_icon_attachment),
            TargetResourceItem.IconResItem(1922, com.zn.check.base.R.drawable.base_svg_icon_balance),
            TargetResourceItem.IconResItem(1923, com.zn.check.base.R.drawable.base_svg_icon_battery_charging_full),
            TargetResourceItem.IconResItem(1924, com.zn.check.base.R.drawable.base_svg_icon_cell_tower),
            TargetResourceItem.IconResItem(1925, com.zn.check.base.R.drawable.base_svg_icon_contrast),
            TargetResourceItem.IconResItem(1926, com.zn.check.base.R.drawable.base_svg_icon_campaign),
            TargetResourceItem.IconResItem(1927, com.zn.check.base.R.drawable.base_svg_icon_circle_notifications),
            TargetResourceItem.IconResItem(1928, com.zn.check.base.R.drawable.base_svg_icon_notifications),
            TargetResourceItem.IconResItem(1929, com.zn.check.base.R.drawable.base_svg_icon_warning),
            TargetResourceItem.IconResItem(1930, com.zn.check.base.R.drawable.base_svg_icon_error),
            TargetResourceItem.IconResItem(1931, com.zn.check.base.R.drawable.base_svg_icon_help),
            TargetResourceItem.IconResItem(1932, com.zn.check.base.R.drawable.base_svg_icon_stars),
            TargetResourceItem.IconResItem(1933, com.zn.check.base.R.drawable.base_svg_icon_device_thermostat),
            TargetResourceItem.IconResItem(1934, com.zn.check.base.R.drawable.base_svg_icon_thermostat),
            TargetResourceItem.IconResItem(1935, com.zn.check.base.R.drawable.base_svg_icon_hourglass),
            TargetResourceItem.IconResItem(1936, com.zn.check.base.R.drawable.base_svg_icon_science),
            TargetResourceItem.IconResItem(1937, com.zn.check.base.R.drawable.base_svg_icon_floor),
            TargetResourceItem.IconResItem(1938, com.zn.check.base.R.drawable.base_svg_icon_elevation),
            TargetResourceItem.IconResItem(1939, com.zn.check.base.R.drawable.base_svg_icon_leaderboard),
            TargetResourceItem.IconResItem(1940, com.zn.check.base.R.drawable.base_svg_icon_monitoring),
            TargetResourceItem.IconResItem(1941, com.zn.check.base.R.drawable.base_svg_icon_newsstand),
            TargetResourceItem.IconResItem(1942, com.zn.check.base.R.drawable.base_svg_icon_trending_down),
            TargetResourceItem.IconResItem(1943, com.zn.check.base.R.drawable.base_svg_icon_extension),
            TargetResourceItem.IconResItem(1944, com.zn.check.base.R.drawable.base_svg_icon_link),
            TargetResourceItem.IconResItem(1945, com.zn.check.base.R.drawable.base_svg_icon_lock),
            TargetResourceItem.IconResItem(1946, com.zn.check.base.R.drawable.base_svg_icon_lock_open),
            TargetResourceItem.IconResItem(1947, com.zn.check.base.R.drawable.base_svg_icon_luggage),
            TargetResourceItem.IconResItem(1948, com.zn.check.base.R.drawable.base_svg_icon_mode_fan),
            TargetResourceItem.IconResItem(1949, com.zn.check.base.R.drawable.base_svg_icon_pacemaker),
            TargetResourceItem.IconResItem(1950, com.zn.check.base.R.drawable.base_svg_icon_attach_money),
            TargetResourceItem.IconResItem(1951, com.zn.check.base.R.drawable.base_svg_icon_paid),
            TargetResourceItem.IconResItem(1952, com.zn.check.base.R.drawable.base_svg_icon_payments),
            TargetResourceItem.IconResItem(1953, com.zn.check.base.R.drawable.base_svg_icon_security),
            TargetResourceItem.IconResItem(1954, com.zn.check.base.R.drawable.base_svg_icon_license),
            TargetResourceItem.IconResItem(1955, com.zn.check.base.R.drawable.base_svg_icon_swords),
            TargetResourceItem.IconResItem(1956, com.zn.check.base.R.drawable.base_svg_icon_tools_ladder),
            TargetResourceItem.IconResItem(1957, com.zn.check.base.R.drawable.base_svg_icon_tools_power_drill),
            TargetResourceItem.IconResItem(1958, com.zn.check.base.R.drawable.base_svg_icon_volunteer_activism),
            TargetResourceItem.IconResItem(1959, com.zn.check.base.R.drawable.base_svg_icon_wb_incandescent),
            TargetResourceItem.IconResItem(1960, com.zn.check.base.R.drawable.base_svg_icon_g_translate),
            TargetResourceItem.IconResItem(1961, com.zn.check.base.R.drawable.base_svg_icon_qr_code_scanner),
        )
    }
}


