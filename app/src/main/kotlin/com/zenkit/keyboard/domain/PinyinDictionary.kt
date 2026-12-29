package com.zenkit.keyboard.domain

class PinyinDictionary(
    val syllables: Map<String, String>,
    val words: Map<String, List<String>>,
) {
    companion object {
        fun default(): PinyinDictionary = PinyinDictionary(
            syllables = parseSyllables(SYLLABLE_DATA),
            words = parseWords(WORD_DATA),
        )

        private fun parseSyllables(raw: String): Map<String, String> {
            val result = LinkedHashMap<String, String>()
            for (entry in raw.split('|')) {
                val trimmed = entry.trim()
                if (trimmed.isEmpty()) continue
                val colon = trimmed.indexOf(':')
                if (colon <= 0) continue
                val key = trimmed.substring(0, colon).trim()
                val value = trimmed.substring(colon + 1).replace(" ", "")
                if (key.isNotEmpty() && value.isNotEmpty()) result[key] = value
            }
            return result
        }

        private fun parseWords(raw: String): Map<String, List<String>> {
            val result = LinkedHashMap<String, List<String>>()
            for (entry in raw.split('|')) {
                val trimmed = entry.trim()
                if (trimmed.isEmpty()) continue
                val colon = trimmed.indexOf(':')
                if (colon <= 0) continue
                val key = trimmed.substring(0, colon).trim()
                val value = trimmed.substring(colon + 1).trim().split(' ').filter { it.isNotEmpty() }
                if (key.isNotEmpty() && value.isNotEmpty()) result[key] = value
            }
            return result
        }
    }
}

