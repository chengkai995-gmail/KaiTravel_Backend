package com.kai.demo.config

import com.kai.demo.entity.*
import com.kai.demo.repository.*
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@Component
class TourDataSeeder(
    private val tourRepo: TourRepository,
    private val tourImageRepo: TourImageRepository,
    private val sectionRepo: HomeSectionRepository,
    private val sectionItemRepo: HomeSectionItemRepository
) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (tourRepo.count() > 0) {
            println("📦 tours 已有資料，跳過 seed")
            return
        }
        println("🌱 開始 seed 旅遊假資料...")

        val tours = seedTours()
        seedTourImages(tours)
        val sections = seedSections()
        seedSectionItems(sections, tours)

        println("✅ seed 完成！共 ${tours.size} 筆行程")
    }

    private fun seedTours(): List<TourEntity> {
        data class T(val code: String, val title: String, val subtitle: String, val country: String, val city: String, val region: String,
                     val depDate: String, val retDate: String, val days: Int, val nights: Int, val price: Int, val origPrice: Int,
                     val total: Int, val avail: Int, val img: String, val desc: String, val highlights: List<String>, val tags: List<String>)

        val data = listOf(
            T("JP-TYO-001","東京迪士尼親子五日","暢遊東京市區與迪士尼","日本","東京","關東","2026-06-21","2026-06-25",5,4,39900,45900,30,12,"001","適合親子旅遊，包含東京市區、迪士尼樂園與自由活動時間。",listOf("東京市區飯店","迪士尼樂園","一天自由活動","親子友善"),listOf("親子","日本","東京","迪士尼")),
            T("JP-OSA-001","大阪京都賞楓六日","關西經典路線","日本","大阪","關西","2026-11-15","2026-11-20",6,5,45900,52000,28,8,"002","安排大阪、京都、奈良經典景點。",listOf("京都賞楓","大阪美食","奈良小鹿"),listOf("日本","大阪","京都","賞楓")),
            T("JP-HKD-001","北海道薰衣草五日","夏季限定薰衣草花海","日本","札幌","北海道","2026-07-10","2026-07-14",5,4,42900,48000,25,18,"003","富良野薰衣草、美瑛丘陵、小樽運河。",listOf("富良野花田","美瑛拼布之路","小樽運河"),listOf("日本","北海道","薰衣草","夏季")),
            T("JP-OKI-001","沖繩海島四日","碧海藍天度假首選","日本","那霸","沖繩","2026-08-01","2026-08-04",4,3,32900,38000,35,25,"004","沖繩美麗海水族館、萬座毛、國際通。",listOf("美麗海水族館","萬座毛","國際通"),listOf("日本","沖繩","海島","度假")),
            T("JP-FUK-001","九州溫泉美食五日","別府溫泉與博多拉麵","日本","福岡","九州","2026-09-05","2026-09-09",5,4,38900,43000,30,20,"005","別府溫泉巡禮、湯布院、博多運河城。",listOf("別府溫泉","湯布院","博多拉麵"),listOf("日本","九州","溫泉","美食")),
            T("KR-SEL-001","首爾購物美食四日","明洞弘大一次滿足","韓國","首爾","首都圈","2026-06-15","2026-06-18",4,3,25900,29900,40,30,"006","明洞購物、弘大夜市、景福宮韓服體驗。",listOf("明洞購物","弘大夜市","韓服體驗"),listOf("韓國","首爾","購物","美食")),
            T("KR-JEJ-001","濟州島自然五日","火山島生態之旅","韓國","濟州","濟州島","2026-07-20","2026-07-24",5,4,29900,35000,30,22,"007","漢拿山、城山日出峰、牛島騎行。",listOf("漢拿山","城山日出峰","牛島"),listOf("韓國","濟州","自然","火山")),
            T("KR-BSN-001","釜山海雲台三日","海景溫泉輕旅行","韓國","釜山","慶尚南道","2026-08-10","2026-08-12",3,2,22900,26000,35,28,"008","海雲台海灘、甘川文化村、札嘎其市場。",listOf("海雲台","甘川文化村","札嘎其市場"),listOf("韓國","釜山","海景","溫泉")),
            T("TH-BKK-001","曼谷芭達雅五日","都市與海灘雙享","泰國","曼谷","中部","2026-07-01","2026-07-05",5,4,26900,32000,40,35,"009","大皇宮、水上市場、芭達雅海灘。",listOf("大皇宮","水上市場","芭達雅"),listOf("泰國","曼谷","海灘","寺廟")),
            T("TH-CMI-001","清邁悠活四日","古城文青慢旅行","泰國","清邁","北部","2026-08-15","2026-08-18",4,3,23900,28000,30,24,"010","古城巡禮、大象保護區、週日夜市。",listOf("古城巡禮","大象保護區","週日夜市"),listOf("泰國","清邁","文青","慢旅行")),
            T("VN-HAN-001","河內下龍灣五日","世界遺產海上桂林","越南","河內","北部","2026-09-01","2026-09-05",5,4,24900,29000,35,30,"011","下龍灣遊船、河內老城區、還劍湖。",listOf("下龍灣遊船","河內老城區","還劍湖"),listOf("越南","河內","下龍灣","世界遺產")),
            T("VN-SGN-001","胡志明市古芝四日","法式殖民風情","越南","胡志明市","南部","2026-10-01","2026-10-04",4,3,21900,25000,30,25,"012","古芝地道、紅教堂、濱城市場。",listOf("古芝地道","紅教堂","濱城市場"),listOf("越南","胡志明市","歷史","法式")),
            T("SG-SIN-001","新加坡環球影城四日","親子樂園之旅","新加坡","新加坡","新加坡","2026-07-15","2026-07-18",4,3,35900,42000,30,18,"013","環球影城、濱海灣花園、魚尾獅公園。",listOf("環球影城","濱海灣花園","魚尾獅"),listOf("新加坡","親子","樂園","都市")),
            T("MY-KUL-001","吉隆坡蘭卡威五日","都市與海島組合","馬來西亞","吉隆坡","雪蘭莪","2026-08-20","2026-08-24",5,4,27900,33000,35,28,"014","雙子塔、蘭卡威天空之橋、黑沙灘。",listOf("雙子塔","天空之橋","蘭卡威"),listOf("馬來西亞","吉隆坡","蘭卡威","海島")),
            T("PH-CEB-001","宿霧薄荷島五日","與鯨鯊共游","菲律賓","宿霧","中維薩亞斯","2026-09-10","2026-09-14",5,4,28900,34000,25,15,"015","歐斯陸鯨鯊、巧克力山、眼鏡猴。",listOf("鯨鯊共游","巧克力山","眼鏡猴"),listOf("菲律賓","宿霧","潛水","海島")),
            T("ID-BAL-001","峇里島烏布六日","藝術與海灘度假","印尼","峇里島","峇里省","2026-10-05","2026-10-10",6,5,33900,39000,30,20,"016","烏布梯田、海神廟、庫塔海灘。",listOf("烏布梯田","海神廟","庫塔海灘"),listOf("印尼","峇里島","度假","藝術")),
            T("AU-SYD-001","雪梨藍山七日","經典澳洲東岸","澳洲","雪梨","新南威爾斯","2026-11-01","2026-11-07",7,6,69900,79000,25,10,"017","雪梨歌劇院、藍山國家公園、邦代海灘。",listOf("雪梨歌劇院","藍山","邦代海灘"),listOf("澳洲","雪梨","自然","經典")),
            T("AU-MEL-001","墨爾本大洋路六日","壯麗海岸線公路旅行","澳洲","墨爾本","維多利亞","2026-11-15","2026-11-20",6,5,65900,75000,25,15,"018","大洋路十二使徒岩、菲利普島企鵝。",listOf("十二使徒岩","大洋路","企鵝島"),listOf("澳洲","墨爾本","公路旅行","海岸")),
            T("NZ-AKL-001","紐西蘭南北島十日","魔戒奇幻之旅","紐西蘭","奧克蘭","北島","2026-12-01","2026-12-10",10,9,89900,99000,20,8,"019","哈比屯、米佛峽灣、皇后鎮。",listOf("哈比屯","米佛峽灣","皇后鎮"),listOf("紐西蘭","魔戒","自然","探險")),
            T("FR-PAR-001","巴黎浪漫八日","藝術與美食之都","法國","巴黎","法蘭西島","2026-09-15","2026-09-22",8,7,79900,89000,25,12,"020","艾菲爾鐵塔、羅浮宮、凡爾賽宮。",listOf("艾菲爾鐵塔","羅浮宮","凡爾賽宮"),listOf("法國","巴黎","浪漫","藝術")),
            T("IT-ROM-001","義大利經典十日","羅馬佛羅倫斯威尼斯","義大利","羅馬","拉齊奧","2026-10-01","2026-10-10",10,9,85900,95000,25,10,"021","羅馬競技場、佛羅倫斯大教堂、威尼斯貢多拉。",listOf("羅馬競技場","佛羅倫斯","威尼斯"),listOf("義大利","羅馬","經典","藝術")),
            T("ES-BCN-001","西班牙巴塞隆納七日","高第建築巡禮","西班牙","巴塞隆納","加泰隆尼亞","2026-10-15","2026-10-21",7,6,72900,82000,25,18,"022","聖家堂、奎爾公園、蘭布拉大道。",listOf("聖家堂","奎爾公園","蘭布拉大道"),listOf("西班牙","巴塞隆納","高第","建築")),
            T("GB-LON-001","倫敦深度七日","皇室與文化之旅","英國","倫敦","大倫敦","2026-09-20","2026-09-26",7,6,75900,85000,25,14,"023","大笨鐘、白金漢宮、大英博物館。",listOf("大笨鐘","白金漢宮","大英博物館"),listOf("英國","倫敦","皇室","文化")),
            T("DE-MUC-001","德國浪漫之路八日","城堡與啤酒節","德國","慕尼黑","巴伐利亞","2026-09-25","2026-10-02",8,7,73900,83000,25,16,"024","新天鵝堡、慕尼黑啤酒節、羅騰堡。",listOf("新天鵝堡","啤酒節","羅騰堡"),listOf("德國","慕尼黑","城堡","浪漫之路")),
            T("CH-ZRH-001","瑞士湖光山色八日","少女峰與湖區","瑞士","蘇黎世","蘇黎世州","2026-08-01","2026-08-08",8,7,92900,105000,20,6,"025","少女峰、琉森湖、策馬特馬特洪峰。",listOf("少女峰","琉森湖","馬特洪峰"),listOf("瑞士","阿爾卑斯","湖景","雪山")),
            T("AT-VIE-001","維也納布達佩斯七日","多瑙河雙城記","奧地利","維也納","維也納","2026-10-10","2026-10-16",7,6,68900,78000,25,18,"026","美泉宮、布達城堡、多瑙河遊船。",listOf("美泉宮","布達城堡","多瑙河"),listOf("奧地利","匈牙利","雙城","古典")),
            T("CZ-PRG-001","布拉格童話五日","中歐波西米亞","捷克","布拉格","波西米亞","2026-11-05","2026-11-09",5,4,52900,62000,30,22,"027","布拉格城堡、查理大橋、舊城廣場。",listOf("布拉格城堡","查理大橋","舊城廣場"),listOf("捷克","布拉格","童話","中歐")),
            T("GR-ATH-001","希臘聖托里尼八日","愛琴海藍白天堂","希臘","雅典","阿提卡","2026-09-01","2026-09-08",8,7,78900,88000,25,10,"028","衛城、聖托里尼藍頂教堂、米克諾斯。",listOf("衛城","聖托里尼","米克諾斯"),listOf("希臘","愛琴海","藍白","蜜月")),
            T("TR-IST-001","土耳其卡帕多奇亞十日","熱氣球與奇岩","土耳其","伊斯坦堡","馬爾馬拉","2026-10-20","2026-10-29",10,9,62900,72000,30,20,"029","熱氣球、藍色清真寺、棉堡。",listOf("熱氣球","藍色清真寺","棉堡"),listOf("土耳其","卡帕多奇亞","熱氣球","歷史")),
            T("HR-DBV-001","克羅埃西亞亞得里亞七日","權力遊戲取景地","克羅埃西亞","杜布羅夫尼克","達爾馬提亞","2026-09-10","2026-09-16",7,6,69900,79000,25,15,"030","杜布羅夫尼克古城、十六湖國家公園。",listOf("古城牆","十六湖","權力遊戲"),listOf("克羅埃西亞","亞得里亞海","古城","自然")),
            T("IS-REK-001","冰島極光環島十日","冰火之島奇觀","冰島","雷克雅維克","首都區","2026-12-15","2026-12-24",10,9,119900,135000,20,5,"031","極光、藍湖溫泉、黃金圈、冰河湖。",listOf("極光","藍湖溫泉","黃金圈","冰河湖"),listOf("冰島","極光","溫泉","環島")),
            T("PT-LIS-001","葡萄牙里斯本六日","大航海時代風情","葡萄牙","里斯本","里斯本區","2026-10-05","2026-10-10",6,5,58900,68000,30,22,"032","貝倫塔、辛特拉宮、電車28號。",listOf("貝倫塔","辛特拉","電車28號"),listOf("葡萄牙","里斯本","大航海","歐洲")),
            T("US-NYC-001","紐約都會六日","大蘋果經典","美國","紐約","紐約州","2026-11-20","2026-11-25",6,5,72900,82000,30,18,"033","自由女神、時代廣場、中央公園。",listOf("自由女神","時代廣場","中央公園"),listOf("美國","紐約","都市","經典")),
            T("US-LAX-001","洛杉磯好萊塢五日","星光大道之旅","美國","洛杉磯","加州","2026-12-01","2026-12-05",5,4,65900,75000,30,22,"034","好萊塢星光大道、環球影城、聖莫尼卡。",listOf("好萊塢","環球影城","聖莫尼卡"),listOf("美國","洛杉磯","好萊塢","電影")),
            T("US-SFO-001","舊金山矽谷五日","科技與金門大橋","美國","舊金山","加州","2026-11-10","2026-11-14",5,4,62900,72000,25,15,"035","金門大橋、漁人碼頭、矽谷科技園區。",listOf("金門大橋","漁人碼頭","矽谷"),listOf("美國","舊金山","科技","海景")),
            T("US-HNL-001","夏威夷陽光七日","太平洋度假天堂","美國","檀香山","夏威夷","2026-07-01","2026-07-07",7,6,78900,88000,25,10,"036","威基基海灘、珍珠港、恐龍灣浮潛。",listOf("威基基海灘","珍珠港","恐龍灣"),listOf("美國","夏威夷","海灘","度假")),
            T("CA-YVR-001","加拿大洛磯山脈八日","班夫國家公園","加拿大","溫哥華","英屬哥倫比亞","2026-08-10","2026-08-17",8,7,82900,92000,25,12,"037","班夫國家公園、露易斯湖、哥倫比亞冰原。",listOf("班夫","露易斯湖","冰原"),listOf("加拿大","洛磯山脈","自然","國家公園")),
            T("MX-CUN-001","墨西哥坎昆六日","加勒比海全包度假","墨西哥","坎昆","金塔納羅奧","2026-12-10","2026-12-15",6,5,55900,65000,30,20,"038","奇琴伊察、加勒比海浮潛、全包式度假村。",listOf("奇琴伊察","加勒比海","全包度假"),listOf("墨西哥","坎昆","海灘","古文明")),
            T("PE-LIM-001","秘魯馬丘比丘十日","印加古文明探險","秘魯","利馬","利馬省","2026-10-15","2026-10-24",10,9,89900,99000,20,8,"039","馬丘比丘、庫斯科、的的喀喀湖。",listOf("馬丘比丘","庫斯科","的的喀喀湖"),listOf("秘魯","馬丘比丘","古文明","探險")),
            T("EG-CAI-001","埃及金字塔八日","法老王的寶藏","埃及","開羅","開羅省","2026-11-01","2026-11-08",8,7,59900,69000,30,22,"040","吉薩金字塔、盧克索神殿、尼羅河遊船。",listOf("金字塔","盧克索","尼羅河"),listOf("埃及","金字塔","古文明","沙漠")),
            T("MA-RAK-001","摩洛哥撒哈拉八日","千年古城到沙漠","摩洛哥","馬拉喀什","馬拉喀什","2026-11-10","2026-11-17",8,7,62900,72000,25,15,"041","撒哈拉沙漠露營、菲斯古城、藍色小鎮。",listOf("撒哈拉沙漠","菲斯古城","舍夫沙萬"),listOf("摩洛哥","撒哈拉","沙漠","古城")),
            T("ZA-CPT-001","南非開普敦七日","彩虹國度探索","南非","開普敦","西開普省","2026-12-01","2026-12-07",7,6,72900,82000,25,12,"042","桌山、好望角、酒莊之旅。",listOf("桌山","好望角","酒莊"),listOf("南非","開普敦","自然","探索")),
            T("TZ-DAR-001","坦尚尼亞Safari七日","東非動物大遷徙","坦尚尼亞","阿魯沙","阿魯沙區","2026-08-01","2026-08-07",7,6,99900,115000,20,6,"043","賽倫蓋提國家公園、乞力馬扎羅。",listOf("賽倫蓋提","乞力馬扎羅","動物大遷徙"),listOf("坦尚尼亞","Safari","動物","草原")),
            T("JP-KYO-001","京都和服茶道四日","古都文化深度體驗","日本","京都","關西","2026-10-20","2026-10-23",4,3,35900,42000,30,20,"044","金閣寺、伏見稻荷、和服體驗、抹茶道。",listOf("金閣寺","伏見稻荷","和服體驗"),listOf("日本","京都","文化","和服")),
            T("JP-NGO-001","名古屋合掌村五日","世界遺產白川鄉","日本","名古屋","中部","2026-12-20","2026-12-24",5,4,41900,48000,28,16,"045","白川鄉合掌村、高山古街、飛驒牛。",listOf("合掌村","高山古街","飛驒牛"),listOf("日本","名古屋","世界遺產","冬季")),
            T("KR-GJU-001","慶州歷史文化三日","韓國古都","韓國","慶州","慶尚北道","2026-09-15","2026-09-17",3,2,21900,25000,30,25,"046","佛國寺、石窟庵、大陵苑。",listOf("佛國寺","石窟庵","大陵苑"),listOf("韓國","慶州","歷史","古都")),
            T("TH-PHU-001","普吉島度假五日","安達曼海灘天堂","泰國","普吉","南部","2026-11-01","2026-11-05",5,4,29900,35000,35,28,"047","攀牙灣、皮皮島、芭東海灘。",listOf("攀牙灣","皮皮島","芭東海灘"),listOf("泰國","普吉","海灘","度假")),
            T("IT-VCE-001","威尼斯佛羅倫斯六日","文藝復興之旅","義大利","威尼斯","威尼托","2026-09-20","2026-09-25",6,5,72900,82000,25,12,"048","聖馬可廣場、烏菲茲美術館、比薩斜塔。",listOf("聖馬可廣場","烏菲茲","比薩斜塔"),listOf("義大利","威尼斯","文藝復興","藝術")),
            T("NO-OSL-001","挪威峽灣八日","壯觀峽灣之旅","挪威","奧斯陸","東蘭","2026-07-15","2026-07-22",8,7,95900,108000,20,8,"049","松恩峽灣、布道台、卑爾根彩色小屋。",listOf("松恩峽灣","布道台","卑爾根"),listOf("挪威","峽灣","自然","壯觀")),
            T("FI-HEL-001","芬蘭極光聖誕七日","聖誕老人村與極光","芬蘭","赫爾辛基","新地區","2026-12-20","2026-12-26",7,6,88900,99000,20,10,"050","聖誕老人村、極光觀測、馴鹿雪橇。",listOf("聖誕老人村","極光","馴鹿雪橇"),listOf("芬蘭","極光","聖誕","冬季"))
        )

        return tourRepo.saveAll(data.map { t ->
            TourEntity(
                tourCode = t.code, title = t.title, subtitle = t.subtitle,
                country = t.country, city = t.city, region = t.region,
                departureDate = LocalDate.parse(t.depDate), returnDate = LocalDate.parse(t.retDate),
                days = t.days, nights = t.nights,
                price = BigDecimal(t.price), originalPrice = BigDecimal(t.origPrice),
                seatsTotal = t.total, seatsAvailable = t.avail,
                status = TourStatus.AVAILABLE,
                coverImageUrl = "https://picsum.photos/seed/travel-landscape-${t.img}/1200/800",
                description = t.desc, highlights = t.highlights, tags = t.tags
            )
        })
    }

    private fun seedTourImages(tours: List<TourEntity>) {
        val extras = listOf("013","014","044","015","016","017","018","019","020","021")
        tours.take(5).forEachIndexed { i, tour ->
            tourImageRepo.save(TourImageEntity(tour = tour, imageUrl = tour.coverImageUrl, altText = "${tour.title}主圖", sort = 1, isCover = true))
            tourImageRepo.save(TourImageEntity(tour = tour, imageUrl = "https://picsum.photos/seed/travel-landscape-${extras[i * 2]}/1200/800", altText = "${tour.city}景色", sort = 2, isCover = false))
            tourImageRepo.save(TourImageEntity(tour = tour, imageUrl = "https://picsum.photos/seed/travel-landscape-${extras[i * 2 + 1]}/1200/800", altText = "${tour.title}景點", sort = 3, isCover = false))
        }
    }

    private fun seedSections(): List<HomeSectionEntity> {
        return sectionRepo.saveAll(listOf(
            HomeSectionEntity(sectionKey = "main_banner", sectionType = HomeSectionType.BANNER, title = "首頁輪播", displayLimit = 5, sort = 1),
            HomeSectionEntity(sectionKey = "popular_tours", sectionType = HomeSectionType.TOUR_RECOMMEND, title = "熱門行程推薦", subtitle = "精選高人氣旅遊商品", displayLimit = 10, sort = 2),
            HomeSectionEntity(sectionKey = "japan_campaign", sectionType = HomeSectionType.CAMPAIGN, title = "日本旅遊專區", subtitle = "東京、大阪、北海道人氣推薦", displayLimit = 6, sort = 3),
            HomeSectionEntity(sectionKey = "europe_early", sectionType = HomeSectionType.CAMPAIGN, title = "歐洲早鳥專區", subtitle = "法國、義大利、瑞士搶先預訂", displayLimit = 6, sort = 4),
            HomeSectionEntity(sectionKey = "flash_sale", sectionType = HomeSectionType.FLASH_SALE, title = "限時促銷", subtitle = "倒數優惠中", displayLimit = 4, sort = 5)
        ))
    }

    private fun seedSectionItems(sections: List<HomeSectionEntity>, tours: List<TourEntity>) {
        val on = OffsetDateTime.parse("2026-01-01T00:00:00+08:00")
        val off = OffsetDateTime.parse("2031-12-31T23:59:59+08:00")
        val s = sections.associateBy { it.sectionKey }
        val t = tours.associateBy { it.tourCode }

        val items = listOf(
            // Banner
            HomeSectionItemEntity(section = s["main_banner"]!!, itemKey = "banner-japan-spring", title = "日本春季賞櫻早鳥", subtitle = "東京、大阪、京都精選行程", label = "早鳥優惠", description = "精選日本賞櫻路線，機位有限，立即搶購！", imageUrl = "https://picsum.photos/seed/travel-landscape-001/1200/800", targetType = HomeItemTargetType.TOUR_LIST, targetQuery = mapOf("country" to "日本", "keyword" to "賞櫻"), sort = 1, highRecommend = true, isNew = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["main_banner"]!!, itemKey = "banner-europe", title = "冬季歐洲搶先看", subtitle = "義大利、法國、瑞士夢幻行程", label = "限時推薦", description = "歐洲冬季行程早鳥預購中，最高省萬元！", imageUrl = "https://picsum.photos/seed/travel-landscape-020/1200/800", targetType = HomeItemTargetType.TOUR_LIST, targetQuery = mapOf("country" to "法國"), sort = 2, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["main_banner"]!!, itemKey = "banner-iceland", title = "冰島極光環島", subtitle = "冰火之島奇觀等你來", label = "新上架", description = "極光、藍湖溫泉、冰河湖一次體驗！", imageUrl = "https://picsum.photos/seed/travel-landscape-031/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["IS-REK-001"], price = BigDecimal(119900), discountPrice = BigDecimal(109900), sort = 3, highRecommend = true, isNew = true, onlineAt = on, offlineAt = off),
            // Popular — 從 tour 帶入 price
            HomeSectionItemEntity(section = s["popular_tours"]!!, itemKey = "popular-tokyo", title = "東京迪士尼親子五日", subtitle = "親子首選，暢遊東京市區與迪士尼", description = "適合親子旅遊，迪士尼樂園與自由活動。", imageUrl = "https://picsum.photos/seed/travel-landscape-001/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["JP-TYO-001"], price = BigDecimal(39900), discountPrice = BigDecimal(35900), sort = 1, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["popular_tours"]!!, itemKey = "popular-paris", title = "巴黎浪漫八日", subtitle = "藝術與美食之都", description = "艾菲爾鐵塔、羅浮宮、凡爾賽宮。", imageUrl = "https://picsum.photos/seed/travel-landscape-020/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["FR-PAR-001"], price = BigDecimal(79900), discountPrice = BigDecimal(71900), sort = 2, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["popular_tours"]!!, itemKey = "popular-swiss", title = "瑞士湖光山色八日", subtitle = "少女峰與湖區", description = "少女峰、琉森湖、策馬特馬特洪峰。", imageUrl = "https://picsum.photos/seed/travel-landscape-025/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["CH-ZRH-001"], price = BigDecimal(92900), discountPrice = BigDecimal(84900), sort = 3, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["popular_tours"]!!, itemKey = "popular-bali", title = "峇里島烏布六日", subtitle = "藝術與海灘度假", description = "烏布梯田、海神廟、庫塔海灘。", imageUrl = "https://picsum.photos/seed/travel-landscape-016/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["ID-BAL-001"], price = BigDecimal(33900), discountPrice = BigDecimal(29900), sort = 4, isNew = true, onlineAt = on, offlineAt = off),
            // Japan
            HomeSectionItemEntity(section = s["japan_campaign"]!!, itemKey = "japan-tokyo", title = "東京迪士尼親子五日", subtitle = "暢遊東京市區與迪士尼", label = "親子首選", description = "迪士尼樂園、東京鐵塔、淺草寺。", imageUrl = "https://picsum.photos/seed/travel-landscape-001/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["JP-TYO-001"], price = BigDecimal(39900), discountPrice = BigDecimal(35900), sort = 1, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["japan_campaign"]!!, itemKey = "japan-osaka", title = "大阪京都賞楓六日", subtitle = "關西經典路線", label = "秋季限定", description = "大阪、京都、奈良經典景點一次走遍。", imageUrl = "https://picsum.photos/seed/travel-landscape-002/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["JP-OSA-001"], price = BigDecimal(45900), discountPrice = BigDecimal(41900), sort = 2, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["japan_campaign"]!!, itemKey = "japan-hokkaido", title = "北海道薰衣草五日", subtitle = "夏季限定薰衣草花海", label = "夏季限定", description = "富良野花田、美瑛丘陵、小樽運河。", imageUrl = "https://picsum.photos/seed/travel-landscape-003/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["JP-HKD-001"], price = BigDecimal(42900), discountPrice = BigDecimal(38900), sort = 3, isNew = true, onlineAt = on, offlineAt = off),
            // Europe
            HomeSectionItemEntity(section = s["europe_early"]!!, itemKey = "europe-paris", title = "巴黎浪漫八日", subtitle = "藝術與美食之都", label = "早鳥9折", description = "艾菲爾鐵塔、羅浮宮、凡爾賽宮全覽。", imageUrl = "https://picsum.photos/seed/travel-landscape-020/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["FR-PAR-001"], price = BigDecimal(79900), discountPrice = BigDecimal(71900), sort = 1, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["europe_early"]!!, itemKey = "europe-italy", title = "義大利經典十日", subtitle = "羅馬佛羅倫斯威尼斯", label = "經典必去", description = "羅馬競技場、佛羅倫斯大教堂、威尼斯貢多拉。", imageUrl = "https://picsum.photos/seed/travel-landscape-021/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["IT-ROM-001"], price = BigDecimal(85900), discountPrice = BigDecimal(76900), sort = 2, highRecommend = true, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["europe_early"]!!, itemKey = "europe-swiss", title = "瑞士湖光山色八日", subtitle = "少女峰與湖區", label = "限量6位", description = "阿爾卑斯山絕景，名額有限！", imageUrl = "https://picsum.photos/seed/travel-landscape-025/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["CH-ZRH-001"], price = BigDecimal(92900), discountPrice = BigDecimal(84900), sort = 3, highRecommend = true, onlineAt = on, offlineAt = off),
            // Flash sale
            HomeSectionItemEntity(section = s["flash_sale"]!!, itemKey = "flash-okinawa", title = "沖繩海島四日", subtitle = "碧海藍天度假首選", label = "限時75折", description = "美麗海水族館、萬座毛、國際通！", imageUrl = "https://picsum.photos/seed/travel-landscape-004/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["JP-OKI-001"], price = BigDecimal(38000), discountPrice = BigDecimal(28500), sort = 1, onlineAt = on, offlineAt = off),
            HomeSectionItemEntity(section = s["flash_sale"]!!, itemKey = "flash-bangkok", title = "曼谷芭達雅五日", subtitle = "都市與海灘雙享受", label = "限時8折", description = "大皇宮、水上市場、芭達雅海灘！", imageUrl = "https://picsum.photos/seed/travel-landscape-009/1200/800", targetType = HomeItemTargetType.TOUR_DETAIL, targetTour = t["TH-BKK-001"], price = BigDecimal(32000), discountPrice = BigDecimal(25600), sort = 2, onlineAt = on, offlineAt = off)
        )
        sectionItemRepo.saveAll(items)
    }
}


