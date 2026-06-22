-- 足球周边商城演示数据：保留原交易结构，仅替换用户可见内容。
SET NAMES utf8;
SET @asset := 'http://localhost:8080/platform-framework/statics/images/';

-- 演示版只展示足球数据，旧商品与旧品牌保留在库中但不再前台售卖。
UPDATE mall_goods SET is_on_sale=0, is_new=0, is_hot=0 WHERE id NOT IN (1006002,1006007,1006010,1006013);
UPDATE mall_brand SET is_show=0, is_new=0 WHERE id NOT IN (1001000,1001002,1001003);

UPDATE mall_category SET name='足球装备', front_name='足球装备', icon_url=CONCAT(@asset,'football-football.png') WHERE id=1005000;
UPDATE mall_category SET name='球衣专区', front_name='球衣专区', icon_url=CONCAT(@asset,'football-jersey.png') WHERE id=1005001;
UPDATE mall_category SET name='球场训练', front_name='球场训练', icon_url=CONCAT(@asset,'football-stadium.png') WHERE id=1008000;
UPDATE mall_category SET name='冠军收藏', front_name='冠军收藏', icon_url=CONCAT(@asset,'football-trophy.png') WHERE id=1010000;
UPDATE mall_category SET name='球迷配件', front_name='球迷配件', icon_url=CONCAT(@asset,'football-whistle.png') WHERE id=1019000;

UPDATE mall_channel SET name='足球装备', icon_url=CONCAT(@asset,'football-football.png'), url='/pages/category/category?id=1005000' WHERE id=1;
UPDATE mall_channel SET name='球衣专区', icon_url=CONCAT(@asset,'football-jersey.png'), url='/pages/category/category?id=1005001' WHERE id=2;
UPDATE mall_channel SET name='球场训练', icon_url=CONCAT(@asset,'football-stadium.png'), url='/pages/category/category?id=1008000' WHERE id=3;
UPDATE mall_channel SET name='冠军收藏', icon_url=CONCAT(@asset,'football-trophy.png'), url='/pages/category/category?id=1010000' WHERE id=4;
UPDATE mall_channel SET name='球迷配件', icon_url=CONCAT(@asset,'football-whistle.png'), url='/pages/category/category?id=1019000' WHERE id=5;

UPDATE mall_brand SET name='红色主场精选', simple_desc='红色主场灵感，献给每一位热血球迷', list_pic_url=CONCAT(@asset,'banner-manchester.png'), pic_url=CONCAT(@asset,'banner-manchester.png'), app_list_pic_url=CONCAT(@asset,'banner-manchester.png'), new_pic_url=CONCAT(@asset,'banner-manchester.png'), is_new=1 WHERE id=1001000;
UPDATE mall_brand SET name='白衣传奇系列', simple_desc='白金球场美学，打造经典训练装备', list_pic_url=CONCAT(@asset,'banner-madrid.png'), pic_url=CONCAT(@asset,'banner-madrid.png'), app_list_pic_url=CONCAT(@asset,'banner-madrid.png'), new_pic_url=CONCAT(@asset,'banner-madrid.png'), is_new=1 WHERE id=1001002;
UPDATE mall_brand SET name='欧洲之夜装备', simple_desc='为比赛日准备的专业足球周边', list_pic_url=CONCAT(@asset,'ronaldo-banner.jpg'), pic_url=CONCAT(@asset,'ronaldo-banner.jpg'), app_list_pic_url=CONCAT(@asset,'ronaldo-banner.jpg'), new_pic_url=CONCAT(@asset,'ronaldo-banner.jpg'), is_new=1 WHERE id=1001003;

UPDATE mall_goods SET category_id=1005000,brand_id=1001000,name='比赛级训练足球',goods_brief='耐磨拼接设计，适合日常训练与比赛',keywords='足球,训练,比赛',goods_desc='足球周边商城演示商品：比赛级训练足球。',retail_price=199.00,market_price=259.00,is_new=1,is_hot=1,list_pic_url=CONCAT(@asset,'banner-manchester.png'),primary_pic_url=CONCAT(@asset,'banner-manchester.png') WHERE id=1006002;
UPDATE mall_goods SET category_id=1005001,brand_id=1001002,name='经典白金训练球衣',goods_brief='透气速干面料，致敬冠军之夜',keywords='球衣,足球,训练',goods_desc='足球周边商城演示商品：经典训练球衣。',retail_price=299.00,market_price=399.00,is_new=1,is_hot=1,list_pic_url=CONCAT(@asset,'banner-madrid.png'),primary_pic_url=CONCAT(@asset,'banner-madrid.png') WHERE id=1006007;
UPDATE mall_goods SET category_id=1008000,brand_id=1001003,name='足球战术训练板',goods_brief='磁吸棋子，帮助复盘阵型与战术',keywords='战术板,训练,足球',goods_desc='足球周边商城演示商品：战术训练板。',retail_price=129.00,market_price=169.00,is_new=1,is_hot=1,list_pic_url=CONCAT(@asset,'football-stadium.png'),primary_pic_url=CONCAT(@asset,'football-stadium.png') WHERE id=1006010;
UPDATE mall_goods SET category_id=1019000,brand_id=1001000,name='球迷应援围巾',goods_brief='比赛日必备，双面针织设计',keywords='围巾,球迷,应援',goods_desc='足球周边商城演示商品：球迷应援围巾。',retail_price=89.00,market_price=119.00,is_new=1,is_hot=1,list_pic_url=CONCAT(@asset,'football-trophy.png'),primary_pic_url=CONCAT(@asset,'football-trophy.png') WHERE id=1006013;

UPDATE mall_product p JOIN mall_goods g ON p.goods_id=g.id SET p.retail_price=g.retail_price WHERE g.id IN (1006002,1006007,1006010,1006013);
UPDATE mall_goods_gallery SET img_url=CONCAT(@asset,'banner-manchester.png'),img_desc='红色主场足球装备' WHERE goods_id=1006002;
UPDATE mall_goods_gallery SET img_url=CONCAT(@asset,'banner-madrid.png'),img_desc='白衣传奇训练球衣' WHERE goods_id=1006007;
UPDATE mall_goods_gallery SET img_url=CONCAT(@asset,'football-stadium.png'),img_desc='球场训练装备' WHERE goods_id=1006010;
UPDATE mall_goods_gallery SET img_url=CONCAT(@asset,'football-trophy.png'),img_desc='冠军收藏周边' WHERE goods_id=1006013;