private val SYLLABLE_DATA = """
a:啊阿吖|ai:爱矮哎埃挨唉癌|an:安按暗案岸|ang:昂|ao:奥熬傲
ba:吧把八爸巴拔霸|bai:白百摆拜败|ban:半办班般搬版板伴扮|bang:帮棒榜膀绑磅|bao:报包保宝抱暴爆薄饱|bei:被北背倍杯悲备贝辈|ben:本奔笨|beng:崩蹦泵|bi:比必秘笔闭币毕逼鼻避壁弊臂|bian:变边便编遍辩辨鞭|biao:表标彪|bie:别憋|bin:宾滨|bing:并病冰兵饼丙柄|bo:波薄博播伯脖拨剥|bu:不部步布补捕卜怖簿
ca:擦|cai:才菜采彩猜财裁踩|can:参餐残惨灿|cang:藏仓苍|cao:草操曹槽糙|ce:册侧策测|ceng:层曾蹭|cha:查差茶插察叉|chai:拆差柴|chan:产单缠颤铲馋|chang:长场常唱厂尝肠偿畅倡|chao:超朝炒潮抄吵巢|che:车彻撤扯|chen:陈晨沉臣尘衬称趁|cheng:成城程称承乘诚盛撑呈惩澄|chi:吃持迟池尺齿翅赤耻斥|chong:冲重充虫崇宠|chou:抽愁丑臭仇筹酬稠绸|chu:出处初除楚础触储厨畜矗|chuan:传穿船串川喘|chuang:创窗床闯双|chui:吹垂锤炊|chun:春纯唇蠢醇|chuo:戳绰|ci:次此差词刺磁辞慈瓷|cong:从聪葱丛匆|cou:凑|cu:粗促醋簇|cuan:窜攒|cui:催脆翠摧|cun:存村寸|cuo:错措搓挫撮
da:大打达答搭|dai:带代待戴呆袋贷逮|dan:但单担蛋淡弹胆旦诞氮|dang:当党档挡荡|dao:到道倒导刀岛盗稻悼蹈|de:的得德地|dei:得|deng:等灯登瞪凳|di:地第的低底滴敌抵递帝弟堤|dian:点电店典垫殿惦颠碘|diao:掉调钓吊雕|die:爹跌叠蝶谍|ding:定订顶丁盯钉鼎|diu:丢|dong:动东懂冬洞董冻栋|dou:都斗豆抖逗陡|du:读度都独毒堵赌肚渡镀杜|duan:段短断端锻|dui:对队堆兑|dun:顿吨蹲盾钝炖|duo:多朵躲夺堕舵剁哆
e:饿额恶鹅俄蛾哦遏|en:恩|er:二而儿耳尔饵
fa:发法罚乏伐阀筏|fan:反饭烦翻范犯凡返番贩繁|fang:方放房防访仿妨纺|fei:非飞费肥废肺沸匪啡|fen:分份粉芬愤奋粪氛焚|feng:风封峰丰疯缝奉凤逢讽|fo:佛|fou:否|fu:服福副富父复付负夫妇附扶浮符幅腐辅赴腹覆肤
ga:嘎|gai:该改盖概溉丐|gan:干感敢赶甘肝杆竿赣|gang:刚钢港岗缸纲杠|gao:高告搞稿糕膏镐|ge:个各哥歌格割阁隔革葛鸽|gei:给|gen:根跟|geng:更耕梗羹|gong:工公共供功攻宫恭巩拱贡|gou:够狗购沟构钩勾苟垢|gu:古故顾估姑孤谷股鼓固骨雇辜|gua:挂刮瓜寡卦褂|guai:怪拐乖|guan:关管观官冠馆惯灌罐贯|guang:光广逛|gui:贵鬼归规轨柜桂跪龟硅|gun:滚棍|guo:过国果锅郭裹
ha:哈蛤|hai:还海孩害嗨骇|han:汉喊含寒汗旱韩焊憾撼罕涵函|hang:行航巷|hao:好号毫豪耗浩郝嚎壕|he:和喝合河何核盒贺荷赫鹤禾呵|hei:黑嘿|hen:很恨狠痕|heng:横哼恒衡|hong:红洪宏哄轰虹鸿|hou:后候厚猴喉吼侯|hu:护户呼湖胡虎互壶忽糊狐弧沪葫|hua:话花化画华划滑哗猾|huai:坏怀淮槐|huan:还换环欢缓唤患幻焕涣桓|huang:黄荒慌皇煌谎晃凰惶|hui:会回灰挥辉毁悔慧汇惠绘贿讳徽恢|hun:混婚昏魂浑|huo:或活火货获伙祸惑霍豁
ji:几机给及急级集记计基积极技既际季纪继击鸡激吉籍疾挤剂济寄寂祭迹忌肌饥讥系姬|jia:家加假价架甲佳嘉夹嫁稼驾|jian:见间件建简减检健剑兼肩坚监尖键渐践荐鉴舰箭捡煎贱溅|jiang:将讲江降奖强酱匠疆姜蒋浆僵桨|jiao:叫教校交角脚较焦骄胶浇娇觉搅缴狡郊礁饺|jie:接节结解姐街借介界戒届皆阶截捷杰洁竭揭|jin:进近金今紧尽仅劲禁津筋锦谨浸晋襟|jing:经京精景静竟境敬镜惊警井竞净径晶睛鲸荆|jiong:窘炯|jiu:就九久酒旧救究纠揪舅灸韭鸠疚|ju:局举句具居聚巨拒惧剧据距锯橘菊桔鞠拘矩沮|juan:卷捐倦娟绢圈眷|jue:觉角决绝掘爵嚼倔诀|jun:军均君俊菌钧骏峻
ka:卡咖喀|kai:开凯慨楷|kan:看砍刊堪勘坎|kang:康抗扛慷糠|kao:靠考烤拷铐|ke:可科课客刻克颗壳渴咳柯棵|ken:肯啃垦恳|keng:坑吭|kong:空孔恐控|kou:口扣抠寇叩|ku:哭苦库裤酷枯窟|kua:跨夸垮挎|kuai:快块筷会脍|kuan:宽款|kuang:矿况狂框旷筐|kui:亏愧溃馈窥葵|kun:困昆捆坤|kuo:扩括阔
la:拉啦辣蜡腊垃喇|lai:来赖莱|lan:蓝兰拦栏懒烂篮览缆滥|lang:浪狼朗郎廊榔|lao:老劳落牢捞姥唠涝|le:了乐勒|lei:类累雷泪蕾垒肋|leng:冷愣|li:里理力利立例离礼历李丽厉励粒厘梨黎璃狸|lia:俩|lian:连脸联练恋炼链廉莲怜帘|liang:两量亮良凉粮梁辆谅|liao:聊料疗辽缭撩寥|lie:列烈裂猎劣|lin:林临邻淋磷鳞琳|ling:领令灵零另岭铃龄凌陵玲伶|liu:六流留刘柳溜硫浏榴|long:龙弄隆笼聋拢垄珑|lou:楼漏露搂陋|lu:路录露陆鹿炉卢芦鲁卤虏赂泸|lv:绿率律旅虑滤氯屡履驴|luan:乱卵峦|lue:略掠|lun:论轮伦沦仑|luo:落罗络洛萝螺锣裸骆
ma:吗妈马麻码骂嘛玛蚂|mai:买卖迈麦埋脉|man:满慢漫蛮瞒馒蔓|mang:忙盲茫芒莽|mao:毛猫冒帽贸貌矛茅|me:么|mei:没每美妹梅媒煤霉枚眉魅媚|men:们门闷焖|meng:梦猛蒙盟萌锰孟|mi:密米迷秘蜜弥谜觅眯靡|mian:面免棉眠绵勉缅冕|miao:秒妙苗描庙瞄渺|mie:灭蔑咩|min:民敏闽悯抿|ming:名明命鸣铭冥茗|miu:谬|mo:摸模魔磨末莫墨默膜陌漠寞沫抹摩|mou:某谋|mu:目母模木幕慕牧穆墓拇姆
na:那拿哪纳呐钠娜|nai:奶耐奈乃|nan:难南男楠|nang:囊|nao:脑闹恼挠|ne:呢|nei:内哪馁|nen:嫩|neng:能|ni:你呢尼泥拟逆妮腻匿霓倪|nian:年念粘碾撵|niang:娘酿|niao:鸟尿溺|nie:捏聂孽啮|nin:您|ning:宁凝拧柠狞|niu:牛扭纽钮|nong:农弄浓脓|nu:怒奴努|nv:女|nuan:暖|nue:虐疟|nuo:诺挪懦糯
o:哦|ou:欧偶呕殴鸥藕
pa:怕爬帕趴啪耙|pai:拍排派牌徘|pan:判盘盼攀叛潘畔|pang:旁胖庞磅|pao:跑泡抛炮袍咆|pei:配培陪赔佩呸胚|pen:喷盆|peng:碰朋棚蓬膨捧烹鹏彭澎|pi:批皮匹辟披劈疲脾屁僻譬|pian:片篇偏骗便翩|piao:票飘漂瓢|pie:撇瞥|pin:品贫拼频聘|ping:平评瓶凭屏萍坪乒|po:破迫婆坡泼颇魄泊|pu:普铺扑朴谱葡浦瀑曝脯
qi:起其期气七器齐奇企旗骑欺棋漆弃泣契乞岂汽|qia:恰掐卡洽|qian:前钱千签浅欠牵铅谦迁遣歉嵌潜|qiang:强墙抢枪腔呛羌蔷|qiao:桥巧敲悄瞧翘侨峭俏撬|qie:且切怯窃茄砌惬|qin:亲勤琴秦侵芹寝禽擒|qing:请情清轻青庆晴倾氢卿擎顷|qiong:穷琼|qiu:求球秋丘囚酋|qu:去取区曲趣驱屈躯娶渠趋|quan:全权圈劝泉拳犬券痊|que:却确缺雀瘸鹊|qun:群裙
ran:然染燃冉|rang:让嚷壤攘|rao:绕扰饶|re:热惹|ren:人认任忍仁刃韧妊|reng:仍扔|ri:日|rong:容荣融溶绒蓉熔冗戎|rou:肉柔揉|ru:如入乳辱儒蠕汝|ruan:软阮|rui:锐瑞蕊|run:润闰|ruo:若弱
sa:撒洒萨飒|sai:赛塞腮|san:三散伞叁|sang:桑丧嗓|sao:扫嫂骚搔|se:色涩瑟塞|sen:森|seng:僧|sha:杀沙啥傻纱刹砂|shai:晒色筛|shan:山闪善扇衫删珊煽陕擅膳|shang:上伤商尚赏响裳|shao:少烧稍哨绍梢勺邵|she:社设舍射蛇涉摄奢赦|shen:什深参身神甚审伸沈肾渗申慎婶绅|sheng:生省声胜升剩圣盛绳牲|shi:是时事十使世市师识实始食试式适视室势释似饰氏诗湿拾狮尸逝誓匙矢柿|shou:手受熟收首售瘦授守寿兽|shu:书数树属术输熟舒叔鼠暑署束述蔬梳枢殊抒薯曙庶|shua:刷耍|shuai:摔率甩帅衰|shuan:拴栓涮|shuang:双爽霜|shui:水谁睡税说|shun:顺瞬吮舜|shuo:说硕朔烁
si:四思死司丝私似寺撕斯嘶伺饲|song:送松宋诵颂耸讼怂|sou:搜艘嗽擞|su:素速诉苏塑俗宿肃酥粟溯|suan:算酸蒜|sui:虽随岁碎遂穗隧髓祟|sun:孙损笋|suo:所缩锁索梭唆嗦
ta:他她它塔踏塌挞|tai:太台态抬胎泰苔汰|tan:谈探叹弹坛坦炭摊贪滩瘫毯碳|tang:堂糖躺汤烫趟唐塘膛倘|tao:套逃讨淘陶桃涛掏滔|te:特|teng:疼腾藤|ti:提体题替踢梯剃蹄啼剔惕|tian:天田填甜添舔恬|tiao:条跳挑调迢眺|tie:铁贴帖|ting:听停挺庭厅亭艇蜓|tong:同通统痛童铜桶筒桐彤|tou:头投透偷|tu:土图突途吐徒涂兔秃屠|tuan:团|tui:推退腿蜕颓|tun:吞囤臀豚|tuo:拖脱托妥驼拓椭唾
wa:哇挖娃瓦袜蛙洼|wai:外歪|wan:完晚万玩碗弯湾挽顽宛婉|wang:王网往忘望旺亡妄汪|wei:为位未委味卫围危威微维伟尾喂胃慰违唯纬巍伪畏尉|wen:问文闻稳温纹吻蚊瘟|weng:翁嗡|wo:我握窝卧沃蜗|wu:无五物务武午舞伍误屋悟雾污乌吴芜捂侮
xi:西系希喜习洗细戏息吸席稀溪熄膝昔惜袭锡熙晰犀嘻|xia:下夏吓瞎虾峡狭霞暇辖|xian:现先线县显限险鲜闲献陷嫌仙咸贤衔纤弦|xiang:想向降象项相香乡响详箱享祥巷|xiao:小笑消效校晓销孝萧宵削嚣啸哮|xie:些写血谢鞋协斜携邪泄卸屑械蟹歇解胁|xin:心新信亲欣辛薪锌|xing:行性省型形星兴姓幸醒腥刑杏邢|xiong:胸兄雄熊凶匈|xiu:修秀休袖绣嗅锈|xu:需许续须序虚绪蓄叙嘘畜酗恤旭絮|xuan:选宣悬旋玄喧轩绚|xue:学血雪穴削靴薛|xun:寻讯训迅询巡循旬熏驯殉
ya:呀压牙亚鸭雅哑押芽崖丫|yan:眼言演严研烟盐颜延沿炎岩宴验厌燕咽掩艳谚雁|yang:样阳养羊洋央扬氧仰痒秧|yao:要药摇咬腰邀遥谣耀妖窑姚|ye:也业夜叶页爷野液冶掖|yi:一以已意义议易医衣依移遗仪宜疑艺亿忆益译异翼亦抑毅役疫溢逸屹|yin:因音引银印阴饮隐瘾姻殷吟淫|ying:应影硬英营迎赢映盈婴鹰樱荧蝇|yo:哟|yong:用永勇拥涌泳庸咏佣甬|you:有又由友右油游优尤邮犹悠幼诱佑幽忧釉|yu:与于语雨鱼玉遇预域欲育狱愈裕誉愚娱渔余御豫郁喻寓宇羽予吁迂淤渝屿|yuan:圆远元原员院愿园源缘援怨冤猿渊袁辕|yue:月约乐越跃阅悦岳粤曰|yun:云运孕晕匀允蕴韵陨耘
za:杂砸咋扎|zai:在再仔载灾宰栽崽|zan:咱赞暂攒|zang:脏葬藏赃|zao:早造遭糟灶燥躁澡枣凿噪|ze:则责择泽仄|zei:贼|zen:怎|zeng:增赠曾憎综|zha:炸扎渣闸眨乍榨诈栅|zhai:摘窄债宅寨斋|zhan:站战占展沾粘詹盏崭斩颤栈绽湛|zhang:长张章涨掌帐账障丈仗胀彰樟|zhao:找照招着朝罩兆赵召沼爪肇|zhe:这着者折遮哲浙蔗蛰|zhen:真针阵镇珍振震枕诊疹斟帧贞侦臻|zheng:正整争证政征蒸睁挣筝症郑怔铮|zhi:只知之制直指支志治至致值职置纸止枝织智质执殖植秩址滞帜炙窒|zhong:中种重众终钟忠肿仲衷踪|zhou:周州洲粥轴肘皱咒骤宙昼舟帚|zhu:主住注助著祝筑柱逐猪竹煮珠朱株诸嘱烛瞩贮铸驻|zhua:抓爪|zhuai:拽|zhuan:转专传砖赚撰篆|zhuang:装状撞庄壮桩妆|zhui:追坠缀锥赘|zhun:准谆|zhuo:桌捉灼卓浊酌茁啄着
zi:自子字资紫姿滋仔籽咨吱兹渍孜|zong:总宗综纵棕踪粽|zou:走奏揍邹|zu:组足族祖阻租卒诅|zuan:钻攥|zui:最嘴罪醉|zun:尊遵樽|zuo:做作坐座左昨佐琢
"""

private val WORD_DATA = """
nihao:你好|wode:我的|women:我们|nimen:你们|tamen:他们 她们 它们|ziji:自己|shenme:什么|zenme:怎么|weishenme:为什么|keyi:可以|meiyou:没有|zhidao:知道|xihuan:喜欢|xiexie:谢谢|zaijian:再见|duibuqi:对不起|meiguanxi:没关系|qingwen:请问|xianzai:现在|jintian:今天|mingtian:明天|zuotian:昨天|shijian:时间|gongzuo:工作|xuexi:学习|shenghuo:生活|pengyou:朋友|jiaren:家人|haizi:孩子|xuesheng:学生|laoshi:老师|xuexiao:学校|gongsi:公司|dianhua:电话|shouji:手机|diannao:电脑|wangluo:网络|shuru:输入|shurufa:输入法|jianpan:键盘|wenzhang:文章|zhongwen:中文|yingwen:英文|zhongguo:中国|beijing:北京|shanghai:上海|shandong:山东|weihai:威海|chifan:吃饭|shuijiao:睡觉|qichuang:起床|shangban:上班|xiaban:下班|huijia:回家|chumen:出门|kaiche:开车|zuoche:坐车|feiji:飞机|huoche:火车|qiche:汽车|gongjiao:公交|piaoliang:漂亮|haokan:好看|kaixin:开心|gaoxing:高兴|nanguo:难过|shengqi:生气|kunle:困了|ele:饿了|baole:饱了|kuaile:快乐|xingfu:幸福|jiankang:健康|shengbing:生病|yisheng:医生|yiyuan:医院|yaodian:药店|shangdian:商店|chaoshi:超市|shichang:市场|fandian:饭店|canting:餐厅|gouwu:购物|dongxi:东西|jiage:价格|pianyi:便宜|duoshao:多少|zenmeyang:怎么样|henhao:很好|bucuo:不错|taibangle:太棒了|bangzhu:帮助|wenti:问题|banfa:办法|fangfa:方法|jiejue:解决|kaishi:开始|jieshu:结束|jixu:继续|tingzhi:停止|dengdai:等待|zhunbei:准备|wancheng:完成|chenggong:成功|shibai:失败|nuli:努力|jianchi:坚持|shishi:试试|kankan:看看|tingting:听听|shuoshuo:说说|xiangxiang:想想|zouba:走吧|laiba:来吧|mandian:慢点|xiaoxin:小心|zhuyi:注意|anquan:安全|weixian:危险|bangmang:帮忙|keqi:客气|xinren:信任|chengshi:城市 诚实|yonggan:勇敢|shanliang:善良|congming:聪明|qinlao:勤劳|renzhen:认真|zixin:自信|youqu:有趣|yisi:意思|zhongyao:重要|jiandan:简单|fuza:复杂|rongyi:容易|kunnan:困难|yijing:已经|haiyou:还有|danshi:但是|suoyi:所以|yinwei:因为|ruguo:如果|suiran:虽然|keshi:可是|ranhou:然后|yihou:以后|yiqian:以前|zuijin:最近|yizhi:一直|mingnian:明年|qunian:去年|zhoumo:周末|xingqi:星期|zaoshang:早上|shangwu:上午|zhongwu:中午|xiawu:下午|wanshang:晚上|wanan:晚安|zaoan:早安|gongxi:恭喜|shengri:生日|zhufu:祝福|ganxie:感谢|baoqian:抱歉|jiayou:加油|shangke:上课|xiake:下课|kaoshi:考试|chengji:成绩|shuxue:数学|yuwen:语文|yingyu:英语|lishi:历史|dili:地理|wuli:物理|huaxue:化学|tiyu:体育|yinyue:音乐|meishu:美术|dianying:电影|dianshi:电视|guangbo:广播|xinwen:新闻|baozhi:报纸|guanggao:广告|anzhuang:安装|xiazai:下载|shangchuan:上传|shezhi:设置|gengxin:更新|banben:版本|xitong:系统|ruanjian:软件|yingjian:硬件|wendang:文档|wenjian:文件|tupian:图片|shipin:视频|luyin:录音|zhaopian:照片|xiangji:相机|tianqi:天气|wendu:温度|xiayu:下雨|xiaxue:下雪|taiyang:太阳|yueliang:月亮|xingxing:星星|lantian:蓝天|baiyun:白云|dafeng:大风|duanlian:锻炼|yundong:运动|paobu:跑步|youyong:游泳|lanqiu:篮球|zuqiu:足球|yumaoqiu:羽毛球|pingpangqiu:乒乓球|lvyou:旅游|lvxing:旅行|jingdian:景点|jiudian:酒店|fangjian:房间|ditu:地图|daohang:导航|fangxiang:方向|weizhi:位置|juli:距离|sudu:速度|shijie:世界|guojia:国家|nongcun:农村|jiedao:街道|gongyuan:公园|shangchang:商场|bowuguan:博物馆|tushuguan:图书馆|huiyuan:会员|lianai:恋爱|jiehun:结婚|liwu:礼物|hongbao:红包|yuehui:约会|juhui:聚会|shucai:蔬菜|shuiguo:水果|pingguo:苹果|xiangjiao:香蕉|xigua:西瓜|chengzi:橙子|putao:葡萄|fanqie:番茄|tudou:土豆|mifan:米饭|miantiao:面条|jiaozi:饺子|niunai:牛奶|mianbao:面包|jidan:鸡蛋|doufu:豆腐|jingcha:警察|xiaofang:消防|hushi:护士|laoban:老板|tongshi:同事|lingdao:领导|yuangong:员工|kehu:客户|shengchan:生产|xiaoshou:销售|jingji:经济|shehui:社会|wenhua:文化|kexue:科学|jishu:技术|jiaoyu:教育|yiliao:医疗|fazhan:发展|jianshe:建设|guanli:管理|fuwu:服务|zhichi:支持|hezuo:合作|jingzheng:竞争|tiaozhan:挑战|jihui:机会|mubiao:目标|jihua:计划|renwu:任务|jindu:进度|zhiliang:质量|xiaolv:效率|jingyan:经验|zhishi:知识|nengli:能力|mengxiang:梦想|shixian:实现|chuangxin:创新|yanjiu:研究|ceshi:测试|shiyan:实验|qianli:潜力|weilai:未来|guoqu:过去
|zhangwei:张伟|wangwei:王伟 王维|wangfang:王芳|lina:李娜 李纳|liwei:李伟 李威|zhangmin:张敏|liuyang:刘洋 刘阳|chenjing:陈静 陈晶|yangyang:杨洋|zhaoli:赵丽|huangli:黄丽|zhoulei:周磊|wujun:吴军 吴俊|xujing:徐静 徐晶|sunli:孙丽 孙力|mali:马丽 马莉|zhujie:朱洁 朱杰|huming:胡明|guojing:郭静 郭晶|heping:何平 和平|gaofeng:高峰 高风|linfeng:林峰 林风|zhangli:张丽|wangqiang:王强|liming:李明 黎明|liuyong:刘勇|chenwei:陈伟|yangmin:杨敏|zhaojun:赵军|huanglei:黄磊|zhoujie:周杰|wufang:吴芳|xulei:徐磊|sunwei:孙伟|majun:马军|zhuting:朱婷|hujun:胡军|guowei:郭伟|linli:林莉|luojun:罗军|gaoyuan:高远|tianjin:天津|chongqing:重庆|nanjing:南京|hangzhou:杭州|guangzhou:广州|shenzhen:深圳|chengdu:成都|wuhan:武汉|xian:西安|suzhou:苏州|qingdao:青岛|dalian:大连|xiamen:厦门|kunming:昆明|changsha:长沙|zhengzhou:郑州|hefei:合肥|fuzhou:福州|jinan:济南|shijiazhuang:石家庄|taiyuan:太原|haerbin:哈尔滨|shenyang:沈阳|changchun:长春|lanzhou:兰州|guiyang:贵阳|nanning:南宁|haikou:海口|wulumuqi:乌鲁木齐|huhehaote:呼和浩特|lasa:拉萨|yinchuan:银川|xining:西宁|nanchang:南昌|wuxi:无锡|ningbo:宁波|wenzhou:温州|dongguan:东莞|foshan:佛山|zhuhai:珠海|sanya:三亚|guilin:桂林|luoyang:洛阳|kaifeng:开封|quanzhou:泉州|yantai:烟台|weifang:潍坊|jining:济宁|taian:泰安|linyi:临沂|zibo:淄博|rizhao:日照|dezhou:德州|liaocheng:聊城|binzhou:滨州|heze:菏泽|zaozhuang:枣庄|dongying:东营|hongkong:香港|aomen:澳门|taiwan:台湾|neimenggu:内蒙古|xinjiang:新疆|xizang:西藏|ningxia:宁夏|guangxi:广西|yunnan:云南|guizhou:贵州|sichuan:四川|hunan:湖南|hubei:湖北|henan:河南|hebei:河北|shanxi:山西 陕西|jiangsu:江苏|zhejiang:浙江|anhui:安徽|fujian:福建|jiangxi:江西|guangdong:广东|hainan:海南|liaoning:辽宁|jilin:吉林|heilongjiang:黑龙江|gansu:甘肃|qinghai:青海|chuchai:出差|cenci:参差|jiaodui:校对|touxiang:投降|fanxing:反省|shide:似的|zhuanji:传记|muyang:模样|niuzai:牛仔|bilu:秘鲁|juese:角色|shuailing:率领|liuxie:流血|daifu:大夫|jiyu:给予|danbo:单薄|lazhen:落枕|zhangda:长大|yinhang:银行|hongse:红色|xinxiangshicheng:心想事成|wanshiruyi:万事如意|gongxifacai:恭喜发财|xinku:辛苦|zhongqiujie:中秋节|guoqingjie:国庆节|chunjie:春节|yuandan:元旦|shengdanjie:圣诞节|laodongjie:劳动节|weixin:微信|zhifubao:支付宝|taobao:淘宝|jingdong:京东|pinduoduo:拼多多|meituan:美团
"""
